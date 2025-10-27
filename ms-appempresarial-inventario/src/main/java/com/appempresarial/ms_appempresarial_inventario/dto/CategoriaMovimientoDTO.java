package com.appempresarial.ms_appempresarial_inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class CategoriaMovimientoDTO {
    private String categoria;
    private Long cantidad;
}