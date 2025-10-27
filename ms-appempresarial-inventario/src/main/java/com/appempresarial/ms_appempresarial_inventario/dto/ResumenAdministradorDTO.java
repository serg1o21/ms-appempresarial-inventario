package com.appempresarial.ms_appempresarial_inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResumenAdministradorDTO {

    private long totalProductos;
    private long totalCategorias;
    private long totalUsuarios;
    private long totalEntradas;
    private long totalSalidas;
}
