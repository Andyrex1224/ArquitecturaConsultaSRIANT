package com.consultas.sri.servicio;

import com.consultas.sri.excepcion.Excepciones.DatoInvalidoException;
import com.consultas.sri.integracion.ServicioIntegracionSri;
import com.consultas.sri.modelo.ModelosSri.RubroSri;
import com.consultas.sri.modelo.Respuestas.MatriculaRespuesta;
import com.consultas.sri.modelo.Respuestas.RubroRespuesta;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Trae los valores de matricula y suma el total. */
@Service
public class ServicioMatriculacion {

    private final ServicioIntegracionSri sri;

    public ServicioMatriculacion(ServicioIntegracionSri sri) {
        this.sri = sri;
    }

    public MatriculaRespuesta consultarValores(long codigoVehiculo) {
        if (codigoVehiculo <= 0) {
            throw new DatoInvalidoException("El codigo de vehiculo no es valido.");
        }

        List<RubroRespuesta> rubros = sri.obtenerRubros(codigoVehiculo).stream()
                .map(ServicioMatriculacion::convertir)
                .toList();

        BigDecimal total = rubros.stream()
                .map(RubroRespuesta::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        boolean alDia = rubros.isEmpty();
        String mensaje = alDia
                ? "El vehiculo no registra valores pendientes de matriculacion."
                : "El vehiculo registra " + rubros.size() + " rubro(s) pendiente(s) de pago.";

        return new MatriculaRespuesta(codigoVehiculo, rubros, total, alDia, mensaje);
    }

    private static RubroRespuesta convertir(RubroSri r) {
        BigDecimal valor = r.valorRubro() == null ? BigDecimal.ZERO : r.valorRubro().setScale(2, RoundingMode.HALF_UP);
        return new RubroRespuesta(
                r.nombreCortoBeneficiario(),
                r.descripcionTipoDeuda(),
                r.descripcionRubro(),
                valor,
                r.anioDesdePago(),
                r.anioHastaPago());
    }
}
