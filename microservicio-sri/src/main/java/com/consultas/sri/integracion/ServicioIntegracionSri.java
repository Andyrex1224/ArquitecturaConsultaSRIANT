package com.consultas.sri.integracion;

import com.consultas.sri.excepcion.Excepciones.ServicioExternoException;
import com.consultas.sri.modelo.ModelosSri.ContribuyenteSri;
import com.consultas.sri.modelo.ModelosSri.RubroSri;
import com.consultas.sri.modelo.ModelosSri.VehiculoSri;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

/** Hace las llamadas a las APIs del SRI. */
@Component
public class ServicioIntegracionSri {

    private static final Logger log = LoggerFactory.getLogger(ServicioIntegracionSri.class);

    // El SRI solo responde si la peticion parece venir de un navegador.
    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36";

    private final RestClient catastro;
    private final RestClient matriculacion;

    public ServicioIntegracionSri(
            @Value("${sri.catastro.url}") String urlCatastro,
            @Value("${sri.matriculacion.url}") String urlMatriculacion,
            @Value("${sri.timeout.conexion:10}") int timeoutConexion,
            @Value("${sri.timeout.lectura:30}") int timeoutLectura) {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutConexion))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(httpClient);
        fabrica.setReadTimeout(Duration.ofSeconds(timeoutLectura));

        this.catastro = crearCliente(urlCatastro, fabrica);
        this.matriculacion = crearCliente(urlMatriculacion, fabrica);
    }

    private static RestClient crearCliente(String urlBase, JdkClientHttpRequestFactory fabrica) {
        return RestClient.builder()
                .baseUrl(urlBase)
                .requestFactory(fabrica)
                .defaultHeader(HttpHeaders.USER_AGENT, USER_AGENT)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE + ", text/plain, */*")
                .build();
    }

    /** Verifica si el RUC es contribuyente. */
    public boolean existeRuc(String ruc) {
        String cuerpo = ejecutar("verificar existencia del RUC", () -> catastro.get()
                .uri("/ConsolidadoContribuyente/existePorNumeroRuc?numeroRuc={ruc}", ruc)
                .retrieve()
                .body(String.class));
        return cuerpo != null && cuerpo.trim().equalsIgnoreCase("true");
    }

    /** Trae los datos del contribuyente. */
    public ContribuyenteSri obtenerContribuyente(String ruc) {
        List<ContribuyenteSri> lista = ejecutar("obtener datos del contribuyente", () -> catastro.get()
                .uri("/ConsolidadoContribuyente/obtenerPorNumerosRuc?&ruc={ruc}", ruc)
                .retrieve()
                .body(new ParameterizedTypeReference<List<ContribuyenteSri>>() {
                }));
        return (lista == null || lista.isEmpty()) ? null : lista.get(0);
    }

    /** Verifica si la placa existe. */
    public boolean existePlaca(String placa) {
        ResponseEntity<String> r = ejecutar("verificar existencia de la placa", () -> matriculacion.get()
                .uri("/BaseVehiculo/existePorNumeroPlaca?numeroPlaca={placa}", placa)
                .retrieve()
                .toEntity(String.class));
        return r.getStatusCode().value() == 200 && r.getBody() != null && !r.getBody().isBlank();
    }

    /** Trae los datos del vehiculo. */
    public VehiculoSri obtenerVehiculo(String placa) {
        return ejecutar("obtener datos del vehiculo", () -> matriculacion.get()
                .uri("/BaseVehiculo/obtenerPorNumeroPlacaOPorNumeroCampvOPorNumeroCpn?numeroPlacaCampvCpn={placa}", placa)
                .retrieve()
                .body(VehiculoSri.class));
    }

    /** Trae los valores a pagar de la matricula. */
    public List<RubroSri> obtenerRubros(long codigoVehiculo) {
        List<RubroSri> rubros = ejecutar("obtener valores de matricula", () -> matriculacion.get()
                .uri("/ConsultaRubros/obtenerPorCodigoVehiculo?codigoVehiculo={codigo}", codigoVehiculo)
                .retrieve()
                .body(new ParameterizedTypeReference<List<RubroSri>>() {
                }));
        return rubros == null ? List.of() : rubros;
    }

    private <T> T ejecutar(String operacion, java.util.function.Supplier<T> llamada) {
        long inicio = System.currentTimeMillis();
        try {
            T resultado = llamada.get();
            log.info("SRI -> {} ({} ms)", operacion, System.currentTimeMillis() - inicio);
            return resultado;
        } catch (RestClientException e) {
            throw new ServicioExternoException("El SRI no pudo " + operacion + ". Intente nuevamente en unos minutos.", e);
        }
    }
}
