package com.consultas.backend.servicio;

import com.consultas.backend.cliente.ClienteMicroservicioAnt;
import com.consultas.backend.cliente.ClienteMicroservicioSri;
import com.consultas.backend.excepcion.Excepciones.MicroservicioException;
import com.consultas.backend.modelo.Dtos.RespuestaContribuyente;
import com.consultas.backend.modelo.Dtos.RespuestaVehiculo;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/** Une las consultas al SRI y a la ANT. */
@Service
public class ServicioConsultas {

    private final ClienteMicroservicioSri sri;
    private final ClienteMicroservicioAnt ant;

    public ServicioConsultas(ClienteMicroservicioSri sri, ClienteMicroservicioAnt ant) {
        this.sri = sri;
        this.ant = ant;
    }

    /** Paso 1: datos del contribuyente. */
    public RespuestaContribuyente consultarContribuyente(String correo, String ruc) {
        Map<String, Object> contribuyente = sri.contribuyente(ruc);
        return new RespuestaContribuyente(correo, ruc, ruc.substring(0, 10), contribuyente);
    }

    /** Paso 2: vehiculo y valores de matricula. */
    public RespuestaVehiculo consultarVehiculo(String placa) {
        Map<String, Object> vehiculo = sri.vehiculo(placa);
        Object codigo = vehiculo.get("codigoVehiculo");
        if (!(codigo instanceof Number numero)) {
            throw new MicroservicioException(502, "Microservicio SRI", "El SRI no devolvio el codigo del vehiculo.");
        }
        Map<String, Object> matricula = sri.rubrosMatricula(numero.longValue());
        return new RespuestaVehiculo(placa, vehiculo, matricula);
    }

    /** Puntos de la licencia. */
    public Map<String, Object> consultarLicencia(String cedula) {
        return ant.puntosLicencia(cedula);
    }

    /** Estado de los microservicios. */
    public Map<String, Object> estado() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("backend", "UP");
        r.put("microservicioSri", consultarSeguro(sri::estado));
        r.put("microservicioAnt", consultarSeguro(ant::estado));
        return r;
    }

    private static Object consultarSeguro(java.util.function.Supplier<Map<String, Object>> llamada) {
        try {
            return llamada.get();
        } catch (MicroservicioException e) {
            return Map.of("estado", "DOWN", "mensaje", e.getMessage());
        }
    }
}
