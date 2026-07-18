package com.biblioteca.usuario_service.dto;
import jakarta.validation.constraints.*;
public record UsuarioRequest(@NotBlank String nombre,@NotBlank @Email String email,String telefono,String direccion,String rol,Boolean activo) {}
