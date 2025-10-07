package com.alocode.orden_service.client;

import com.alocode.orden_service.client.dto.ProductoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "producto-service")
public interface ProductoClient {

    @GetMapping("/api/productos/{id}")
    ResponseEntity<ProductoResponse> getProductoById(@PathVariable Long id);
}