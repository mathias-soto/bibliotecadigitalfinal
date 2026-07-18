package com.biblioteca.auth_service.dto;
public record AuthResponse(String token, String tipo, String mensaje, Long usuarioId, String nombre, String email, String rol) {}
