package com.appempresarial.ms_appempresarial_inventario.services.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.appempresarial.ms_appempresarial_inventario.dto.UsuarioRequestDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.UsuarioResponseDTO;
import com.appempresarial.ms_appempresarial_inventario.exceptions.ResourceNotFoundException;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Usuario;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.UsuarioRepository;
import com.appempresarial.ms_appempresarial_inventario.services.JwtService;
import com.appempresarial.ms_appempresarial_inventario.services.UsuarioService;

import jakarta.validation.ValidationException;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    //inyectamos a nuestro repositorio
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public Page<UsuarioResponseDTO> listarUsuarios(Pageable pageable, String nombre) {
        Page<Usuario> usuarios;

        if (nombre != null) {
            usuarios = this.usuarioRepository.findByNombresContainingIgnoreCase(nombre, pageable);
        } else {
            usuarios = this.usuarioRepository.findAll(pageable);
        }

        return usuarios.map(e -> new UsuarioResponseDTO(
                e.getId(),
                e.getNombres(),
                e.getApellidos(),
                e.getUsername(),
                e.getRol(),
                e.getEstado()
        ));
    }

    @Override
    public UsuarioResponseDTO crearUsuario(UsuarioRequestDTO usuarioRequestDTO) {
        //verificamos la existencia del username en nuestros registros
        boolean isUsernameExist= this.usuarioRepository.existsByUsername(usuarioRequestDTO.getUsername());
        if(isUsernameExist) {
            throw new ValidationException("El username ingresado ya existe");
        }
        // 1️⃣ Mapear DTO a entidad
        Usuario usuario = new Usuario();
        usuario.setNombres(usuarioRequestDTO.getNombres());
        usuario.setApellidos(usuarioRequestDTO.getApellidos());
        usuario.setUsername(usuarioRequestDTO.getUsername());
        usuario.setRol(usuarioRequestDTO.getRol());
        usuario.setPassword(this.passwordEncoder.encode(usuarioRequestDTO.getPassword()));
        usuario.setEstado(usuarioRequestDTO.getEstado());

        Usuario nuevoUsuario = this.usuarioRepository.save(usuario);

        UsuarioResponseDTO usuarioResponseDTO = new UsuarioResponseDTO();
        usuarioResponseDTO.setId(nuevoUsuario.getId());
        usuarioResponseDTO.setNombres(nuevoUsuario.getNombres());
        usuarioResponseDTO.setApellidos(nuevoUsuario.getApellidos());
        usuarioResponseDTO.setUsername(nuevoUsuario.getUsername());
        usuarioResponseDTO.setRol(nuevoUsuario.getRol());
        usuarioResponseDTO.setEstado(nuevoUsuario.getEstado());

        return usuarioResponseDTO;
    }

    @Override
    public UsuarioResponseDTO actualizarUsuario(UsuarioRequestDTO usuarioRequestDTO, int id) {
        Usuario usuarioEncontrado = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (usuarioRequestDTO.getNombres() != null) {
            usuarioEncontrado.setNombres(usuarioRequestDTO.getNombres());
        }

        if (usuarioRequestDTO.getApellidos() != null) {
            usuarioEncontrado.setApellidos(usuarioRequestDTO.getApellidos());
        }

        if (usuarioRequestDTO.getUsername() != null) {
            usuarioEncontrado.setUsername(usuarioRequestDTO.getUsername());
        }

        if (usuarioRequestDTO.getRol() != null) {
            usuarioEncontrado.setRol(usuarioRequestDTO.getRol());
        }

        if (usuarioRequestDTO.getEstado() != null) {
            usuarioEncontrado.setEstado(usuarioRequestDTO.getEstado());
        }

        if (usuarioRequestDTO.getPassword() != null && !usuarioRequestDTO.getPassword().isBlank()) {
            usuarioEncontrado.setPassword(passwordEncoder.encode(usuarioRequestDTO.getPassword()));
        }

        Usuario usuarioActualizado = usuarioRepository.save(usuarioEncontrado);

        UsuarioResponseDTO usuarioResponseDTO = new UsuarioResponseDTO();
        usuarioResponseDTO.setId(usuarioActualizado.getId());
        usuarioResponseDTO.setNombres(usuarioActualizado.getNombres());
        usuarioResponseDTO.setApellidos(usuarioActualizado.getApellidos());
        usuarioResponseDTO.setUsername(usuarioActualizado.getUsername());
        usuarioResponseDTO.setRol(usuarioActualizado.getRol());
        usuarioResponseDTO.setEstado(usuarioActualizado.getEstado());
        return usuarioResponseDTO;
    }

    @Override
    public Usuario buscarUsuarioPorId(int id) {
        Usuario usuarioEncontrado = this.usuarioRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return usuarioEncontrado;
    }

    @Override
    public UsuarioResponseDTO obtenerPorUsername(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);
        if (usuario == null) {
            return null;
        }
        UsuarioResponseDTO usuarioResponseDTO = new UsuarioResponseDTO();
        usuarioResponseDTO.setNombres(usuario.getNombres());
        usuarioResponseDTO.setApellidos(usuario.getApellidos());
        usuarioResponseDTO.setUsername(usuario.getUsername());
        usuarioResponseDTO.setRol(usuario.getRol());
        usuarioResponseDTO.setEstado(usuario.getEstado());
        return usuarioResponseDTO;
    }

    @Override
    public String getUsernameFromToken(String token) {
        try {
            return jwtService.obtenerUsuario(token);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public long countUsuarios() {
        return usuarioRepository.count();
    }

}
