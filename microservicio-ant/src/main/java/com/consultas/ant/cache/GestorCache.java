package com.consultas.ant.cache;

import com.consultas.ant.modelo.Modelos.EntradaCache;
import com.consultas.ant.modelo.Modelos.InformacionLicencia;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Guarda y lee la cache de la ANT.
 * Usa Redis. Si Redis no esta, guarda en archivos JSON (carpeta cache-ant).
 */
@Component
public class GestorCache {

    private static final Logger log = LoggerFactory.getLogger(GestorCache.class);
    private static final String PREFIJO = "ant:licencia:";
    private static final Duration PAUSA_REDIS_CAIDO = Duration.ofSeconds(30);

    private final StringRedisTemplate redis;
    private final JsonMapper json;
    private final boolean usarRedis;
    private final Duration ttl;
    private final Path carpeta;

    private volatile Instant redisCaidoHasta = Instant.MIN;

    public GestorCache(StringRedisTemplate redis,
                       JsonMapper json,
                       @Value("${ant.cache.tipo:redis}") String tipo,
                       @Value("${ant.cache.ttl-horas:168}") long ttlHoras,
                       @Value("${ant.cache.carpeta:cache-ant}") String carpeta) {
        this.redis = redis;
        this.json = json;
        this.usarRedis = "redis".equalsIgnoreCase(tipo);
        this.ttl = Duration.ofHours(ttlHoras);
        this.carpeta = Path.of(carpeta).toAbsolutePath();
    }

    public void guardar(InformacionLicencia licencia) {
        EntradaCache entrada = new EntradaCache(licencia, Instant.now().toString());
        String valor = json.writeValueAsString(entrada);
        if (redisDisponible()) {
            try {
                redis.opsForValue().set(PREFIJO + licencia.cedula(), valor, ttl);
                log.info("Cache[Redis] guardado {}", licencia.cedula());
                return;
            } catch (RuntimeException e) {
                marcarRedisCaido(e);
            }
        }
        guardarArchivo(licencia.cedula(), valor);
    }

    public Optional<EntradaCache> obtener(String cedula) {
        String valor = null;
        if (redisDisponible()) {
            try {
                valor = redis.opsForValue().get(PREFIJO + cedula);
            } catch (RuntimeException e) {
                marcarRedisCaido(e);
            }
        }
        if (valor == null) {
            valor = leerArchivo(cedula);
        }
        if (valor == null) {
            return Optional.empty();
        }
        try {
            EntradaCache entrada = json.readValue(valor, EntradaCache.class);
            if (Duration.between(Instant.parse(entrada.fechaConsulta()), Instant.now()).compareTo(ttl) > 0) {
                return Optional.empty(); // ya vencio
            }
            return Optional.of(entrada);
        } catch (RuntimeException e) {
            log.warn("Entrada de cache corrupta para {}: {}", cedula, e.getMessage());
            return Optional.empty();
        }
    }

    public void eliminar(String cedula) {
        if (redisDisponible()) {
            try {
                redis.delete(PREFIJO + cedula);
            } catch (RuntimeException e) {
                marcarRedisCaido(e);
            }
        }
        try {
            Files.deleteIfExists(archivo(cedula));
        } catch (IOException e) {
            log.warn("No se pudo eliminar el archivo de cache de {}", cedula);
        }
    }

    public Map<String, Object> resumen() {
        Map<String, Object> r = new LinkedHashMap<>();
        boolean redisOk = usarRedis && probarRedis();
        r.put("almacenamientoActivo", redisOk ? "REDIS" : "ARCHIVOS (respaldo)");
        r.put("redisConfigurado", usarRedis);
        r.put("redisDisponible", redisOk);
        r.put("ttlHoras", ttl.toHours());
        r.put("carpetaRespaldo", carpeta.toString());
        try (Stream<Path> archivos = Files.exists(carpeta) ? Files.list(carpeta) : Stream.empty()) {
            r.put("entradasEnArchivos", archivos.count());
        } catch (IOException e) {
            r.put("entradasEnArchivos", "desconocido");
        }
        return r;
    }

    // ----------------- Redis -----------------

    private boolean redisDisponible() {
        return usarRedis && Instant.now().isAfter(redisCaidoHasta);
    }

    private boolean probarRedis() {
        try {
            redis.hasKey(PREFIJO + "ping");
            redisCaidoHasta = Instant.MIN;
            return true;
        } catch (RuntimeException e) {
            marcarRedisCaido(e);
            return false;
        }
    }

    private void marcarRedisCaido(RuntimeException e) {
        if (Instant.now().isAfter(redisCaidoHasta)) {
            log.warn("Redis no disponible ({}). Se usa el respaldo en archivos durante {} s.",
                    e.getClass().getSimpleName(), PAUSA_REDIS_CAIDO.toSeconds());
        }
        redisCaidoHasta = Instant.now().plus(PAUSA_REDIS_CAIDO);
    }

    // ----------------- Respaldo en archivos -----------------

    private Path archivo(String cedula) {
        return carpeta.resolve(cedula.replaceAll("\\D", "") + ".json");
    }

    private synchronized void guardarArchivo(String cedula, String valor) {
        try {
            Files.createDirectories(carpeta);
            Path tmp = carpeta.resolve(cedula + ".tmp");
            Files.writeString(tmp, valor, StandardCharsets.UTF_8);
            Files.move(tmp, archivo(cedula), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            log.info("Cache[Archivo] guardado {}", cedula);
        } catch (IOException e) {
            log.error("No se pudo guardar la cache en archivo para {}", cedula, e);
        }
    }

    private String leerArchivo(String cedula) {
        Path p = archivo(cedula);
        try {
            return Files.exists(p) ? Files.readString(p, StandardCharsets.UTF_8) : null;
        } catch (IOException e) {
            return null;
        }
    }
}
