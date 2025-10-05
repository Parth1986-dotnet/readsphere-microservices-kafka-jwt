package com.readsphere.gateway.auth;

import com.readsphere.gateway.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

  private final JwtService jwt;
  private final String cookieName;
  private final String sameSite;
  private final boolean secure;
  private final String domain;
  private final String path;

  public AuthController(JwtService jwt,
                        @Value("${security.jwt.cookieName}") String cookieName,
                        @Value("${security.jwt.sameSite:Lax}") String sameSite,
                        @Value("${security.jwt.secure:false}") boolean secure,
                        @Value("${security.jwt.domain:}") String domain,
                        @Value("${security.jwt.path:/}") String path) {
    this.jwt = jwt; this.cookieName = cookieName; this.sameSite = sameSite; this.secure = secure; this.domain = domain; this.path = path;
  }

  public record LoginRequest(String username, String password) {}

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody LoginRequest req) {
    String user = System.getenv().getOrDefault("DEMO_USERNAME", "user@readsphere.com");
    String pass = System.getenv().getOrDefault("DEMO_PASSWORD", "password");
    if (req == null || req.username() == null || req.password() == null) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "username/password required"));
    }
    if (!user.equals(req.username()) || !pass.equals(req.password())) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "invalid_credentials"));
    }
    String token = jwt.generate(req.username(), Map.of("role", "USER"));
    ResponseCookie.ResponseCookieBuilder cookieBuilder = ResponseCookie.from(cookieName, token)
        .httpOnly(true)
        .path(path)
        .sameSite(sameSite);

    if (secure) cookieBuilder = cookieBuilder.secure(true);
    if (domain != null && !domain.isBlank()) cookieBuilder = cookieBuilder.domain(domain);

    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookieBuilder.build().toString())
        .body(Map.of("status", "ok"));
  }

  @PostMapping("/logout")
  public ResponseEntity<?> logout() {
    ResponseCookie cookie = ResponseCookie.from(cookieName, "")
        .httpOnly(true)
        .maxAge(0)
        .path(path == null ? "/" : path)
        .sameSite(sameSite)
        .build();
    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie.toString())
        .body(Map.of("status", "ok"));
  }
}
