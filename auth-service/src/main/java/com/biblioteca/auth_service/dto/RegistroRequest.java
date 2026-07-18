package com.biblioteca.auth_service.dto;
import jakarta.validation.constraints.*;
public record RegistroRequest(@NotBlank String nombre, @NotBlank @Email String email, @NotBlank @Size(min=6) String password, String rol) {}
