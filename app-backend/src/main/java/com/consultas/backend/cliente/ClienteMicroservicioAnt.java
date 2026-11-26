package com.consultas.backend.cliente;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/** Llama al microservicio ANT. */
@Component
public class ClienteMicroservicioAnt extends ClienteMicroservicio {

    public ClienteMicroservicioAnt(@Value("${microservicio.ant.url}") String url,
                                   @Value("${microservicio.ant.timeout:60}") int timeout) {
        super("Microservicio ANT", url, timeout);
    }

    public Map<String, Object> puntosLicencia(String cedula) {
        return get("/licencias/{cedula}/puntos", cedula);
    }

    public Map<String, Object> estado() {
        return get("/estado");
    }
}
