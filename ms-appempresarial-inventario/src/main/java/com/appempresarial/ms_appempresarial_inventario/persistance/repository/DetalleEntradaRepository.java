package com.appempresarial.ms_appempresarial_inventario.persistance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleEntrada;

@Repository
public interface DetalleEntradaRepository extends JpaRepository<DetalleEntrada, Integer>{

    public List<DetalleEntrada> findByEntradaId(int id);
}
