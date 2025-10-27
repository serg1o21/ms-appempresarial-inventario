package com.appempresarial.ms_appempresarial_inventario.services;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.appempresarial.ms_appempresarial_inventario.dto.SalidaRequestDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.SalidaResponseDTO;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Salida;

public interface SalidaService {

    SalidaResponseDTO crearSalida(SalidaRequestDTO salidaRequestDTO);

    Page<SalidaResponseDTO> listarSalidas(Pageable pageable, LocalDate fechaInicio, LocalDate fechaFin);

    Salida actualizarSalida(int id, Salida salida);

    Salida buscarSalidaPorId(int id);

    public byte[] generarPDFDetalleSalida(int salidaId);
}
