package com.consultas.ant.integracion;

import com.consultas.ant.excepcion.Excepciones.FallaAntException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Descarga la pagina de la ANT. */
@Component
public class ServicioIntegracionAnt {

    private static final Logger log = LoggerFactory.getLogger(ServicioIntegracionAnt.class);
    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36";

    private final HttpClient httpClient;
    private final String urlAnt;
    private final Duration timeoutLectura;

    public ServicioIntegracionAnt(@Value("${ant.url}") String urlAnt,
                                  @Value("${ant.timeout.conexion:8}") int timeoutConexion,
                                  @Value("${ant.timeout.lectura:15}") int timeoutLectura) {
        this.urlAnt = urlAnt;
        this.timeoutLectura = Duration.ofSeconds(timeoutLectura);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutConexion))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    /** Devuelve el HTML. Si la ANT falla, lanza FallaAntException. */
    public String consultarPagina(String cedula) {
        URI uri = URI.create(urlAnt + "?ps_tipo_identificacion=CED&ps_identificacion=" + cedula + "&ps_placa=");
        HttpRequest solicitud = HttpRequest.newBuilder(uri)
                .timeout(timeoutLectura)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "text/html,application/xhtml+xml,*/*")
                .GET()
                .build();
        long inicio = System.currentTimeMillis();
        try {
            HttpResponse<byte[]> respuesta = httpClient.send(solicitud, HttpResponse.BodyHandlers.ofByteArray());
            long ms = System.currentTimeMillis() - inicio;
            if (respuesta.statusCode() != 200) {
                log.warn("ANT respondio HTTP {} en {} ms", respuesta.statusCode(), ms);
                throw new FallaAntException("La web de la ANT respondio con error HTTP " + respuesta.statusCode());
            }
            log.info("ANT respondio HTTP 200 en {} ms", ms);
            return decodificar(respuesta);
        } catch (IOException e) {
            throw new FallaAntException("No se pudo conectar con la web de la ANT (" + e.getClass().getSimpleName() + ")", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FallaAntException("Consulta a la ANT interrumpida", e);
        }
    }

    public boolean esSimulador() {
        return urlAnt.contains("simulador-ant");
    }

    /** Lee el texto con la codificacion correcta (para las tildes). */
    private static String decodificar(HttpResponse<byte[]> respuesta) {
        String tipo = respuesta.headers().firstValue("Content-Type").orElse("").toLowerCase();
        if (tipo.contains("utf-8")) {
            return new String(respuesta.body(), StandardCharsets.UTF_8);
        }
        return new String(respuesta.body(), StandardCharsets.ISO_8859_1);
    }
}
