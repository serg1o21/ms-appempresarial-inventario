package com.appempresarial.ms_appempresarial_inventario.services;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.appempresarial.ms_appempresarial_inventario.dto.EntradaRequestDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.EntradaResponseDTO;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Entrada;

public interface EntradaService {

    EntradaResponseDTO crearEntrada(EntradaRequestDTO entradaRequestDTO);

    Page<EntradaResponseDTO> listarEntradas(Pageable pageable, LocalDate fechaInicio, LocalDate fechaFin);

    Entrada actualizarEntrada(int id, Entrada entrada);

    Entrada buscarEntradaPorId(int id);

    public byte[] generarPDFDetalleEntrada(int entradaId);
}
