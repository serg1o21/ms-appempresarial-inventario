package com.appempresarial.ms_appempresarial_inventario.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductoDTO {

    private int id;
    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "La descripción no puede estar vacía")
    @Size(min = 5, max = 255, message = "La descripción debe tener entre 5 y 255 caracteres")
    private String descripcion;

    @NotNull(message = "El precio no puede estar vacío")
    @DecimalMin(value = "0.1", message = "El precio debe ser mayor a 0")
    private Double precio;

    @NotNull(message = "El stock no puede estar vacío")
    @Min(value = 1, message = "El stock debe ser mayor o igual a 1")
    private Integer stock;

    @NotNull(message = "La categoría no puede estar vacía")
    @Min(value = 1, message = "Debe seleccionar una categoría válida")
    private Integer categoriaId;

    private Integer cantidad;

    @NotNull(message = "El estado no puede estar vacío")
    private Boolean estado;

}
