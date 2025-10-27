package com.appempresarial.ms_appempresarial_inventario.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.appempresarial.ms_appempresarial_inventario.dto.ProductoDTO;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Producto;

public interface ProductoService {

    Producto crearProducto(ProductoDTO productoDTO);

    Page<Producto> listarProductos(Pageable pageable, String nombre, Integer categoriaId);

    Producto buscarProductoPorId(int id);

    Producto actualizarProducto(int id, ProductoDTO productoDTO);

    void actualizarStock(int nuevoStock, Producto producto);

}
