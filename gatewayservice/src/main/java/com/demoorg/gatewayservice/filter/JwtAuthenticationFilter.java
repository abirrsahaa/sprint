package com.demoorg.gatewayservice.filter;

import com.demoorg.gatewayservice.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

    @Autowired
    private JwtUtil jwtUtil;

    public JwtAuthenticationFilter() {
        super(Config.class);
        // ❌ REMOVED setName() → not valid in Gateway filters
    }

    public static class Config {
        // Future config if needed
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {

            String path = exchange.getRequest().getURI().getPath();

            // ✅ Public routes bypass
            if (isPublicPath(path)) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest()
                    .getHeaders()
                    .getFirst("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return onError(exchange, "Missing or invalid Authorization header", 401);
            }

            String token = authHeader.substring(7);

            try {
                // ✅ Validate token
                if (!jwtUtil.validateToken(token)) {
                    return onError(exchange, "Invalid or expired token", 401);
                }

                // ✅ Extract details
                Long userId = jwtUtil.extractUserId(token);
                String email = jwtUtil.extractUsername(token);
                String role = jwtUtil.extractRole(token);

                // ✅ Add headers for downstream services
                ServerWebExchange modifiedExchange = exchange.mutate()
                        .request(exchange.getRequest().mutate()
                                .header("X-User-Id", String.valueOf(userId))
                                .header("X-User-Email", email)
                                .header("X-User-Role", role)
                                .build())
                        .build();

                return chain.filter(modifiedExchange);

            } catch (Exception e) {
                return onError(exchange, "Token validation failed: " + e.getMessage(), 401);
            }
        };
    }

    private boolean isPublicPath(String path) {
        return path.startsWith("/users/login") ||
               path.startsWith("/users/register") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/swagger-ui.html") ||
               path.startsWith("/actuator/health");
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, int status) {

        exchange.getResponse().setStatusCode(HttpStatus.valueOf(status));
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String body = String.format("{\"error\": \"%s\", \"status\": %d}", message, status);

        byte[] bytes = body.getBytes();
        DataBuffer buffer = exchange.getResponse()
                .bufferFactory()
                .wrap(bytes);

        // ✅ FIX: Mono.just instead of Mono.fromIterable
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}