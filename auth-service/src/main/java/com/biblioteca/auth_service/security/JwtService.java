package com.biblioteca.auth_service.security;
import com.biblioteca.auth_service.model.UsuarioAuth;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
@Service
public class JwtService {
  @Value("${jwt.secret}") private String secret;
  @Value("${jwt.expiration-ms:86400000}") private long expirationMs;
  public String generar(UsuarioAuth u) {
    Date ahora=new Date();
    return Jwts.builder().subject(u.getEmail()).claim("rol",u.getRol().name()).claim("usuarioId",u.getId())
      .issuedAt(ahora).expiration(new Date(ahora.getTime()+expirationMs)).signWith(clave()).compact();
  }
  private SecretKey clave() { return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); }
}
