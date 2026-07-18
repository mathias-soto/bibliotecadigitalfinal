package com.biblioteca.libro_service.service;
import com.biblioteca.libro_service.dto.*; import com.biblioteca.libro_service.exception.*; import com.biblioteca.libro_service.model.*; import com.biblioteca.libro_service.repository.*; import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import java.util.*;
@Service @RequiredArgsConstructor
public class LibroServiceImpl implements LibroService {
  private final LibroRepository repository;
  public List<LibroResponse> listar(){return repository.findAll().stream().map(this::map).toList();}
  public LibroResponse buscar(Long id){return map(entidad(id));}
  public LibroResponse crear(LibroRequest r){Libro l=Libro.builder().titulo(r.titulo()).categoria(r.categoria()).autor(r.autor()).estado(r.estado()==null||r.estado().isBlank()?EstadoLibro.DISPONIBLE:estado(r.estado())).build();return map(repository.save(l));}
  public LibroResponse actualizar(Long id,LibroRequest r){Libro l=entidad(id);l.setTitulo(r.titulo());l.setCategoria(r.categoria());l.setAutor(r.autor());if(r.estado()!=null&&!r.estado().isBlank())l.setEstado(estado(r.estado()));return map(repository.save(l));}
  public LibroResponse cambiarEstado(Long id,String e){Libro l=entidad(id);l.setEstado(estado(e));return map(repository.save(l));}
  public void eliminar(Long id){repository.delete(entidad(id));}
  public List<LibroResponse> buscarTexto(String t){return repository.findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCase(t,t).stream().map(this::map).toList();}
  public List<LibroResponse> porCategoria(String c){return repository.findByCategoriaIgnoreCase(c).stream().map(this::map).toList();}
  public List<LibroResponse> porAutor(String a){return repository.findByAutorContainingIgnoreCase(a).stream().map(this::map).toList();}
  public List<LibroResponse> porEstado(String e){return repository.findByEstado(estado(e)).stream().map(this::map).toList();}
  private Libro entidad(Long id){return repository.findById(id).orElseThrow(()->new RecursoNoEncontradoException("Libro no encontrado con id "+id));}
  private EstadoLibro estado(String e){try{return EstadoLibro.valueOf(e.toUpperCase());}catch(Exception x){throw new IllegalArgumentException("Estado inválido. Use DISPONIBLE, RESERVADO o PRESTADO");}}
  private LibroResponse map(Libro l){return new LibroResponse(l.getId(),l.getTitulo(),l.getCategoria(),l.getAutor(),l.getEstado().name());}
}
