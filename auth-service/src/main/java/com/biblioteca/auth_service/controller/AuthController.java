package com.biblioteca.auth_service.controller;
import com.biblioteca.auth_service.dto.*; import com.biblioteca.auth_service.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor @Tag(name="Autenticación")
public class AuthController {
  private final AuthService service;
  @PostMapping("/register") public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest r) { return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(r)); }
  @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest r) { return service.login(r); }
  @GetMapping("/test") public String test() { return "Auth Biblioteca funcionando"; }
}
