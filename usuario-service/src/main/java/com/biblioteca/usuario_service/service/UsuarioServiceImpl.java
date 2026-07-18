package com.biblioteca.usuario_service.service;
import com.biblioteca.usuario_service.dto.*; import com.biblioteca.usuario_service.exception.*; import com.biblioteca.usuario_service.model.*; import com.biblioteca.usuario_service.repository.*;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import java.util.*;
@Service @RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {
  private final UsuarioRepository repository;
  public List<UsuarioResponse> listar() { return repository.findAll().stream().map(this::map).toList(); }
  public UsuarioResponse buscar(Long id) { return map(entidad(id)); }
  public UsuarioResponse buscarPorEmail(String email) { return map(repository.findByEmail(email.toLowerCase()).orElseThrow(()->new RecursoNoEncontradoException("Usuario no encontrado"))); }
  public UsuarioResponse crear(UsuarioRequest r) {
    if(repository.existsByEmail(r.email().toLowerCase())) throw new ReglaNegocioException("El correo ya existe");
    Usuario u=Usuario.builder().nombre(r.nombre()).email(r.email().toLowerCase()).telefono(r.telefono()).direccion(r.direccion()).rol(rol(r.rol())).activo(r.activo()==null||r.activo()).build();
    return map(repository.save(u));
  }
  public UsuarioResponse actualizar(Long id,UsuarioRequest r) {
    Usuario u=entidad(id); if(!u.getEmail().equalsIgnoreCase(r.email()) && repository.existsByEmail(r.email().toLowerCase())) throw new ReglaNegocioException("El correo ya existe");
    u.setNombre(r.nombre()); u.setEmail(r.email().toLowerCase()); u.setTelefono(r.telefono()); u.setDireccion(r.direccion()); u.setRol(rol(r.rol())); if(r.activo()!=null)u.setActivo(r.activo()); return map(repository.save(u));
  }
  public void eliminar(Long id) { repository.delete(entidad(id)); }
  public List<UsuarioResponse> porRol(String r) { return repository.findByRol(rol(r)).stream().map(this::map).toList(); }
  private Usuario entidad(Long id) { return repository.findById(id).orElseThrow(()->new RecursoNoEncontradoException("Usuario no encontrado con id "+id)); }
  private Rol rol(String r) { try { return r==null||r.isBlank()?Rol.USUARIO:Rol.valueOf(r.toUpperCase()); } catch(Exception e){throw new IllegalArgumentException("Rol inválido");} }
  private UsuarioResponse map(Usuario u) { return new UsuarioResponse(u.getId(),u.getNombre(),u.getEmail(),u.getTelefono(),u.getDireccion(),u.getRol().name(),u.isActivo()); }
}
