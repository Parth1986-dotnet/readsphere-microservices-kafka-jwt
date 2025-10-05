package com.readsphere.gateway.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;

@Configuration
public class SecurityConfig {

  @Bean
  public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http,
                                                          CookieAuthConverter converter,
                                                          ReactiveAuthenticationManager authManager) {
    AuthenticationWebFilter jwtFilter = new AuthenticationWebFilter(authManager);
    jwtFilter.setServerAuthenticationConverter(converter);

    return http
        .csrf(ServerHttpSecurity.CsrfSpec::disable)
        .addFilterAt(jwtFilter, SecurityWebFiltersOrder.AUTHENTICATION)
        .authorizeExchange(ex -> ex
            .pathMatchers("/auth/**", "/actuator/**").permitAll()
            .pathMatchers(HttpMethod.GET, "/api/products/**").permitAll()
            .pathMatchers("/api/orders/**").authenticated()
            .anyExchange().permitAll()
        )
        .build();
  }
}
