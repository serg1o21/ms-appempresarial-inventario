package com.appempresarial.ms_appempresarial_inventario.services.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.appempresarial.ms_appempresarial_inventario.dto.ProductoDTO;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Categoria;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Producto;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.ProductoRepository;
import com.appempresarial.ms_appempresarial_inventario.services.CategoriaService;
import com.appempresarial.ms_appempresarial_inventario.services.ProductoService;

@Service
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    public ProductoServiceImpl(ProductoRepository productoRepository, CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
    }

    @Override
    public Producto crearProducto(ProductoDTO productoDTO) {
        //buscamos la categoria
        Categoria categoriaEncontrada = this.categoriaService.buscarCategoriaPorId(productoDTO.getCategoriaId());
        //creamos al producto
        Producto producto = new Producto();
        producto.setNombre(productoDTO.getNombre());
        producto.setDescripcion(productoDTO.getDescripcion());
        producto.setStock(productoDTO.getStock());
        producto.setPrecio(productoDTO.getPrecio());
        producto.setEstado(true);
        producto.setCategoria(categoriaEncontrada);
        return this.productoRepository.save(producto);
    }

    @Override
    public Page<Producto> listarProductos(Pageable pageable, String nombre, Integer categoriaId) {
        if (nombre != null && categoriaId != null) {
            return productoRepository.findByNombreContainingIgnoreCaseAndCategoriaId(nombre, categoriaId, pageable);
        } else if (nombre != null) {
            return productoRepository.findByNombreContainingIgnoreCase(nombre, pageable);
        } else if (categoriaId != null) {
            return productoRepository.findByCategoriaId(categoriaId, pageable);
        } else {
            return productoRepository.findAll(pageable);
        }
    }

    @Override
    public Producto buscarProductoPorId(int id) {

        return this.productoRepository.findById(id).orElse(null);
    }

    @Override
    public Producto actualizarProducto(int id, ProductoDTO productoDTO) {
        //buscamos al producto
        Producto productoEncontrado = this.buscarProductoPorId(id);
        productoEncontrado.setDescripcion(productoDTO.getDescripcion());
        productoEncontrado.setNombre(productoDTO.getNombre());
        productoEncontrado.setPrecio(productoDTO.getPrecio());
        productoEncontrado.setStock(productoDTO.getStock());
        productoEncontrado.setEstado(productoDTO.getEstado());
        //podemos actualizar la categoria
        Categoria categoriaEncontrada = this.categoriaService.buscarCategoriaPorId(productoDTO.getCategoriaId());
        productoEncontrado.setCategoria(categoriaEncontrada);
        return this.productoRepository.save(productoEncontrado);
    }

    @Override
    public void actualizarStock(int nuevoStock, Producto producto) {
        producto.setStock(nuevoStock);
        this.productoRepository.save(producto);
    }

}
