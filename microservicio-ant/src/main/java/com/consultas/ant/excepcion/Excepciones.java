package com.consultas.ant.excepcion;

public final class Excepciones {

    private Excepciones() {
    }

    /** Cedula mal escrita (400). */
    public static class DatoInvalidoException extends RuntimeException {
        public DatoInvalidoException(String mensaje) {
            super(mensaje);
        }
    }

    /** La ANT fallo (caida, lenta o respuesta rara). En este caso se usa la cache. */
    public static class FallaAntException extends RuntimeException {
        public FallaAntException(String mensaje) {
            super(mensaje);
        }

        public FallaAntException(String mensaje, Throwable causa) {
            super(mensaje, causa);
        }
    }

    /** La ANT no tiene datos de esa cedula (404). */
    public static class SinRegistrosException extends RuntimeException {
        public SinRegistrosException(String mensaje) {
            super(mensaje);
        }
    }

    /** La ANT no responde y no hay cache (503). */
    public static class ServicioNoDisponibleException extends RuntimeException {
        public ServicioNoDisponibleException(String mensaje) {
            super(mensaje);
        }
    }
}
