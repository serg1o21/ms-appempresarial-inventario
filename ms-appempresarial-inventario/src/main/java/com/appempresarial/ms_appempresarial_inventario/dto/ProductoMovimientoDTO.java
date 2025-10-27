package com.appempresarial.ms_appempresarial_inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductoMovimientoDTO {

    private String producto;
    private int stock;
}
