package ec.cat.bl.product.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Retardo artificial para probar el timeout del BFF (sección 3.4).
 * Lee la propiedad app.delay-ms (por defecto 0). Con 3000, cada respuesta
 * de /products se demora 3 segundos. No afecta a la consola H2.
 */
@Slf4j
@Component
public class DelayFilter extends OncePerRequestFilter {

    private final long delayMs;

    public DelayFilter(@Value("${app.delay-ms:0}") long delayMs) {
        this.delayMs = delayMs;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return delayMs <= 0 || !request.getRequestURI().startsWith("/products");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        log.info("app.delay-ms={}: demorando {} {}", delayMs, request.getMethod(), request.getRequestURI());
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        chain.doFilter(request, response);
    }
}
