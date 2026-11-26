package com.consultas.sri.modelo;

import java.math.BigDecimal;
import java.util.List;

/** Datos que este microservicio envia al backend. */
public final class Respuestas {

    private Respuestas() {
    }

    public record ContribuyenteRespuesta(
            String ruc,
            String cedula,
            String nombre,
            String estado,
            String tipoContribuyente,
            boolean personaNatural,
            String actividadEconomica,
            String regimen,
            String categoria,
            String obligadoLlevarContabilidad,
            String agenteRetencion,
            String contribuyenteEspecial,
            String fechaInicioActividades,
            String fechaCese,
            String fechaActualizacion,
            String motivoCancelacionSuspension,
            String contribuyenteFantasma,
            String transaccionesInexistentes) {
    }

    public record VehiculoRespuesta(
            long codigoVehiculo,
            String placa,
            String camvCpn,
            String marca,
            String modelo,
            Integer anio,
            String paisOrigen,
            String clase,
            String servicio,
            String cilindraje,
            String color,
            String canton,
            Integer ultimoAnioPagado,
            String fechaUltimaMatricula,
            String fechaCaducidadMatricula,
            String estadoExoneracion,
            String prohibidoEnajenar,
            String observacion) {
    }

    public record RubroRespuesta(
            String beneficiario,
            String tipoDeuda,
            String descripcion,
            BigDecimal valor,
            Integer anioDesde,
            Integer anioHasta) {
    }

    public record MatriculaRespuesta(
            long codigoVehiculo,
            List<RubroRespuesta> rubros,
            BigDecimal totalPagar,
            boolean alDia,
            String mensaje) {
    }
}
