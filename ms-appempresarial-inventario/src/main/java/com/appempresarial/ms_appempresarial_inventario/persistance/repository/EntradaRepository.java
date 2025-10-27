package com.appempresarial.ms_appempresarial_inventario.persistance.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.appempresarial.ms_appempresarial_inventario.dto.MovimientoMensualDTO;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Entrada;

@Repository
public interface EntradaRepository extends JpaRepository<Entrada, Integer> {

    Page<Entrada> findByFechaEntradaBetween(LocalDateTime inicio, LocalDateTime fin, Pageable pageable);

    Page<Entrada> findByFechaEntradaBetweenAndUsuarioId(LocalDateTime inicio, LocalDateTime fin, int usuarioId, Pageable pageable);

    Page<Entrada> findByUsuarioId(int usuarioId, Pageable pageable);

    @Query("SELECT COUNT(e) FROM Entrada e WHERE e.fechaEntrada >= CURRENT_DATE")
    long countByFechaHoy();

    @Query("""
    SELECT new com.appempresarial.ms_appempresarial_inventario.dto.MovimientoMensualDTO(
        MONTHNAME(e.fechaEntrada),
        CAST(COUNT(e) AS int),
        0
    )
    FROM Entrada e
    GROUP BY MONTHNAME(e.fechaEntrada)
    ORDER BY MIN(e.fechaEntrada)
""")
    List<MovimientoMensualDTO> getMovimientosMensuales();

    long countByFechaEntradaBetweenAndUsuarioId(LocalDateTime inicio, LocalDateTime fin, int id);
}
