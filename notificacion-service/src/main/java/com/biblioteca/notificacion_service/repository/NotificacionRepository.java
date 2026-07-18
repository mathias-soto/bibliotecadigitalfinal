package com.biblioteca.notificacion_service.repository; import com.biblioteca.notificacion_service.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface NotificacionRepository extends JpaRepository<Notificacion,Long> { List<Notificacion> findByIdUsuarioOrderByFechaDesc(Long idUsuario); List<Notificacion> findByTipo(TipoNotificacion tipo); }
