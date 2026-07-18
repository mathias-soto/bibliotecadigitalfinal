package com.biblioteca.prestamo_service.controller; import com.biblioteca.prestamo_service.dto.*; import com.biblioteca.prestamo_service.service.*; import io.swagger.v3.oas.annotations.tags.Tag; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/prestamos") @RequiredArgsConstructor @Tag(name="Préstamos y devoluciones")
public class PrestamoController { private final PrestamoService service;
  @PostMapping public ResponseEntity<PrestamoResponse> crear(@Valid @RequestBody PrestamoRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(r));}
  @GetMapping public List<PrestamoResponse> listar(){return service.listar();}
  @GetMapping("/{id}") public PrestamoResponse buscar(@PathVariable Long id){return service.buscar(id);}
  @GetMapping("/usuario/{id}") public List<PrestamoResponse> usuario(@PathVariable Long id){return service.porUsuario(id);}
  @GetMapping("/activos") public List<PrestamoResponse> activos(){return service.activos();}
  @PutMapping("/{id}/devolver") public PrestamoResponse devolver(@PathVariable Long id){return service.devolver(id);}
  @PostMapping("/procesar-vencidos") public Map<String,Integer> vencidos(){return Map.of("prestamosVencidos",service.procesarVencidos());}
}
