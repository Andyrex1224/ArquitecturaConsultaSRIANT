package com.consultas.ant.excepcion;

import com.consultas.ant.excepcion.Excepciones.DatoInvalidoException;
import com.consultas.ant.excepcion.Excepciones.ServicioNoDisponibleException;
import com.consultas.ant.excepcion.Excepciones.SinRegistrosException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Convierte los errores en una respuesta JSON. */
@RestControllerAdvice
public class GestorExcepciones {

    private static final Logger log = LoggerFactory.getLogger(GestorExcepciones.class);

    @ExceptionHandler(DatoInvalidoException.class)
    public ResponseEntity<Map<String, Object>> datoInvalido(DatoInvalidoException e, HttpServletRequest req) {
        return respuesta(HttpStatus.BAD_REQUEST, e.getMessage(), req);
    }

    @ExceptionHandler(SinRegistrosException.class)
    public ResponseEntity<Map<String, Object>> sinRegistros(SinRegistrosException e, HttpServletRequest req) {
        return respuesta(HttpStatus.NOT_FOUND, e.getMessage(), req);
    }

    @ExceptionHandler(ServicioNoDisponibleException.class)
    public ResponseEntity<Map<String, Object>> noDisponible(ServicioNoDisponibleException e, HttpServletRequest req) {
        return respuesta(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage(), req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> general(Exception e, HttpServletRequest req) {
        log.error("Error inesperado", e);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del Microservicio ANT", req);
    }

    private ResponseEntity<Map<String, Object>> respuesta(HttpStatus estado, String mensaje, HttpServletRequest req) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("fecha", LocalDateTime.now().toString());
        cuerpo.put("estado", estado.value());
        cuerpo.put("error", estado.getReasonPhrase());
        cuerpo.put("mensaje", mensaje);
        cuerpo.put("origen", "Microservicio ANT");
        cuerpo.put("ruta", req.getRequestURI());
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
