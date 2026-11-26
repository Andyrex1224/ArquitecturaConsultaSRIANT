package com.consultas.backend.validador;

import com.consultas.backend.excepcion.Excepciones.ValidacionException;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.regex.Pattern;

/** Valida el correo, el RUC, la placa y la cedula. */
@Component
public class ValidadorDatos {

    private static final Pattern CORREO = Pattern.compile("^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$");

    public String correo(String correo) {
        String c = correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
        if (c.isEmpty()) {
            throw new ValidacionException("correo", "Ingrese su correo electronico.");
        }
        if (c.length() > 120 || !CORREO.matcher(c).matches()) {
            throw new ValidacionException("correo", "El correo electronico no tiene un formato valido.");
        }
        return c;
    }

    /** RUC de persona natural = cedula + 001. */
    public String rucPersonaNatural(String ruc) {
        String r = ruc == null ? "" : ruc.trim();
        if (!r.matches("\\d{13}")) {
            throw new ValidacionException("ruc", "El RUC debe tener exactamente 13 digitos.");
        }
        int tercerDigito = r.charAt(2) - '0';
        if (tercerDigito == 6 || tercerDigito == 9) {
            throw new ValidacionException("ruc", "El RUC ingresado corresponde a una sociedad o entidad publica, no a una persona natural.");
        }
        if (!r.endsWith("001")) {
            throw new ValidacionException("ruc", "El RUC de una persona natural debe terminar en 001.");
        }
        if (!cedulaValida(r.substring(0, 10))) {
            throw new ValidacionException("ruc", "Los 10 primeros digitos del RUC no forman una cedula valida.");
        }
        return r;
    }

    public String placa(String placa) {
        String p = placa == null ? "" : placa.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        if (p.isEmpty()) {
            throw new ValidacionException("placa", "Ingrese la placa del vehiculo.");
        }
        if (!p.matches("[A-Z]{3}\\d{3,4}") && !p.matches("[A-Z]{2}\\d{3}[A-Z]")) {
            throw new ValidacionException("placa", "Formato de placa invalido. Ejemplos: PBA1234 (auto) o IB123C (moto).");
        }
        return p;
    }

    public String cedula(String cedula) {
        String c = cedula == null ? "" : cedula.trim();
        if (!cedulaValida(c)) {
            throw new ValidacionException("cedula", "La cedula no es valida.");
        }
        return c;
    }

    /** Revisa el ultimo digito (verificador) de la cedula. */
    public static boolean cedulaValida(String cedula) {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            return false;
        }
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (!((provincia >= 1 && provincia <= 24) || provincia == 30) || cedula.charAt(2) > '5') {
            return false;
        }
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int d = (cedula.charAt(i) - '0') * (i % 2 == 0 ? 2 : 1);
            suma += d > 9 ? d - 9 : d;
        }
        return (10 - suma % 10) % 10 == cedula.charAt(9) - '0';
    }
}
