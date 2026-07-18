package com.biblioteca.usuario_service.controller;
import com.biblioteca.usuario_service.dto.*; import com.biblioteca.usuario_service.service.*; import io.swagger.v3.oas.annotations.tags.Tag; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/usuarios") @RequiredArgsConstructor @Tag(name="Usuarios y perfiles")
public class UsuarioController {
  private final UsuarioService service;
  @GetMapping public List<UsuarioResponse> listar(){return service.listar();}
  @GetMapping("/{id}") public UsuarioResponse buscar(@PathVariable Long id){return service.buscar(id);}
  @GetMapping("/email") public UsuarioResponse porEmail(@RequestParam String email){return service.buscarPorEmail(email);}
  @GetMapping("/rol/{rol}") public List<UsuarioResponse> porRol(@PathVariable String rol){return service.porRol(rol);}
  @PostMapping public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(r));}
  @PutMapping("/{id}") public UsuarioResponse actualizar(@PathVariable Long id,@Valid @RequestBody UsuarioRequest r){return service.actualizar(id,r);}
  @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id){service.eliminar(id);}
}
