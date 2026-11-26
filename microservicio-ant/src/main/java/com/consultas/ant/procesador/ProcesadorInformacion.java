package com.consultas.ant.procesador;

import com.consultas.ant.excepcion.Excepciones.FallaAntException;
import com.consultas.ant.excepcion.Excepciones.SinRegistrosException;
import com.consultas.ant.modelo.Modelos.InformacionLicencia;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Lee el HTML de la ANT y saca los puntos, el nombre y las citaciones. */
@Component
public class ProcesadorInformacion {

    private static final Pattern PUNTOS_TEXTO =
            Pattern.compile("puntos?(?:\\s+de\\s+licencia)?(?:\\s+actuales)?\\s*[:=]?\\s*(-?\\d{1,2})\\b");
    private static final Pattern SIN_REGISTROS =
            Pattern.compile("no\\s+(se\\s+)?(encontr|existe|registra|tiene\\s+licencia)|sin\\s+registros|identificacion\\s+no\\s+valida");

    public InformacionLicencia procesar(String cedula, String html) {
        if (html == null || html.isBlank()) {
            throw new FallaAntException("La ANT devolvio una pagina vacia");
        }
        Document doc = Jsoup.parse(html);
        String textoPlano = normalizar(doc.body() == null ? "" : doc.body().text());

        if (textoPlano.contains("bad gateway") || textoPlano.contains("service unavailable")
                || textoPlano.contains("internal server error")) {
            throw new FallaAntException("La ANT devolvio una pagina de error");
        }

        Map<String, String> pares = extraerPares(doc);
        Integer puntos = buscarEntero(pares, "punto");
        if (puntos == null) {
            Matcher m = PUNTOS_TEXTO.matcher(textoPlano);
            if (m.find()) {
                puntos = Integer.parseInt(m.group(1));
            }
        }

        if (puntos == null) {
            if (SIN_REGISTROS.matcher(textoPlano).find()) {
                throw new SinRegistrosException("La ANT no registra licencia ni puntos para la cedula " + cedula + ".");
            }
            // No se encontraron los puntos: no se guarda en cache.
            throw new FallaAntException("No se pudo interpretar la respuesta de la ANT (no se encontraron los puntos)");
        }

        String nombre = buscar(pares, "nombre", "apellido", "conductor", "titular");
        String tipo = buscar(pares, "tipo de licencia", "tipo licencia", "categoria", "licencia");
        String expira = buscar(pares, "expira", "caduc", "vigencia", "valida hasta", "hasta");

        Map<String, String> otros = new LinkedHashMap<>(pares);
        otros.keySet().removeIf(k -> k.contains("punto"));

        return new InformacionLicencia(cedula, nombre, tipo, puntos, expira, otros, extraerCitaciones(doc));
    }

    /** Busca pares "Etiqueta: valor", por ejemplo "Puntos: 30". */
    private static Map<String, String> extraerPares(Document doc) {
        Map<String, String> pares = new LinkedHashMap<>();
        for (Element el : doc.select("td, th, label, span, b, strong, dt")) {
            String propio = el.ownText().trim();
            if (propio.isEmpty() || propio.length() > 40) {
                continue;
            }
            // Caso "Etiqueta: valor" dentro del mismo elemento
            int dosPuntos = propio.indexOf(':');
            if (dosPuntos > 0 && dosPuntos < propio.length() - 1) {
                guardar(pares, propio.substring(0, dosPuntos), propio.substring(dosPuntos + 1));
                continue;
            }
            // Caso "<td>Etiqueta:</td><td>valor</td>"
            if (propio.endsWith(":") || el.tagName().equals("th") || el.tagName().equals("dt")) {
                Element siguiente = el.nextElementSibling();
                // Si el siguiente tambien es un titulo, no es un par
                if (siguiente != null && !siguiente.tagName().equals("th") && !siguiente.text().isBlank()) {
                    guardar(pares, propio.replace(":", ""), siguiente.text());
                }
            }
        }
        return pares;
    }

    private static void guardar(Map<String, String> pares, String etiqueta, String valor) {
        String clave = normalizar(etiqueta).trim();
        String v = valor.trim();
        if (!clave.isEmpty() && !v.isEmpty() && clave.length() <= 40 && v.length() <= 200) {
            pares.putIfAbsent(clave, v);
        }
    }

    /** Lee la tabla de citaciones. */
    private static List<Map<String, String>> extraerCitaciones(Document doc) {
        List<Map<String, String>> filas = new ArrayList<>();
        for (Element tabla : doc.select("table")) {
            Elements encabezados = tabla.select("tr:first-child th, thead th");
            if (encabezados.isEmpty()) {
                continue;
            }
            String textoEncabezado = normalizar(encabezados.text());
            if (!textoEncabezado.contains("citaci") && !textoEncabezado.contains("infracci")) {
                continue;
            }
            List<String> columnas = encabezados.eachText();
            for (Element tr : tabla.select("tr")) {
                Elements celdas = tr.select("td");
                if (celdas.isEmpty()) {
                    continue;
                }
                Map<String, String> fila = new LinkedHashMap<>();
                for (int i = 0; i < celdas.size() && i < columnas.size(); i++) {
                    fila.put(columnas.get(i), celdas.get(i).text());
                }
                filas.add(fila);
            }
            break;
        }
        return filas;
    }

    private static Integer buscarEntero(Map<String, String> pares, String fragmentoClave) {
        String valor = buscar(pares, fragmentoClave);
        if (valor == null) {
            return null;
        }
        Matcher m = Pattern.compile("-?\\d+").matcher(valor);
        return m.find() ? Integer.parseInt(m.group()) : null;
    }

    private static String buscar(Map<String, String> pares, String... fragmentos) {
        for (String f : fragmentos) {
            for (Map.Entry<String, String> e : pares.entrySet()) {
                if (e.getKey().contains(f)) {
                    return e.getValue();
                }
            }
        }
        return null;
    }

    /** Pasa a minusculas y quita las tildes. */
    private static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
