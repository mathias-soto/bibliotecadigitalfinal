package com.biblioteca.notificacion_service.controller; import com.biblioteca.notificacion_service.dto.*; import com.biblioteca.notificacion_service.service.*; import io.swagger.v3.oas.annotations.tags.Tag; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/notificaciones") @RequiredArgsConstructor @Tag(name="Notificaciones")
public class NotificacionController { private final NotificacionService service;
  @PostMapping public ResponseEntity<NotificacionResponse> enviar(@Valid @RequestBody NotificacionRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.enviar(r));}
  @GetMapping public List<NotificacionResponse> listar(){return service.listar();}
  @GetMapping("/{id}") public NotificacionResponse buscar(@PathVariable Long id){return service.buscar(id);}
  @GetMapping("/usuario/{id}") public List<NotificacionResponse> usuario(@PathVariable Long id){return service.porUsuario(id);}
  @GetMapping("/tipo/{tipo}") public List<NotificacionResponse> tipo(@PathVariable String tipo){return service.porTipo(tipo);}
  @PostMapping("/{id}/reenviar") public NotificacionResponse reenviar(@PathVariable Long id){return service.reenviar(id);}
}
