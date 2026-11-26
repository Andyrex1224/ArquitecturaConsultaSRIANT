package com.consultas.backend.cliente;

import com.consultas.backend.excepcion.Excepciones.MicroservicioException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;

/** Codigo comun para llamar a los microservicios. */
abstract class ClienteMicroservicio {

    private static final ParameterizedTypeReference<Map<String, Object>> MAPA = new ParameterizedTypeReference<>() {
    };

    private final RestClient cliente;
    private final String nombre;
    private final String puerto;

    protected ClienteMicroservicio(String nombre, String urlBase, int timeoutSegundos) {
        this.nombre = nombre;
        this.puerto = urlBase.replaceAll(".*:(\\d+).*", "$1");
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(http);
        fabrica.setReadTimeout(Duration.ofSeconds(timeoutSegundos));
        this.cliente = RestClient.builder().baseUrl(urlBase).requestFactory(fabrica).build();
    }

    protected Map<String, Object> get(String ruta, Object... variables) {
        try {
            return cliente.get().uri(ruta, variables).retrieve().body(MAPA);
        } catch (RestClientResponseException e) {
            throw new MicroservicioException(e.getStatusCode().value(), nombre, mensajeDe(e));
        } catch (ResourceAccessException e) {
            throw new MicroservicioException(503, nombre, "El " + nombre
                    + " no responde. Verifique que este iniciado (puerto " + puerto + ").");
        }
    }

    private String mensajeDe(RestClientResponseException e) {
        try {
            Map<String, Object> cuerpo = e.getResponseBodyAs(MAPA);
            if (cuerpo != null && cuerpo.get("mensaje") != null) {
                return cuerpo.get("mensaje").toString();
            }
        } catch (RuntimeException ignorada) {
            // el cuerpo no era JSON
        }
        return "El " + nombre + " respondio con error HTTP " + e.getStatusCode().value();
    }
}
