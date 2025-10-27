package com.appempresarial.ms_appempresarial_inventario.persistance.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Usuario;


@Repository
public interface UsuarioRepository  extends JpaRepository<Usuario, Integer>{

    Page<Usuario> findByNombresContainingIgnoreCase (String nombre, Pageable pageable);
    Optional<Usuario> findByUsername(String username);
    boolean existsByUsername(String username);
}
