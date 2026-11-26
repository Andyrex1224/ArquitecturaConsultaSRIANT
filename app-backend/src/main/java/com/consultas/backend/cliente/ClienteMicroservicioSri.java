package com.consultas.backend.cliente;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/** Llama al microservicio SRI. */
@Component
public class ClienteMicroservicioSri extends ClienteMicroservicio {

    public ClienteMicroservicioSri(@Value("${microservicio.sri.url}") String url,
                                   @Value("${microservicio.sri.timeout:45}") int timeout) {
        super("Microservicio SRI", url, timeout);
    }

    public Map<String, Object> contribuyente(String ruc) {
        return get("/contribuyentes/{ruc}", ruc);
    }

    public Map<String, Object> vehiculo(String placa) {
        return get("/vehiculos/{placa}", placa);
    }

    public Map<String, Object> rubrosMatricula(long codigoVehiculo) {
        return get("/vehiculos/{codigo}/rubros", codigoVehiculo);
    }

    public Map<String, Object> estado() {
        return get("/estado");
    }
}
