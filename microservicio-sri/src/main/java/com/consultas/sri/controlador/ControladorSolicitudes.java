package com.consultas.sri.controlador;

import com.consultas.sri.modelo.Respuestas.ContribuyenteRespuesta;
import com.consultas.sri.modelo.Respuestas.MatriculaRespuesta;
import com.consultas.sri.modelo.Respuestas.VehiculoRespuesta;
import com.consultas.sri.servicio.ServicioContribuyentes;
import com.consultas.sri.servicio.ServicioMatriculacion;
import com.consultas.sri.servicio.ServicioVehicular;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Rutas del microservicio SRI. */
@RestController
@RequestMapping("/api/sri")
public class ControladorSolicitudes {

    private final ServicioContribuyentes contribuyentes;
    private final ServicioVehicular vehicular;
    private final ServicioMatriculacion matriculacion;

    public ControladorSolicitudes(ServicioContribuyentes contribuyentes,
                                  ServicioVehicular vehicular,
                                  ServicioMatriculacion matriculacion) {
        this.contribuyentes = contribuyentes;
        this.vehicular = vehicular;
        this.matriculacion = matriculacion;
    }

    /** Solo verifica si el RUC es contribuyente del SRI. */
    @GetMapping("/contribuyentes/{ruc}/existe")
    public Map<String, Object> existe(@PathVariable String ruc) {
        return Map.of("ruc", ruc, "esContribuyente", contribuyentes.esContribuyente(ruc));
    }

    /** Datos del contribuyente (solo persona natural). */
    @GetMapping("/contribuyentes/{ruc}")
    public ContribuyenteRespuesta contribuyente(@PathVariable String ruc) {
        return contribuyentes.consultarPersonaNatural(ruc);
    }

    /** Datos del vehiculo. */
    @GetMapping("/vehiculos/{placa}")
    public VehiculoRespuesta vehiculo(@PathVariable String placa) {
        return vehicular.consultar(placa);
    }

    /** Valores a pagar de matricula. */
    @GetMapping("/vehiculos/{codigoVehiculo}/rubros")
    public MatriculaRespuesta rubros(@PathVariable long codigoVehiculo) {
        return matriculacion.consultarValores(codigoVehiculo);
    }

    @GetMapping("/estado")
    public Map<String, String> estado() {
        return Map.of("servicio", "Microservicio SRI", "estado", "UP");
    }
}
