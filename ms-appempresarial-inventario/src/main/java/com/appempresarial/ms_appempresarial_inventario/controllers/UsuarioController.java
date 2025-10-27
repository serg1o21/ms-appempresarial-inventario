package com.appempresarial.ms_appempresarial_inventario.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.appempresarial.ms_appempresarial_inventario.dto.UsuarioRequestDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.UsuarioResponseDTO;
import com.appempresarial.ms_appempresarial_inventario.services.UsuarioService;
import com.appempresarial.ms_appempresarial_inventario.validation.OnCreate;
import com.appempresarial.ms_appempresarial_inventario.validation.OnUpdate;

@RestController
@RequestMapping("/usuarios")

public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<Page<UsuarioResponseDTO>> listarUsuarios(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String nombre
    ) {

        Pageable pageable = PageRequest.of(page, size);
        Page<UsuarioResponseDTO> usuarios = this.usuarioService.listarUsuarios(pageable, nombre);
        return ResponseEntity.ok(usuarios);
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crearUsuario(@Validated(OnCreate.class) @RequestBody UsuarioRequestDTO usuarioRequestDTO) {
        UsuarioResponseDTO nuevoUsuario = this.usuarioService.crearUsuario(usuarioRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> actualizarUsuario(@Validated(OnUpdate.class) @RequestBody UsuarioRequestDTO usuarioRequestDTO, @PathVariable int id) {
        UsuarioResponseDTO nuevoUsuario = this.usuarioService.actualizarUsuario(usuarioRequestDTO, id);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);
    }
}
