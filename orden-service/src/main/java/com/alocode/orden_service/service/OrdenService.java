package com.alocode.orden_service.service;

import com.alocode.orden_service.client.ProductoClient;
import com.alocode.orden_service.client.UsuarioClient;
import com.alocode.orden_service.client.dto.ProductoResponse;
import com.alocode.orden_service.client.dto.UsuarioResponse;
import com.alocode.orden_service.dto.OrdenItemRequest;
import com.alocode.orden_service.dto.OrdenItemResponse;
import com.alocode.orden_service.dto.OrdenRequest;
import com.alocode.orden_service.dto.OrdenResponse;
import com.alocode.orden_service.model.Orden;
import com.alocode.orden_service.model.OrdenEstado;
import com.alocode.orden_service.model.OrdenItem;
import com.alocode.orden_service.repository.OrdenItemRepository;
import com.alocode.orden_service.repository.OrdenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrdenService {

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private OrdenItemRepository ordenItemRepository;

    @Autowired
    private UsuarioClient usuarioClient;

    @Autowired
    private ProductoClient productoClient;

    public OrdenResponse createOrden(OrdenRequest ordenRequest) {
        // Validar usuario
        ResponseEntity<UsuarioResponse> usuarioResponse = usuarioClient
                .getUsuarioById(ordenRequest.getUsuarioId());

        if (usuarioResponse.getStatusCode() != HttpStatus.OK || usuarioResponse.getBody() == null) {
            throw new RuntimeException("Usuario no encontrado con ID: " + ordenRequest.getUsuarioId());
        }

        UsuarioResponse usuario = usuarioResponse.getBody();

        // Crear orden
        Orden orden = new Orden();
        orden.setUsuarioId(ordenRequest.getUsuarioId());
        orden.setFechaCreacion(LocalDateTime.now());
        orden.setEstado(OrdenEstado.PENDIENTE);
        orden.setItems(new ArrayList<>());

        BigDecimal total = BigDecimal.ZERO;

        // Procesar items
        for (OrdenItemRequest itemRequest : ordenRequest.getItems()) {
            // Validar producto
            ResponseEntity<ProductoResponse> productoResponse = productoClient
                    .getProductoById(itemRequest.getProductoId());

            if (productoResponse.getStatusCode() != HttpStatus.OK || productoResponse.getBody() == null) {
                throw new RuntimeException("Producto no encontrado: " + itemRequest.getProductoId());
            }

            ProductoResponse producto = productoResponse.getBody();

            // Validar stock
            if (producto.getStock() < itemRequest.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para el producto: " + producto.getNombre());
            }

            OrdenItem item = new OrdenItem();
            item.setOrden(orden);
            item.setProductoId(itemRequest.getProductoId());
            item.setCantidad(itemRequest.getCantidad());
            item.setPrecio(producto.getPrecio());

            BigDecimal subtotal = producto.getPrecio()
                    .multiply(BigDecimal.valueOf(itemRequest.getCantidad()));
            total = total.add(subtotal);

            orden.getItems().add(item);
        }

        orden.setTotal(total);
        Orden savedOrden = ordenRepository.save(orden);

        return convertToResponse(savedOrden);
    }

    private OrdenResponse convertToResponse(Orden orden) {
        // Obtener datos del usuario
        ResponseEntity<UsuarioResponse> usuarioResponse = usuarioClient
                .getUsuarioById(orden.getUsuarioId());

        String usuarioNombre = "Desconocido";
        if (usuarioResponse.getStatusCode() == HttpStatus.OK && usuarioResponse.getBody() != null) {
            usuarioNombre = usuarioResponse.getBody().getNombre();
        }

        List<OrdenItemResponse> itemResponses = new ArrayList<>();

        for (OrdenItem item : orden.getItems()) {
            // Obtener datos del producto
            ResponseEntity<ProductoResponse> productoResponse = productoClient
                    .getProductoById(item.getProductoId());

            String productoNombre = "Desconocido";
            if (productoResponse.getStatusCode() == HttpStatus.OK && productoResponse.getBody() != null) {
                productoNombre = productoResponse.getBody().getNombre();
            }

            BigDecimal subtotal = item.getPrecio()
                    .multiply(BigDecimal.valueOf(item.getCantidad()));

            itemResponses.add(new OrdenItemResponse(
                    item.getProductoId(),
                    productoNombre,
                    item.getCantidad(),
                    item.getPrecio(),
                    subtotal
            ));
        }

        return new OrdenResponse(
                orden.getId(),
                orden.getUsuarioId(),
                usuarioNombre,
                orden.getFechaCreacion(),
                orden.getTotal(),
                orden.getEstado(),
                itemResponses
        );
    }

    public List<OrdenResponse> findAll() {
        return ordenRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public Optional<OrdenResponse> findById(Long id) {
        return ordenRepository.findById(id)
                .map(this::convertToResponse);
    }

    public OrdenResponse updateEstado(Long id, OrdenEstado nuevoEstado) {
        Optional<Orden> ordenOpt = ordenRepository.findById(id);
        if (ordenOpt.isPresent()) {
            Orden orden = ordenOpt.get();
            orden.setEstado(nuevoEstado);
            Orden ordenActualizada = ordenRepository.save(orden);
            return convertToResponse(ordenActualizada);
        }
        throw new RuntimeException("Orden no encontrada con ID: " + id);
    }

    public void deleteOrden(Long id) {
        if (ordenRepository.existsById(id)) {
            ordenRepository.deleteById(id);
        } else {
            throw new RuntimeException("Orden no encontrada con ID: " + id);
        }
    }
}