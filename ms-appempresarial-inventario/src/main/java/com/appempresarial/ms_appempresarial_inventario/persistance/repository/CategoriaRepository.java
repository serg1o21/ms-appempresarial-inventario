package com.appempresarial.ms_appempresarial_inventario.persistance.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Categoria;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    Page<Categoria> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

}
