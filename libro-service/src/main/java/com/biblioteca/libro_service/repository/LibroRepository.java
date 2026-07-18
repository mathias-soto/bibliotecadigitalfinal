package com.biblioteca.libro_service.repository; import com.biblioteca.libro_service.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface LibroRepository extends JpaRepository<Libro,Long> {
  List<Libro> findByTituloContainingIgnoreCaseOrAutorContainingIgnoreCase(String titulo,String autor);
  List<Libro> findByCategoriaIgnoreCase(String categoria); List<Libro> findByAutorContainingIgnoreCase(String autor); List<Libro> findByEstado(EstadoLibro estado);
}
