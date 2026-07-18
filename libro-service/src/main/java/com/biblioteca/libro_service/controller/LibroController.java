package com.biblioteca.libro_service.controller;
import com.biblioteca.libro_service.dto.*; import com.biblioteca.libro_service.service.*; import io.swagger.v3.oas.annotations.tags.Tag; import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/libros") @RequiredArgsConstructor @Tag(name="Libros")
public class LibroController {
  private final LibroService service;
  @GetMapping public List<LibroResponse> listar(){return service.listar();}
  @GetMapping("/{id}") public LibroResponse buscar(@PathVariable Long id){return service.buscar(id);}
  @GetMapping("/buscar") public List<LibroResponse> buscarTexto(@RequestParam String texto){return service.buscarTexto(texto);}
  @GetMapping("/categoria/{categoria}") public List<LibroResponse> categoria(@PathVariable String categoria){return service.porCategoria(categoria);}
  @GetMapping("/autor/{autor}") public List<LibroResponse> autor(@PathVariable String autor){return service.porAutor(autor);}
  @GetMapping("/estado/{estado}") public List<LibroResponse> estado(@PathVariable String estado){return service.porEstado(estado);}
  @PostMapping public ResponseEntity<LibroResponse> crear(@Valid @RequestBody LibroRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(r));}
  @PutMapping("/{id}") public LibroResponse actualizar(@PathVariable Long id,@Valid @RequestBody LibroRequest r){return service.actualizar(id,r);}
  @PutMapping("/{id}/estado/{estado}") public LibroResponse cambiarEstado(@PathVariable Long id,@PathVariable String estado){return service.cambiarEstado(id,estado);}
  @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id){service.eliminar(id);}
}
