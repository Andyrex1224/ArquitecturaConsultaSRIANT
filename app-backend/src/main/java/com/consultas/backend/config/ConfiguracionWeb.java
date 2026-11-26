package com.consultas.backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/** Muestra la pagina web (carpeta app-web) en http://localhost:8080 y permite llamadas desde otros sitios (CORS). */
@Configuration
public class ConfiguracionWeb implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(ConfiguracionWeb.class);

    private final Path carpetaWeb;

    public ConfiguracionWeb(@Value("${app.web.carpeta:}") String carpeta) {
        this.carpetaWeb = Stream.of(carpeta, "app-web", "../app-web")
                .filter(c -> c != null && !c.isBlank())
                .map(c -> Path.of(c).toAbsolutePath().normalize())
                .filter(p -> Files.exists(p.resolve("index.html")))
                .findFirst()
                .orElse(null);
        if (carpetaWeb == null) {
            log.warn("No se encontro la carpeta app-web; solo estara disponible la API REST.");
        } else {
            log.info("APP WEB publicada desde {}", carpetaWeb);
        }
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "OPTIONS");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        if (carpetaWeb != null) {
            registry.addResourceHandler("/**")
                    .addResourceLocations(carpetaWeb.toUri().toString())
                    .setCachePeriod(0);
        }
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        if (carpetaWeb != null) {
            registry.addViewController("/").setViewName("forward:/index.html");
        }
    }
}
