package com.biblioteca.reserva_service.client; import com.biblioteca.reserva_service.client.dto.UsuarioDTO; import org.springframework.cloud.openfeign.FeignClient; import org.springframework.web.bind.annotation.*;
@FeignClient(name="usuario-service") public interface UsuarioClient { @GetMapping("/api/usuarios/{id}") UsuarioDTO buscar(@PathVariable Long id); }
