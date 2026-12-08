package com.sistemaGestion.api.service;

import com.sistemaGestion.api.dto.ProductoCatalogoDTO;
import com.sistemaGestion.api.dto.ProductoDTO;
import com.sistemaGestion.api.dto.ProductoRequest;
import com.sistemaGestion.api.exception.ConflictoException;
import com.sistemaGestion.api.exception.RecursoNoEncontradoException;
import com.sistemaGestion.api.model.Producto;
import com.sistemaGestion.api.repository.ImportadoraRepository;
import com.sistemaGestion.api.repository.ProductoRepository;
import com.sistemaGestion.api.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static com.sistemaGestion.api.service.Textos.limpiar;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    private static final int STOCK_MINIMO_POR_DEFECTO = 3;

    private final ProductoRepository productoRepository;
    private final ImportadoraRepository importadoraRepository;
    private final ProveedorRepository proveedorRepository;

    public Page<ProductoDTO> listar(Pageable pageable) {
        return productoRepository.findAll(pageable).map(ProductoDTO::from);
    }

    /** Catálogo para vendedores: misma paginación, sin precio de compra. */
    public Page<ProductoCatalogoDTO> listarCatalogo(Pageable pageable) {
        return productoRepository.findAll(pageable).map(ProductoCatalogoDTO::from);
    }

    public ProductoDTO obtener(Long id) {
        return ProductoDTO.from(buscar(id));
    }

    public List<ProductoDTO> listarStockBajo() {
        return productoRepository.findConStockBajo().stream().map(ProductoDTO::from).toList();
    }

    @Transactional
    public ProductoDTO crear(ProductoRequest request) {
        String sku = normalizarSku(request.codigoSku());
        if (productoRepository.existsByCodigoSku(sku)) {
            throw new ConflictoException("El código SKU '" + sku + "' ya existe");
        }
        Producto producto = new Producto();
        aplicar(producto, request, sku);
        // Alta: si no se indica importadora/proveedor quedan sin asignar
        return ProductoDTO.from(productoRepository.save(producto));
    }

    @Transactional
    public ProductoDTO actualizar(Long id, ProductoRequest request) {
        Producto producto = buscar(id);
        String sku = normalizarSku(request.codigoSku());
        if (productoRepository.existsByCodigoSkuAndIdNot(sku, id)) {
            throw new ConflictoException("El código SKU '" + sku + "' ya existe");
        }
        // Edición: importadora/proveedor solo cambian si vienen en la petición (comportamiento previo)
        aplicar(producto, request, sku);
        return ProductoDTO.from(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        productoRepository.delete(buscar(id));
        productoRepository.flush();
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con ID: " + id));
    }

    private void aplicar(Producto producto, ProductoRequest request, String sku) {
        producto.setCodigoSku(sku);
        producto.setNombre(request.nombre().trim());
        producto.setImagenUrl(limpiar(request.imagenUrl()));
        producto.setDescripcion(request.descripcion());
        producto.setPrecioCompra(valorOCero(request.precioCompra()));
        producto.setPrecioVenta(valorOCero(request.precioVenta()));
        producto.setPrecioMenor(valorOCero(request.precioMenor()));
        producto.setPrecioMayor(valorOCero(request.precioMayor()));
        producto.setStock(request.stock());
        producto.setStockMinimo(request.stockMinimo() != null ? request.stockMinimo() : STOCK_MINIMO_POR_DEFECTO);
        String unidad = limpiar(request.unidadMedida());
        producto.setUnidadMedida(unidad != null ? unidad : "unidad");

        if (request.importadoraId() != null) {
            producto.setImportadora(importadoraRepository.findById(request.importadoraId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Importadora no encontrada con ID: " + request.importadoraId())));
        }
        if (request.proveedorId() != null) {
            producto.setProveedor(proveedorRepository.findById(request.proveedorId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Proveedor no encontrado con ID: " + request.proveedorId())));
        }
    }

    private static String normalizarSku(String sku) {
        return sku.trim().toUpperCase();
    }

    private static BigDecimal valorOCero(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}
