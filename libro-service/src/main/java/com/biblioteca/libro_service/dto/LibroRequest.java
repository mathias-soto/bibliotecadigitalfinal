package com.biblioteca.libro_service.dto; import jakarta.validation.constraints.*;
public record LibroRequest(@NotBlank String titulo,@NotBlank String categoria,@NotBlank String autor,String estado) {}
