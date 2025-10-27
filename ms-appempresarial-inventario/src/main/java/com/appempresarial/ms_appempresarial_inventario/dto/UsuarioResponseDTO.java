package com.appempresarial.ms_appempresarial_inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponseDTO {

    private int id;
    private String nombres;
    private String apellidos;
    private String username;
    private String rol;
    private Boolean estado;

}
