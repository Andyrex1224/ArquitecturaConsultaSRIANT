package com.consultas.ant.modelo;

import java.util.List;
import java.util.Map;

public final class Modelos {

    private Modelos() {
    }

    /** Datos de la licencia (esto se guarda en cache). */
    public record InformacionLicencia(
            String cedula,
            String nombre,
            String tipoLicencia,
            Integer puntos,
            String fechaExpiracion,
            Map<String, String> otrosDatos,
            List<Map<String, String>> citaciones) {
    }

    /** Lo que se guarda en cache: los datos y la fecha. */
    public record EntradaCache(InformacionLicencia licencia, String fechaConsulta) {
    }

    /** Respuesta: los datos y de donde vienen (ANT o CACHE). */
    public record RespuestaLicencia(
            InformacionLicencia licencia,
            String procedencia,
            String fechaConsulta,
            long antiguedadMinutos,
            String mensaje,
            String estadoCircuito,
            boolean simulado) {
    }
}
