package com.alocode.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fallback")
public class ApiGatewayFallbackController {

    @GetMapping("/usuario-service")
    public ResponseEntity<String> usuarioServiceFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Servicio de usuarios no disponible en este momento");
    }

    @GetMapping("/producto-service")
    public ResponseEntity<String> productoServiceFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Servicio de productos no disponible en este momento");
    }

    @GetMapping("/orden-service")
    public ResponseEntity<String> ordenServiceFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Servicio de órdenes no disponible en este momento");
    }
}