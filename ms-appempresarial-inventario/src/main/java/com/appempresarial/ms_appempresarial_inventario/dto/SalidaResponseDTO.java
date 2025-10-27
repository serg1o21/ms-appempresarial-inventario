package com.appempresarial.ms_appempresarial_inventario.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalidaResponseDTO {

    private int id;
    private String descripcion;
    private LocalDateTime fechaSalida;
    private double total;
    private String usuario;
}
