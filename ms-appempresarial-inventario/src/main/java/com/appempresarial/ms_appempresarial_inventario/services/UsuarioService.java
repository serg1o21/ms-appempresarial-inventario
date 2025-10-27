package com.appempresarial.ms_appempresarial_inventario.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.appempresarial.ms_appempresarial_inventario.dto.UsuarioRequestDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.UsuarioResponseDTO;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Usuario;

public interface UsuarioService {

    Page<UsuarioResponseDTO> listarUsuarios(Pageable pageable, String nombre);

    Usuario buscarUsuarioPorId(int id);

    UsuarioResponseDTO crearUsuario(UsuarioRequestDTO usuarioRequestDTO);

    UsuarioResponseDTO actualizarUsuario(UsuarioRequestDTO usuarioRequestDTO, int id);

    UsuarioResponseDTO obtenerPorUsername(String username);

    String getUsernameFromToken(String token);

    long countUsuarios();

}
