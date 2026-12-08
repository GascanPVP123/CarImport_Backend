package com.sistemaGestion.api.controller;

import com.sistemaGestion.api.dto.ProductoCatalogoDTO;
import com.sistemaGestion.api.dto.ProductoDTO;
import com.sistemaGestion.api.dto.ProductoRequest;
import com.sistemaGestion.api.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    /** GET /api/productos?page=0&size=20&sort=nombre,asc — vista completa (incluye precioCompra). */
    @GetMapping
    public Page<ProductoDTO> listar(@PageableDefault(size = 20, sort = "nombre") Pageable pageable) {
        return productoService.listar(pageable);
    }

    /** GET /api/productos/catalogo — vista para vendedores, sin precioCompra. */
    @GetMapping("/catalogo")
    public Page<ProductoCatalogoDTO> catalogo(@PageableDefault(size = 20, sort = "nombre") Pageable pageable) {
        return productoService.listarCatalogo(pageable);
    }

    /** Productos con stock &lt;= su propio stockMinimo. */
    @GetMapping("/stock-bajo")
    public List<ProductoDTO> stockBajo() {
        return productoService.listarStockBajo();
    }

    @GetMapping("/{id}")
    public ProductoDTO obtener(@PathVariable Long id) {
        return productoService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<ProductoDTO> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @PutMapping("/{id}")
    public ProductoDTO actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return productoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return Map.of("mensaje", "Producto eliminado correctamente");
    }
}
