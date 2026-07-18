package com.biblioteca.usuario_service.repository; import com.biblioteca.usuario_service.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface UsuarioRepository extends JpaRepository<Usuario,Long> { Optional<Usuario> findByEmail(String email); List<Usuario> findByRol(Rol rol); boolean existsByEmail(String email); }
