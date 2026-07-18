package com.biblioteca.api_gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {
  @Value("${jwt.secret}") private String secret;
  private static final List<String> PUBLICAS = List.of(
    "/api/auth/login", "/api/auth/register", "/api/auth/test", "/actuator/health"
  );
  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String path = exchange.getRequest().getURI().getPath();
    if (PUBLICAS.stream().anyMatch(path::startsWith) || path.contains("/v3/api-docs") || path.contains("/swagger-ui")) {
      return chain.filter(exchange);
    }
    String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (auth == null || !auth.startsWith("Bearer ")) return rechazar(exchange, "Token JWT requerido");
    try {
      SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
      Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(auth.substring(7)).getPayload();
      ServerWebExchange nuevo = exchange.mutate().request(r -> r
        .header("X-Usuario-Email", claims.getSubject())
        .header("X-Usuario-Rol", String.valueOf(claims.get("rol")))).build();
      return chain.filter(nuevo);
    } catch (Exception e) {
      return rechazar(exchange, "Token JWT inválido o vencido");
    }
  }
  private Mono<Void> rechazar(ServerWebExchange exchange, String mensaje) {
    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
    exchange.getResponse().getHeaders().add("Content-Type", "application/json");
    byte[] body = ("{\"estado\":401,\"mensaje\":\"" + mensaje + "\"}").getBytes(StandardCharsets.UTF_8);
    return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
  }
  @Override public int getOrder() { return -1; }
}
