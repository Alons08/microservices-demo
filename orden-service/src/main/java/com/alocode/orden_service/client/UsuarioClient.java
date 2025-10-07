package com.alocode.orden_service.client;

import com.alocode.orden_service.client.dto.UsuarioResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "usuario-service")
public interface UsuarioClient {

    @GetMapping("/api/usuarios/{id}")
    ResponseEntity<UsuarioResponse> getUsuarioById(@PathVariable Long id);
}