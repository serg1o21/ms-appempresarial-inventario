package com.appempresarial.ms_appempresarial_inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResumenInventarioDTO {
    private long totalProductos;
    private long productosAgotados;
    private long entradasHoy;
    private long salidasHoy;
}
