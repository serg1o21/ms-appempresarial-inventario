package com.appempresarial.ms_appempresarial_inventario.persistance.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.appempresarial.ms_appempresarial_inventario.dto.CategoriaMovimientoDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.ProductoMovimientoDTO;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    Page<Producto> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

    Page<Producto> findByCategoriaId(Integer categoriaId, Pageable pageable);

    Page<Producto> findByNombreContainingIgnoreCaseAndCategoriaId(String nombre, Integer categoriaId, Pageable pageable);

    @Query("SELECT new com.appempresarial.ms_appempresarial_inventario.dto.CategoriaMovimientoDTO(p.categoria.nombre, COUNT(p)) "
            + "FROM Producto p GROUP BY p.categoria.nombre ORDER BY p.categoria.nombre")
    List<CategoriaMovimientoDTO> getProductosPorCategoria();

    @Query("SELECT new com.appempresarial.ms_appempresarial_inventario.dto.ProductoMovimientoDTO(p.nombre, p.stock) "
            + "FROM Producto p")
    List<ProductoMovimientoDTO> getProductosAndStock();

    long countByStockEquals(int stock);
}
