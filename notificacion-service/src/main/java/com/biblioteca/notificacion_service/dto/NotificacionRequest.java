package com.biblioteca.notificacion_service.dto; import jakarta.validation.constraints.*;
public record NotificacionRequest(Long idUsuario,@NotBlank @Email String email,@NotBlank String tipo,@NotBlank String asunto,@NotBlank String mensaje) {}
