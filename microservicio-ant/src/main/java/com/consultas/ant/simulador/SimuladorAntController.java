package com.consultas.ant.simulador;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulador de la ANT (solo en modo demo).
 * Falla al azar para probar la cache. Los datos son inventados.
 */
@RestController
@ConditionalOnProperty(name = "ant.simulador.habilitado", havingValue = "true")
public class SimuladorAntController {

    private final double probabilidadFalla;

    public SimuladorAntController(@Value("${ant.simulador.probabilidad-falla:0.5}") double probabilidadFalla) {
        this.probabilidadFalla = probabilidadFalla;
    }

    @GetMapping(value = "/simulador-ant/PortalWEB/paginas/clientes/clp_grid_citaciones.jsp",
            produces = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8")
    public ResponseEntity<String> consulta(@RequestParam("ps_identificacion") String cedula) {
        if (ThreadLocalRandom.current().nextDouble() < probabilidadFalla) {
            return ResponseEntity.status(502)
                    .contentType(MediaType.TEXT_HTML)
                    .body("<html><head><title>502 Bad Gateway</title></head><body><h1>502 Bad Gateway</h1></body></html>");
        }

        int semilla = Math.abs(cedula.hashCode());
        int puntos = 30 - (semilla % 4) * 3;
        int citaciones = semilla % 3;
        String tipo = new String[]{"B", "C", "E", "A"}[semilla % 4];

        StringBuilder filas = new StringBuilder();
        for (int i = 1; i <= citaciones; i++) {
            filas.append("<tr><td>").append(9_000_000 + semilla % 100_000 + i).append("</td>")
                    .append("<td>").append(LocalDate.now().minusMonths(i * 4L)).append("</td>")
                    .append("<td>Exceso de velocidad (simulado)</td>")
                    .append("<td>").append(i * 3).append("</td>")
                    .append("<td>$").append(i * 115).append(".00</td>")
                    .append("<td>PENDIENTE</td></tr>");
        }

        String html = """
                <html><head><meta charset="UTF-8"><title>ANT - Consulta de Citaciones (SIMULADOR)</title></head>
                <body>
                  <h3>SIMULADOR ANT - datos ficticios</h3>
                  <table>
                    <tr><td>Identificaci&oacute;n:</td><td>%s</td></tr>
                    <tr><td>Nombre:</td><td>CONDUCTOR DE PRUEBA %s</td></tr>
                    <tr><td>Tipo de Licencia:</td><td>%s</td></tr>
                    <tr><td>Fecha de Expiraci&oacute;n:</td><td>%s</td></tr>
                    <tr><td>Puntos:</td><td>%d</td></tr>
                  </table>
                  <table>
                    <tr><th>Citaci&oacute;n</th><th>Fecha</th><th>Infracci&oacute;n</th><th>Puntos</th><th>Valor</th><th>Estado</th></tr>
                    %s
                  </table>
                </body></html>
                """.formatted(cedula, cedula.substring(6), tipo, LocalDate.now().plusYears(3), puntos, filas);
        return ResponseEntity.ok(html);
    }
}
