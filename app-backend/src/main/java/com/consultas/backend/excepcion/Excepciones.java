package com.consultas.backend.excepcion;

public final class Excepciones {

    private Excepciones() {
    }

    /** Dato invalido (400). */
    public static class ValidacionException extends RuntimeException {
        private final String campo;

        public ValidacionException(String campo, String mensaje) {
            super(mensaje);
            this.campo = campo;
        }

        public String campo() {
            return campo;
        }
    }

    /** Error que viene de un microservicio. */
    public static class MicroservicioException extends RuntimeException {
        private final int estado;
        private final String origen;

        public MicroservicioException(int estado, String origen, String mensaje) {
            super(mensaje);
            this.estado = estado;
            this.origen = origen;
        }

        public int estado() {
            return estado;
        }

        public String origen() {
            return origen;
        }
    }
}
