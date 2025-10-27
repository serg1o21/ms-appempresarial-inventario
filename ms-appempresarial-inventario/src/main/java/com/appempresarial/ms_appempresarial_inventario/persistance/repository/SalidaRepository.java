package com.appempresarial.ms_appempresarial_inventario.persistance.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Salida;

@Repository
public interface SalidaRepository extends JpaRepository<Salida, Integer> {

    Page<Salida> findByFechaSalidaBetween(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    Page<Salida> findByFechaSalidaBetweenAndUsuarioId(LocalDateTime inicio, LocalDateTime fin, int usuarioId, Pageable pageable);

    Page<Salida> findByUsuarioId(int usuarioId, Pageable pageable);

    @Query("SELECT COUNT(s) FROM Salida s WHERE s.fechaSalida >= CURRENT_DATE")
    int countByFechaHoy();

    @Query("SELECT COUNT(s) FROM Salida s WHERE FUNCTION('MONTHNAME', s.fechaSalida) = :mes")
    int getSalidasPorMes(String mes);

    long countByFechaSalidaBetweenAndUsuarioId(LocalDateTime inicio, LocalDateTime fin, int id);

}
