package com.consultas.backend.excepcion;

import com.consultas.backend.excepcion.Excepciones.MicroservicioException;
import com.consultas.backend.excepcion.Excepciones.ValidacionException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Convierte los errores en un JSON que la pagina puede mostrar. */
@RestControllerAdvice
public class GestorExcepciones {

    private static final Logger log = LoggerFactory.getLogger(GestorExcepciones.class);

    @ExceptionHandler(ValidacionException.class)
    public ResponseEntity<Map<String, Object>> validacion(ValidacionException e, HttpServletRequest req) {
        Map<String, Object> cuerpo = cuerpo(HttpStatus.BAD_REQUEST.value(), e.getMessage(), "APP Backend", req);
        cuerpo.put("campo", e.campo());
        return ResponseEntity.badRequest().body(cuerpo);
    }

    @ExceptionHandler(MicroservicioException.class)
    public ResponseEntity<Map<String, Object>> microservicio(MicroservicioException e, HttpServletRequest req) {
        return ResponseEntity.status(e.estado()).body(cuerpo(e.estado(), e.getMessage(), e.origen(), req));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonInvalido(HttpMessageNotReadableException e, HttpServletRequest req) {
        return ResponseEntity.badRequest()
                .body(cuerpo(400, "El cuerpo de la solicitud no es un JSON valido.", "APP Backend", req));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> general(Exception e, HttpServletRequest req) {
        log.error("Error inesperado", e);
        return ResponseEntity.internalServerError()
                .body(cuerpo(500, "Error interno del APP Backend.", "APP Backend", req));
    }

    private static Map<String, Object> cuerpo(int estado, String mensaje, String origen, HttpServletRequest req) {
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("fecha", LocalDateTime.now().toString());
        c.put("estado", estado);
        c.put("mensaje", mensaje);
        c.put("origen", origen);
        c.put("ruta", req.getRequestURI());
        return c;
    }
}
