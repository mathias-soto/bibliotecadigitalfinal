package com.biblioteca.auth_service.service;
import com.biblioteca.auth_service.dto.*;
import com.biblioteca.auth_service.exception.*;
import com.biblioteca.auth_service.model.*;
import com.biblioteca.auth_service.repository.UsuarioAuthRepository;
import com.biblioteca.auth_service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
  private final UsuarioAuthRepository repository; private final PasswordEncoder encoder; private final JwtService jwtService;
  public AuthResponse registrar(RegistroRequest r) {
    if(repository.existsByEmail(r.email())) throw new ReglaNegocioException("El correo ya está registrado");
    Rol rol;
    try { rol = r.rol()==null || r.rol().isBlank() ? Rol.USUARIO : Rol.valueOf(r.rol().toUpperCase()); }
    catch(Exception e) { throw new IllegalArgumentException("Rol inválido. Use ADMIN, BIBLIOTECARIO o USUARIO"); }
    UsuarioAuth u=repository.save(UsuarioAuth.builder().nombre(r.nombre()).email(r.email().toLowerCase()).password(encoder.encode(r.password())).rol(rol).activo(true).build());
    return respuesta(u,"Usuario registrado correctamente");
  }
  public AuthResponse login(LoginRequest r) {
    UsuarioAuth u=repository.findByEmail(r.email().toLowerCase()).orElseThrow(()->new RecursoNoEncontradoException("Credenciales inválidas"));
    if(!u.isActivo() || !encoder.matches(r.password(),u.getPassword())) throw new ReglaNegocioException("Credenciales inválidas");
    return respuesta(u,"Inicio de sesión correcto");
  }
  private AuthResponse respuesta(UsuarioAuth u,String mensaje) { return new AuthResponse(jwtService.generar(u),"Bearer",mensaje,u.getId(),u.getNombre(),u.getEmail(),u.getRol().name()); }
}
