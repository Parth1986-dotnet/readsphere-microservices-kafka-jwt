package com.readsphere.gateway.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class JwtReactiveAuthManager implements org.springframework.security.authentication.ReactiveAuthenticationManager {

  @Override
  public Mono<Authentication> authenticate(Authentication authentication) {
    // Authentication already built by converter; trust it.
    if (authentication instanceof AbstractAuthenticationToken token && token.isAuthenticated()) {
      return Mono.just(authentication);
    }
    // If coming from converter, mark as authenticated
    if (authentication != null) {
      ((AbstractAuthenticationToken) authentication).setAuthenticated(true);
      return Mono.just(authentication);
    }
    return Mono.empty();
  }
}
