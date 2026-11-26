package com.consultas.sri;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Microservicio SRI: consulta contribuyentes y vehiculos en el SRI. */
@SpringBootApplication
public class SriApplication {

    public static void main(String[] args) {
        SpringApplication.run(SriApplication.class, args);
    }
}
