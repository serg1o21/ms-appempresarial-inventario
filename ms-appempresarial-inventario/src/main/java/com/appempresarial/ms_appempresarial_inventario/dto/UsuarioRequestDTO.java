package com.appempresarial.ms_appempresarial_inventario.dto;

import com.appempresarial.ms_appempresarial_inventario.validation.OnCreate;
import com.appempresarial.ms_appempresarial_inventario.validation.OnUpdate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class UsuarioRequestDTO {

    private int id; // Normalmente este campo no se valida, ya que lo genera la BD

    @NotBlank(message = "El nombre no puede estar vacío", groups = {OnCreate.class, OnUpdate.class})
    private String nombres;

    @NotBlank(message = "El apellido no puede estar vacío", groups = {OnCreate.class, OnUpdate.class})
    private String apellidos;

    @NotBlank(message = "El usuario no puede estar vacío", groups = {OnCreate.class, OnUpdate.class})
    private String username;

    @NotBlank(message = "El rol no puede estar vacío", groups = {OnCreate.class, OnUpdate.class})
    @Pattern(regexp = "^(ADMIN|ALMACENERO)$", message = "El rol debe ser ADMIN o ALMACENERO", groups = {OnCreate.class, OnUpdate.class})
    private String rol;

    @NotBlank(message = "La contraseña no puede estar vacía", groups = {OnCreate.class})
    @Size(min = 3, max = 20, message = "La contraseña debe tener entre 3 y 20 caracteres", groups = {OnCreate.class, OnUpdate.class})
    private String password;

    @NotNull(message = "El estado no puede estar vacío",groups = {OnCreate.class, OnUpdate.class})
    private Boolean estado;
}
