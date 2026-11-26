package com.consultas.backend.controlador;

import com.consultas.backend.modelo.Dtos.RespuestaContribuyente;
import com.consultas.backend.modelo.Dtos.RespuestaVehiculo;
import com.consultas.backend.modelo.Dtos.SolicitudContribuyente;
import com.consultas.backend.modelo.Dtos.SolicitudVehiculo;
import com.consultas.backend.servicio.ServicioConsultas;
import com.consultas.backend.validador.ValidadorDatos;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Rutas que usa la pagina web. */
@RestController
@RequestMapping("/api/consultas")
public class ControladorSolicitudes {

    private final ValidadorDatos validador;
    private final ServicioConsultas consultas;

    public ControladorSolicitudes(ValidadorDatos validador, ServicioConsultas consultas) {
        this.validador = validador;
        this.consultas = consultas;
    }

    @PostMapping("/contribuyente")
    public RespuestaContribuyente contribuyente(@RequestBody SolicitudContribuyente solicitud) {
        String correo = validador.correo(solicitud.correo());
        String ruc = validador.rucPersonaNatural(solicitud.ruc());
        return consultas.consultarContribuyente(correo, ruc);
    }

    @PostMapping("/vehiculo")
    public RespuestaVehiculo vehiculo(@RequestBody SolicitudVehiculo solicitud) {
        return consultas.consultarVehiculo(validador.placa(solicitud.placa()));
    }

    @GetMapping("/licencia/{cedula}")
    public Map<String, Object> licencia(@PathVariable String cedula) {
        return consultas.consultarLicencia(validador.cedula(cedula));
    }

    @GetMapping("/estado")
    public Map<String, Object> estado() {
        return consultas.estado();
    }
}
