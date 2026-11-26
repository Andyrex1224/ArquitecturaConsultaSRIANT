package com.consultas.sri.servicio;

import com.consultas.sri.excepcion.Excepciones.DatoInvalidoException;
import com.consultas.sri.excepcion.Excepciones.NoEncontradoException;
import com.consultas.sri.excepcion.Excepciones.ReglaNegocioException;
import com.consultas.sri.integracion.ServicioIntegracionSri;
import com.consultas.sri.modelo.ModelosSri.ContribuyenteSri;
import com.consultas.sri.modelo.ModelosSri.InformacionFechas;
import com.consultas.sri.modelo.Respuestas.ContribuyenteRespuesta;
import org.springframework.stereotype.Service;

/** Verifica que el RUC sea contribuyente y persona natural. */
@Service
public class ServicioContribuyentes {

    private static final String PERSONA_NATURAL = "PERSONA NATURAL";

    private final ServicioIntegracionSri sri;

    public ServicioContribuyentes(ServicioIntegracionSri sri) {
        this.sri = sri;
    }

    public boolean esContribuyente(String ruc) {
        validarFormato(ruc);
        return sri.existeRuc(ruc);
    }

    public ContribuyenteRespuesta consultarPersonaNatural(String ruc) {
        validarFormato(ruc);

        if (!sri.existeRuc(ruc)) {
            throw new NoEncontradoException("El RUC " + ruc + " no esta registrado como contribuyente en el SRI.");
        }

        ContribuyenteSri c = sri.obtenerContribuyente(ruc);
        if (c == null) {
            throw new NoEncontradoException("El SRI no devolvio informacion para el RUC " + ruc + ".");
        }

        boolean personaNatural = PERSONA_NATURAL.equalsIgnoreCase(c.tipoContribuyente());
        if (!personaNatural) {
            throw new ReglaNegocioException("El RUC " + ruc + " pertenece a " + c.razonSocial()
                    + " (tipo: " + c.tipoContribuyente() + "). Solo se permiten personas naturales.");
        }

        InformacionFechas f = c.informacionFechasContribuyente();
        return new ContribuyenteRespuesta(
                c.numeroRuc(),
                c.numeroRuc().substring(0, 10),
                c.razonSocial(),
                c.estadoContribuyenteRuc(),
                c.tipoContribuyente(),
                true,
                c.actividadEconomicaPrincipal(),
                c.regimen(),
                c.categoria(),
                c.obligadoLlevarContabilidad(),
                c.agenteRetencion(),
                c.contribuyenteEspecial(),
                f == null ? null : soloFecha(f.fechaInicioActividades()),
                f == null ? null : soloFecha(f.fechaCese()),
                f == null ? null : soloFecha(f.fechaActualizacion()),
                c.motivoCancelacionSuspension(),
                c.contribuyenteFantasma(),
                c.transaccionesInexistente());
    }

    private static void validarFormato(String ruc) {
        if (ruc == null || !ruc.matches("\\d{13}")) {
            throw new DatoInvalidoException("El RUC debe tener 13 digitos numericos.");
        }
    }

    /** Deja solo la fecha, sin la hora. */
    private static String soloFecha(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.length() >= 10 ? valor.substring(0, 10) : valor;
    }
}
