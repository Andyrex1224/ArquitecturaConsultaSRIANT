package com.consultas.sri.excepcion;

/** Errores del microservicio. */
public final class Excepciones {

    private Excepciones() {
    }

    /** Dato mal escrito (400). */
    public static class DatoInvalidoException extends RuntimeException {
        public DatoInvalidoException(String mensaje) {
            super(mensaje);
        }
    }

    /** No existe en el SRI (404). */
    public static class NoEncontradoException extends RuntimeException {
        public NoEncontradoException(String mensaje) {
            super(mensaje);
        }
    }

    /** No cumple una regla, por ejemplo no es persona natural (422). */
    public static class ReglaNegocioException extends RuntimeException {
        public ReglaNegocioException(String mensaje) {
            super(mensaje);
        }
    }

    /** El SRI fallo (502). */
    public static class ServicioExternoException extends RuntimeException {
        public ServicioExternoException(String mensaje, Throwable causa) {
            super(mensaje, causa);
        }
    }
}
