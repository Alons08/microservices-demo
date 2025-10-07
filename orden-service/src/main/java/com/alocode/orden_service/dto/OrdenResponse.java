package com.alocode.orden_service.dto;

import com.alocode.orden_service.model.OrdenEstado;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdenResponse {
    private Long id;
    private Long usuarioId;
    private String usuarioNombre;
    private LocalDateTime fechaCreacion;
    private BigDecimal total;
    private OrdenEstado estado;
    private List<OrdenItemResponse> items;
}