package com.readsphere.gateway.security;

import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpCookie;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Component
public class CookieAuthConverter implements ServerAuthenticationConverter {

  private final JwtService jwt;
  private final String cookieName;

  public CookieAuthConverter(JwtService jwt, @Value("${security.jwt.cookieName}") String cookieName) {
    this.jwt = jwt; this.cookieName = cookieName;
  }

  @Override
  public Mono<Authentication> convert(ServerWebExchange exchange) {
    ServerHttpRequest request = exchange.getRequest();
    HttpCookie cookie = request.getCookies().getFirst(cookieName);
    if (cookie == null) return Mono.empty();
    try {
      Claims claims = jwt.parse(cookie.getValue());
      String sub = claims.getSubject();
      Object roleObj = claims.get("role");
      List<SimpleGrantedAuthority> auths = List.of(new SimpleGrantedAuthority("ROLE_" + (roleObj == null ? "USER" : roleObj.toString())));
      return Mono.just(new UsernamePasswordAuthenticationToken(sub, "N/A", auths));
    } catch (Exception e) {
      return Mono.empty();
    }
  }
}
