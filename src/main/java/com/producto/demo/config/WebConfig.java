package com.producto.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;

@Configuration
public class WebConfig implements WebMvcConfigurer, HandlerInterceptor {
    private final String origin;
    private final byte[] key;
    private final boolean demo;

    public WebConfig(Environment env, @Value("${catalog.origin}") String origin,
                     @Value("${catalog.service-key:}") String key) {
        if (env.matchesProfiles("demo & externo")) throw new IllegalStateException("Elige un único perfil");
        demo = env.matchesProfiles("demo");
        if (!demo && (key.isBlank() || key.length() < 32))
            throw new IllegalStateException("Configura SERVICE_KEY con al menos 32 caracteres");
        if (origin.contains("*")) throw new IllegalArgumentException("Usa un origen concreto");
        this.origin = origin;
        this.key = key.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/v1/**").allowedOrigins(origin)
                .allowedMethods("GET", "POST", "DELETE", "PATCH")
                .allowedHeaders("Content-Type", "Accept");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        response.setHeader("X-Content-Type-Options", "nosniff");
        if (demo || "OPTIONS".equals(request.getMethod())) return true;
        if (Set.of("GET", "HEAD").contains(request.getMethod()) && request.getParameter("user_id") == null)
            return true;
        String supplied = request.getHeader("X-Service-Key");
        if (supplied != null && MessageDigest.isEqual(key, supplied.getBytes(StandardCharsets.UTF_8))) return true;
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }
}
