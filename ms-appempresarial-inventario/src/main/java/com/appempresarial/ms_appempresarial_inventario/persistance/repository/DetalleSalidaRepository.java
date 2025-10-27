package com.appempresarial.ms_appempresarial_inventario.persistance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleSalida;

@Repository
public interface  DetalleSalidaRepository extends  JpaRepository<DetalleSalida, Integer>{
    public List<DetalleSalida> findBySalidaId(int id);

}
