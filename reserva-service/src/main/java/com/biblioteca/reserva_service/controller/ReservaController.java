package com.biblioteca.reserva_service.controller; import com.biblioteca.reserva_service.client.dto.LibroDTO; import com.biblioteca.reserva_service.dto.*; import com.biblioteca.reserva_service.service.*; import io.swagger.v3.oas.annotations.tags.Tag; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/reservas") @RequiredArgsConstructor @Tag(name="Reservas")
public class ReservaController { private final ReservaService service;
  @PostMapping public ResponseEntity<ReservaResponse> crear(@Valid @RequestBody ReservaRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(r));}
  @GetMapping public List<ReservaResponse> listar(){return service.listar();}
  @GetMapping("/{id}") public ReservaResponse buscar(@PathVariable Long id){return service.buscar(id);}
  @GetMapping("/usuario/{id}") public List<ReservaResponse> usuario(@PathVariable Long id){return service.porUsuario(id);}
  @GetMapping("/activas") public List<ReservaResponse> activas(){return service.activas();}
  @GetMapping("/disponibilidad/{idLibro}") public LibroDTO disponibilidad(@PathVariable Long idLibro){return service.disponibilidad(idLibro);}
  @PutMapping("/{id}/cancelar") public ReservaResponse cancelar(@PathVariable Long id){return service.cancelar(id);}
  @PutMapping("/{id}/completar") public ReservaResponse completar(@PathVariable Long id){return service.completar(id);}
  @PostMapping("/procesar-vencidas") public Map<String,Integer> vencidas(){return Map.of("reservasVencidas",service.procesarVencidas());}
}
