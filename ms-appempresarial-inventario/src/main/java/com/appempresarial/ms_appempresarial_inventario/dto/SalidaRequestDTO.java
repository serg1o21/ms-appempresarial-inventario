package com.appempresarial.ms_appempresarial_inventario.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SalidaRequestDTO {

    @NotBlank(message = "Ingrese una descripción de la operación")
    private String descripcion;
    private LocalDateTime fechaEntrada;
    private List<ProductoDTO> listaProductos;

}
