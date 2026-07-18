package com.biblioteca.notificacion_service.service;
import com.biblioteca.notificacion_service.dto.*; import com.biblioteca.notificacion_service.exception.*; import com.biblioteca.notificacion_service.model.*; import com.biblioteca.notificacion_service.repository.*; import lombok.RequiredArgsConstructor; import lombok.extern.slf4j.Slf4j; import org.springframework.beans.factory.annotation.Value; import org.springframework.mail.SimpleMailMessage; import org.springframework.mail.javamail.JavaMailSender; import org.springframework.stereotype.Service; import java.time.*; import java.util.*;
@Service @RequiredArgsConstructor @Slf4j
public class NotificacionServiceImpl implements NotificacionService {
  private final NotificacionRepository repository; private final JavaMailSender mailSender;
  @Value("${biblioteca.mail.habilitado:false}") private boolean mailHabilitado;
  public NotificacionResponse enviar(NotificacionRequest r){
    Notificacion n=Notificacion.builder().idUsuario(r.idUsuario()).email(r.email()).tipo(tipo(r.tipo())).asunto(r.asunto()).mensaje(r.mensaje()).fecha(LocalDateTime.now()).estado(EstadoNotificacion.PENDIENTE).build();
    try{ enviarCorreo(n); n.setEstado(EstadoNotificacion.ENVIADA); }catch(Exception e){n.setEstado(EstadoNotificacion.ERROR);log.error("No se pudo enviar la notificación",e);}
    return map(repository.save(n));
  }
  private void enviarCorreo(Notificacion n){
    if(!mailHabilitado){log.info("EMAIL SIMULADO -> {} | {} | {}",n.getEmail(),n.getAsunto(),n.getMensaje());return;}
    SimpleMailMessage m=new SimpleMailMessage();m.setTo(n.getEmail());m.setSubject(n.getAsunto());m.setText(n.getMensaje());mailSender.send(m);
  }
  public List<NotificacionResponse> listar(){return repository.findAll().stream().map(this::map).toList();}
  public NotificacionResponse buscar(Long id){return map(entidad(id));}
  public List<NotificacionResponse> porUsuario(Long id){return repository.findByIdUsuarioOrderByFechaDesc(id).stream().map(this::map).toList();}
  public List<NotificacionResponse> porTipo(String t){return repository.findByTipo(tipo(t)).stream().map(this::map).toList();}
  public NotificacionResponse reenviar(Long id){Notificacion n=entidad(id);try{enviarCorreo(n);n.setEstado(EstadoNotificacion.ENVIADA);n.setFecha(LocalDateTime.now());}catch(Exception e){n.setEstado(EstadoNotificacion.ERROR);}return map(repository.save(n));}
  private Notificacion entidad(Long id){return repository.findById(id).orElseThrow(()->new RecursoNoEncontradoException("Notificación no encontrada"));}
  private TipoNotificacion tipo(String t){try{return TipoNotificacion.valueOf(t.toUpperCase());}catch(Exception e){throw new IllegalArgumentException("Tipo inválido: AVISO, ALERTA, RECORDATORIO o MULTA");}}
  private NotificacionResponse map(Notificacion n){return new NotificacionResponse(n.getId(),n.getIdUsuario(),n.getEmail(),n.getTipo().name(),n.getAsunto(),n.getMensaje(),n.getFecha(),n.getEstado().name());}
}
