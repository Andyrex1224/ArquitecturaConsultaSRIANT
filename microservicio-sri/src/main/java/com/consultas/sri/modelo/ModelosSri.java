package com.consultas.sri.modelo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.util.List;

/** Datos tal como los devuelve el SRI. */
public final class ModelosSri {

    private ModelosSri() {
    }

    /** Datos del contribuyente. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ContribuyenteSri(
            String numeroRuc,
            String razonSocial,
            String estadoContribuyenteRuc,
            String actividadEconomicaPrincipal,
            String tipoContribuyente,
            String regimen,
            String categoria,
            String obligadoLlevarContabilidad,
            String agenteRetencion,
            String contribuyenteEspecial,
            InformacionFechas informacionFechasContribuyente,
            List<RepresentanteLegal> representantesLegales,
            String motivoCancelacionSuspension,
            String contribuyenteFantasma,
            String transaccionesInexistente) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record InformacionFechas(
            String fechaInicioActividades,
            String fechaCese,
            String fechaReinicioActividades,
            String fechaActualizacion) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RepresentanteLegal(String identificacion, String nombre) {
    }

    /** Datos del vehiculo. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VehiculoSri(
            Long codigoVehiculo,
            String numeroPlaca,
            String numeroCamvCpn,
            String colorVehiculo1,
            String colorVehiculo2,
            String cilindraje,
            String nombreClase,
            String descripcionMarca,
            String descripcionModelo,
            Integer anioAuto,
            String descripcionPais,
            String mensajeMotivoAuto,
            Boolean aplicaCuota,
            String fechaUltimaMatricula,
            String fechaCaducidadMatricula,
            String fechaCompraRegistro,
            String fechaRevision,
            String descripcionCanton,
            String descripcionServicio,
            Integer ultimoAnioPagado,
            String prohibidoEnajenar,
            String observacion,
            String estadoExoneracion,
            MensajeServidor mensajeServidor) {
    }

    /** Mensaje del SRI cuando la placa no existe. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MensajeServidor(String texto) {
    }

    /** Un valor a pagar de la matricula. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RubroSri(
            Long codigoRubro,
            String nombreCortoBeneficiario,
            String codigoTipoDeuda,
            String descripcionTipoDeuda,
            String descripcionRubro,
            BigDecimal valorRubro,
            Integer anioDesdePago,
            Integer anioHastaPago) {
    }
}
