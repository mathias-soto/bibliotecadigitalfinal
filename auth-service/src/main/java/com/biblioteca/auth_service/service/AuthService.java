package com.biblioteca.auth_service.service;
import com.biblioteca.auth_service.dto.*;
public interface AuthService { AuthResponse registrar(RegistroRequest request); AuthResponse login(LoginRequest request); }
