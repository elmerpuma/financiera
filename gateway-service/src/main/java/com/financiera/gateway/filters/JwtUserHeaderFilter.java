package com.financiera.gateway.filters;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtUserHeaderFilter implements GlobalFilter, Ordered {
  private final ReactiveJwtDecoder decoder;
  public JwtUserHeaderFilter(ReactiveJwtDecoder decoder) { this.decoder = decoder; }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (auth != null && auth.startsWith("Bearer ")) {
      String token = auth.substring(7);
      return decoder.decode(token)
        .map(Jwt::getSubject)
        .map(sub -> exchange.getRequest().mutate().header("X-User-Id", sub).build())
        .flatMap(req -> chain.filter(exchange.mutate().request(req).build()))
        .onErrorResume(e -> chain.filter(exchange));
    }
    return chain.filter(exchange);
  }

  @Override
  public int getOrder() { return -1; }
}