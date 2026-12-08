package com.sistemaGestion.api.repository;

import com.sistemaGestion.api.model.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /** Listado paginado cargando la importadora en la misma consulta (evita N+1 al mapear a DTO). */
    @Override
    @EntityGraph(attributePaths = "importadora")
    Page<Producto> findAll(Pageable pageable);

    /**
     * Productos cuyo stock alcanzó su propio umbral. Si stock_minimo es NULL en filas antiguas
     * se usa 3, el mismo valor por defecto que asigna la entidad.
     */
    @EntityGraph(attributePaths = "importadora")
    @Query("SELECT p FROM Producto p WHERE p.stock <= COALESCE(p.stockMinimo, 3) ORDER BY p.stock ASC, p.nombre ASC")
    List<Producto> findConStockBajo();

    List<Producto> findByImportadoraId(Long importadoraId);
    List<Producto> findByProveedorId(Long proveedorId);

    boolean existsByCodigoSku(String codigoSku);
    boolean existsByCodigoSkuAndIdNot(String codigoSku, Long id);
}
