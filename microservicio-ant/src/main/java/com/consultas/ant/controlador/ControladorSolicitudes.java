package com.consultas.ant.controlador;

import com.consultas.ant.cache.GestorCache;
import com.consultas.ant.disponibilidad.GestorDisponibilidad;
import com.consultas.ant.modelo.Modelos.RespuestaLicencia;
import com.consultas.ant.servicio.ServicioLicencias;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/** Rutas del microservicio ANT. */
@RestController
@RequestMapping("/api/ant")
public class ControladorSolicitudes {

    private final ServicioLicencias licencias;
    private final GestorDisponibilidad disponibilidad;
    private final GestorCache cache;

    public ControladorSolicitudes(ServicioLicencias licencias, GestorDisponibilidad disponibilidad, GestorCache cache) {
        this.licencias = licencias;
        this.disponibilidad = disponibilidad;
        this.cache = cache;
    }

    /** Puntos de la licencia (de la ANT o de la cache). */
    @GetMapping("/licencias/{cedula}/puntos")
    public RespuestaLicencia puntos(@PathVariable String cedula) {
        return licencias.consultarPuntos(cedula);
    }

    /** Estado del circuito y de la cache. */
    @GetMapping("/estado")
    public Map<String, Object> estado() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("servicio", "Microservicio ANT");
        r.put("estado", "UP");
        r.put("disponibilidadAnt", disponibilidad.resumen());
        r.put("cache", cache.resumen());
        return r;
    }

    /** Borra la cache de una cedula. */
    @DeleteMapping("/cache/{cedula}")
    public Map<String, String> borrarCache(@PathVariable String cedula) {
        cache.eliminar(cedula);
        return Map.of("cedula", cedula, "resultado", "Entrada de cache eliminada");
    }
}
