package com.consultas.backend.modelo;

import java.util.Map;

/** Datos que van y vienen entre la pagina web y el backend. */
public final class Dtos {

    private Dtos() {
    }

    /** Paso 1: el usuario ingresa su correo y su RUC. */
    public record SolicitudContribuyente(String correo, String ruc) {
    }

    /** Paso 2: el usuario ingresa la placa de su vehiculo. */
    public record SolicitudVehiculo(String ruc, String placa) {
    }

    public record RespuestaContribuyente(
            String correo,
            String ruc,
            String cedula,
            Map<String, Object> contribuyente) {
    }

    public record RespuestaVehiculo(
            String placa,
            Map<String, Object> vehiculo,
            Map<String, Object> matricula) {
    }
}
