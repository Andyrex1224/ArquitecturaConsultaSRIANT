package com.consultas.ant.disponibilidad;

import com.consultas.ant.excepcion.Excepciones.FallaAntException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Protege las llamadas a la ANT:
 * - Si falla, reintenta.
 * - Si falla 3 veces seguidas, deja de llamarla por 60 s (circuito ABIERTO).
 */
@Component
public class GestorDisponibilidad {

    public enum EstadoCircuito { CERRADO, ABIERTO, SEMI_ABIERTO }

    private static final Logger log = LoggerFactory.getLogger(GestorDisponibilidad.class);

    private final int intentos;
    private final long esperaEntreIntentosMs;
    private final int umbralFallos;
    private final Duration tiempoAbierto;

    private EstadoCircuito estado = EstadoCircuito.CERRADO;
    private int fallosConsecutivos = 0;
    private Instant abiertoDesde;
    private Instant ultimoExito;
    private Instant ultimoFallo;
    private String ultimoError;

    public GestorDisponibilidad(@Value("${ant.disponibilidad.intentos:2}") int intentos,
                                @Value("${ant.disponibilidad.espera-entre-intentos-ms:700}") long esperaEntreIntentosMs,
                                @Value("${ant.disponibilidad.umbral-fallos:3}") int umbralFallos,
                                @Value("${ant.disponibilidad.segundos-abierto:60}") long segundosAbierto) {
        this.intentos = Math.max(1, intentos);
        this.esperaEntreIntentosMs = esperaEntreIntentosMs;
        this.umbralFallos = Math.max(1, umbralFallos);
        this.tiempoAbierto = Duration.ofSeconds(segundosAbierto);
    }

    /** Ejecuta la consulta con reintentos y circuito. */
    public <T> T ejecutar(Supplier<T> consulta) {
        if (!permitirLlamada()) {
            long restantes = tiempoAbierto.minus(Duration.between(abiertoDesde, Instant.now())).toSeconds();
            throw new FallaAntException("Circuito ABIERTO: la ANT fallo " + umbralFallos
                    + " veces seguidas; se reintentara en " + Math.max(restantes, 0) + " s");
        }

        FallaAntException ultima = null;
        for (int intento = 1; intento <= intentos; intento++) {
            try {
                T resultado = consulta.get();
                registrarExito();
                return resultado;
            } catch (FallaAntException e) {
                ultima = e;
                log.warn("Intento {}/{} a la ANT fallido: {}", intento, intentos, e.getMessage());
                if (intento < intentos) {
                    dormir(esperaEntreIntentosMs * intento);
                }
            } catch (RuntimeException e) {
                // La ANT respondio, aunque sin datos: cuenta como exito.
                registrarExito();
                throw e;
            }
        }
        registrarFallo(ultima);
        throw ultima;
    }

    private synchronized boolean permitirLlamada() {
        if (estado == EstadoCircuito.ABIERTO
                && Duration.between(abiertoDesde, Instant.now()).compareTo(tiempoAbierto) >= 0) {
            estado = EstadoCircuito.SEMI_ABIERTO;
            log.info("Circuito ANT -> SEMI_ABIERTO (se probara una llamada)");
        }
        return estado != EstadoCircuito.ABIERTO;
    }

    private synchronized void registrarExito() {
        if (estado != EstadoCircuito.CERRADO) {
            log.info("Circuito ANT -> CERRADO (la ANT volvio a responder)");
        }
        estado = EstadoCircuito.CERRADO;
        fallosConsecutivos = 0;
        ultimoExito = Instant.now();
    }

    private synchronized void registrarFallo(FallaAntException e) {
        fallosConsecutivos++;
        ultimoFallo = Instant.now();
        ultimoError = e == null ? null : e.getMessage();
        if (estado == EstadoCircuito.SEMI_ABIERTO || fallosConsecutivos >= umbralFallos) {
            estado = EstadoCircuito.ABIERTO;
            abiertoDesde = Instant.now();
            log.warn("Circuito ANT -> ABIERTO durante {} s", tiempoAbierto.toSeconds());
        }
    }

    public synchronized EstadoCircuito estado() {
        permitirLlamada();
        return estado;
    }

    public synchronized Map<String, Object> resumen() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("estadoCircuito", estado().name());
        r.put("fallosConsecutivos", fallosConsecutivos);
        r.put("umbralFallos", umbralFallos);
        r.put("segundosAbierto", tiempoAbierto.toSeconds());
        r.put("ultimoExito", ultimoExito == null ? null : ultimoExito.toString());
        r.put("ultimoFallo", ultimoFallo == null ? null : ultimoFallo.toString());
        r.put("ultimoError", ultimoError);
        return r;
    }

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
