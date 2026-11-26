package com.consultas.sri.servicio;

import com.consultas.sri.excepcion.Excepciones.DatoInvalidoException;
import com.consultas.sri.excepcion.Excepciones.NoEncontradoException;
import com.consultas.sri.integracion.ServicioIntegracionSri;
import com.consultas.sri.modelo.ModelosSri.VehiculoSri;
import com.consultas.sri.modelo.Respuestas.VehiculoRespuesta;
import org.springframework.stereotype.Service;

import java.util.Locale;

/** Verifica la placa y trae los datos del vehiculo. */
@Service
public class ServicioVehicular {

    private final ServicioIntegracionSri sri;

    public ServicioVehicular(ServicioIntegracionSri sri) {
        this.sri = sri;
    }

    public VehiculoRespuesta consultar(String placaIngresada) {
        String placa = normalizar(placaIngresada);

        if (!sri.existePlaca(placa)) {
            throw new NoEncontradoException("La placa " + placa + " no existe en la base vehicular del SRI.");
        }

        VehiculoSri v = sri.obtenerVehiculo(placa);
        if (v == null || v.codigoVehiculo() == null) {
            String detalle = (v != null && v.mensajeServidor() != null) ? v.mensajeServidor().texto() : "sin datos";
            throw new NoEncontradoException("No se pudo obtener la informacion del vehiculo " + placa + ": " + detalle);
        }

        return new VehiculoRespuesta(
                v.codigoVehiculo(),
                v.numeroPlaca(),
                v.numeroCamvCpn(),
                v.descripcionMarca(),
                v.descripcionModelo(),
                v.anioAuto(),
                v.descripcionPais(),
                v.nombreClase(),
                v.descripcionServicio(),
                v.cilindraje(),
                unirColores(v.colorVehiculo1(), v.colorVehiculo2()),
                v.descripcionCanton(),
                v.ultimoAnioPagado(),
                v.fechaUltimaMatricula(),
                v.fechaCaducidadMatricula(),
                v.estadoExoneracion(),
                v.prohibidoEnajenar(),
                v.observacion());
    }

    /** Limpia la placa: "pba-1234" queda "PBA1234". */
    static String normalizar(String placa) {
        if (placa == null) {
            throw new DatoInvalidoException("Debe ingresar la placa del vehiculo.");
        }
        String limpia = placa.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        // Autos: 3 letras + 3 o 4 numeros. Motos: 2 letras + 3 numeros + 1 letra.
        if (!limpia.matches("[A-Z]{3}\\d{3,4}") && !limpia.matches("[A-Z]{2}\\d{3}[A-Z]")) {
            throw new DatoInvalidoException("Formato de placa invalido. Ejemplos: PBA1234, GSA2020, IB123C.");
        }
        return limpia;
    }

    private static String unirColores(String c1, String c2) {
        if (c1 == null || c1.isBlank()) {
            return c2;
        }
        return (c2 == null || c2.isBlank()) ? c1 : c1 + " / " + c2;
    }
}
