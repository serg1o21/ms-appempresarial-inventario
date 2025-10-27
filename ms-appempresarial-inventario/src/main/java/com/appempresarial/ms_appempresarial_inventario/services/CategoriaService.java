package com.appempresarial.ms_appempresarial_inventario.services;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Categoria;

public interface CategoriaService {

    Categoria crearCategoria(Categoria categoria);

    Page<Categoria> listarCategorias(Pageable pageable, String nombre);

    Categoria buscarCategoriaPorId(int id);

    Categoria actualizarCategoria(int id, Categoria categoria);

    void eliminarCategoria(int id);
}
