package com.biblioteca.reserva_service.service;
import com.biblioteca.reserva_service.client.*; import com.biblioteca.reserva_service.client.dto.*; import com.biblioteca.reserva_service.dto.*; import com.biblioteca.reserva_service.exception.*; import com.biblioteca.reserva_service.model.*; import com.biblioteca.reserva_service.repository.*; import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import java.time.*; import java.util.*;
@Service @RequiredArgsConstructor
public class ReservaServiceImpl implements ReservaService {
  private final ReservaRepository repository; private final LibroClient libroClient; private final UsuarioClient usuarioClient;
  public ReservaResponse crear(ReservaRequest r){
    UsuarioDTO u=usuario(r.idUsuario()); if(!u.activo())throw new ReglaNegocioException("El usuario está inactivo");
    LibroDTO l=libro(r.idLibro()); if(!"DISPONIBLE".equalsIgnoreCase(l.estado()))throw new ReglaNegocioException("El libro no está disponible. Estado actual: "+l.estado());
    if(repository.existsByIdLibroAndEstado(r.idLibro(),EstadoReserva.ACTIVA))throw new ReglaNegocioException("El libro ya tiene una reserva activa");
    LocalDate exp=r.fechaExpiracion()==null?LocalDate.now().plusDays(3):r.fechaExpiracion(); if(exp.isBefore(LocalDate.now()))throw new IllegalArgumentException("La fecha de expiración no puede ser anterior a hoy");
    Reserva reserva=repository.save(Reserva.builder().idUsuario(r.idUsuario()).idLibro(r.idLibro()).fechaReserva(LocalDate.now()).fechaExpiracion(exp).estado(EstadoReserva.ACTIVA).build());
    libroClient.cambiarEstado(r.idLibro(),"RESERVADO"); return map(reserva,u,l);
  }
  public List<ReservaResponse> listar(){return repository.findAll().stream().map(this::map).toList();}
  public ReservaResponse buscar(Long id){return map(entidad(id));}
  public List<ReservaResponse> porUsuario(Long id){return repository.findByIdUsuarioOrderByFechaReservaDesc(id).stream().map(this::map).toList();}
  public List<ReservaResponse> activas(){return repository.findByEstado(EstadoReserva.ACTIVA).stream().map(this::map).toList();}
  public ReservaResponse cancelar(Long id){Reserva r=entidad(id);if(r.getEstado()!=EstadoReserva.ACTIVA)throw new ReglaNegocioException("Solo se puede cancelar una reserva activa");r.setEstado(EstadoReserva.CANCELADA);libroClient.cambiarEstado(r.getIdLibro(),"DISPONIBLE");return map(repository.save(r));}
  public ReservaResponse completar(Long id){Reserva r=entidad(id);if(r.getEstado()!=EstadoReserva.ACTIVA)throw new ReglaNegocioException("Solo se puede completar una reserva activa");r.setEstado(EstadoReserva.COMPLETADA);return map(repository.save(r));}
  public int procesarVencidas(){int total=0;for(Reserva r:repository.findByEstado(EstadoReserva.ACTIVA)){if(r.getFechaExpiracion().isBefore(LocalDate.now())){r.setEstado(EstadoReserva.VENCIDA);repository.save(r);libroClient.cambiarEstado(r.getIdLibro(),"DISPONIBLE");total++;}}return total;}
  public LibroDTO disponibilidad(Long id){return libro(id);}
  private Reserva entidad(Long id){return repository.findById(id).orElseThrow(()->new RecursoNoEncontradoException("Reserva no encontrada"));}
  private UsuarioDTO usuario(Long id){try{return usuarioClient.buscar(id);}catch(Exception e){throw new RecursoNoEncontradoException("Usuario no encontrado en usuario-service");}}
  private LibroDTO libro(Long id){try{return libroClient.buscar(id);}catch(Exception e){throw new RecursoNoEncontradoException("Libro no encontrado en libro-service");}}
  private ReservaResponse map(Reserva r){return map(r,usuario(r.getIdUsuario()),libro(r.getIdLibro()));}
  private ReservaResponse map(Reserva r,UsuarioDTO u,LibroDTO l){return new ReservaResponse(r.getId(),r.getIdUsuario(),u.nombre(),r.getIdLibro(),l.titulo(),r.getFechaReserva(),r.getFechaExpiracion(),r.getEstado().name());}
}
