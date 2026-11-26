package com.consultas.ant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Microservicio ANT: consulta los puntos de la licencia y guarda una copia en cache. */
@SpringBootApplication
public class AntApplication {

    public static void main(String[] args) {
        SpringApplication.run(AntApplication.class, args);
    }
}
