package com.appempresarial.ms_appempresarial_inventario.services.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.appempresarial.ms_appempresarial_inventario.exceptions.ResourceNotFoundException;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Categoria;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.CategoriaRepository;
import com.appempresarial.ms_appempresarial_inventario.services.CategoriaService;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaServiceImpl(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public Categoria crearCategoria(Categoria categoria) {
        categoria.setEstado(true);
        return this.categoriaRepository.save(categoria);
    }

    @Override
    public Page<Categoria> listarCategorias(Pageable pageable, String nombre) {
        if (nombre != null) {
            return categoriaRepository.findByNombreContainingIgnoreCase(nombre, pageable);
        } else {
            return categoriaRepository.findAll(pageable);
        }
    }

    @Override
    public Categoria buscarCategoriaPorId(int id) {
        return this.categoriaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));
    }

    @Override
    public Categoria actualizarCategoria(int id, Categoria categoria) {
        Categoria categoriaEncontrada = this.buscarCategoriaPorId(id);
        categoriaEncontrada.setDescripcion(categoria.getDescripcion());
        categoriaEncontrada.setEstado(categoria.getEstado());
        categoriaEncontrada.setNombre(categoria.getNombre());
        return this.categoriaRepository.save(categoriaEncontrada);

    }

    @Override
    public void eliminarCategoria(int id) {
        Categoria categoriaEliminada = this.categoriaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));
        this.categoriaRepository.delete(categoriaEliminada);
    }

}
