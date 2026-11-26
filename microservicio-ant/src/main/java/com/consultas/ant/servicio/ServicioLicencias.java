package com.consultas.ant.servicio;

import com.consultas.ant.cache.GestorCache;
import com.consultas.ant.disponibilidad.GestorDisponibilidad;
import com.consultas.ant.excepcion.Excepciones.DatoInvalidoException;
import com.consultas.ant.excepcion.Excepciones.FallaAntException;
import com.consultas.ant.excepcion.Excepciones.ServicioNoDisponibleException;
import com.consultas.ant.integracion.ServicioIntegracionAnt;
import com.consultas.ant.modelo.Modelos.EntradaCache;
import com.consultas.ant.modelo.Modelos.InformacionLicencia;
import com.consultas.ant.modelo.Modelos.RespuestaLicencia;
import com.consultas.ant.procesador.ProcesadorInformacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Consulta los puntos de la licencia:
 * 1. Si la cache es reciente, la devuelve.
 * 2. Si no, consulta la ANT y guarda la respuesta en cache.
 * 3. Si la ANT falla, devuelve la cache.
 * 4. Si no hay cache, devuelve error 503.
 */
@Service
public class ServicioLicencias {

    private static final Logger log = LoggerFactory.getLogger(ServicioLicencias.class);

    private final GestorCache cache;
    private final GestorDisponibilidad disponibilidad;
    private final ServicioIntegracionAnt integracion;
    private final ProcesadorInformacion procesador;
    private final Duration frescura;

    public ServicioLicencias(GestorCache cache,
                             GestorDisponibilidad disponibilidad,
                             ServicioIntegracionAnt integracion,
                             ProcesadorInformacion procesador,
                             @Value("${ant.cache.frescura-minutos:10}") long frescuraMinutos) {
        this.cache = cache;
        this.disponibilidad = disponibilidad;
        this.integracion = integracion;
        this.procesador = procesador;
        this.frescura = Duration.ofMinutes(frescuraMinutos);
    }

    public RespuestaLicencia consultarPuntos(String cedula) {
        validarCedula(cedula);
        Optional<EntradaCache> enCache = cache.obtener(cedula);

        // 1. Cache reciente
        if (enCache.isPresent() && antiguedad(enCache.get()).compareTo(frescura) < 0) {
            return desdeCache(enCache.get(), "Dato reciente obtenido de la cache (consultado hace menos de "
                    + frescura.toMinutes() + " min).");
        }

        try {
            // 2. Consultar la ANT
            InformacionLicencia licencia = disponibilidad.ejecutar(
                    () -> procesador.procesar(cedula, integracion.consultarPagina(cedula)));

            // Respuesta correcta: guardarla en cache
            cache.guardar(licencia);
            return new RespuestaLicencia(licencia, "ANT", Instant.now().toString(), 0,
                    "Informacion obtenida en linea desde la ANT y almacenada en cache.",
                    disponibilidad.estado().name(), integracion.esSimulador());

        } catch (FallaAntException falla) {
            // 3. La ANT fallo: usar la cache
            if (enCache.isPresent()) {
                log.info("ANT no disponible para {}; se responde desde cache", cedula);
                return desdeCache(enCache.get(), "La ANT no esta disponible (" + falla.getMessage()
                        + "). Se muestra el ultimo dato valido guardado en cache.");
            }
            // 4. No hay cache: error
            throw new ServicioNoDisponibleException("La web de la ANT no esta disponible en este momento ("
                    + falla.getMessage() + ") y no existe informacion previa en cache para la cedula "
                    + cedula + ". Intente mas tarde.");
        }
    }

    private RespuestaLicencia desdeCache(EntradaCache e, String mensaje) {
        return new RespuestaLicencia(e.licencia(), "CACHE", e.fechaConsulta(), antiguedad(e).toMinutes(),
                mensaje, disponibilidad.estado().name(), integracion.esSimulador());
    }

    private static Duration antiguedad(EntradaCache e) {
        return Duration.between(Instant.parse(e.fechaConsulta()), Instant.now());
    }

    /** Revisa que la cedula ecuatoriana sea correcta. */
    static void validarCedula(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            throw new DatoInvalidoException("La cedula debe tener 10 digitos numericos.");
        }
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (!((provincia >= 1 && provincia <= 24) || provincia == 30) || cedula.charAt(2) > '5') {
            throw new DatoInvalidoException("La cedula " + cedula + " no es valida.");
        }
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int d = (cedula.charAt(i) - '0') * (i % 2 == 0 ? 2 : 1);
            suma += d > 9 ? d - 9 : d;
        }
        int verificador = (10 - suma % 10) % 10;
        if (verificador != cedula.charAt(9) - '0') {
            throw new DatoInvalidoException("La cedula " + cedula + " no es valida (digito verificador incorrecto).");
        }
    }
}
