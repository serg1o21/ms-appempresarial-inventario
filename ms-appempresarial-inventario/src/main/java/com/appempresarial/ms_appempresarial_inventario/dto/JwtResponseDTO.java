package com.appempresarial.ms_appempresarial_inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtResponseDTO {
    private String usuario;
    private String rol;
}