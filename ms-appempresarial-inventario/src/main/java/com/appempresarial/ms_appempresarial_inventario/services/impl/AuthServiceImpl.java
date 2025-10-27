package com.appempresarial.ms_appempresarial_inventario.services.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.appempresarial.ms_appempresarial_inventario.dto.JwtResponseDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.LoginRequestDTO;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Usuario;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.UsuarioRepository;
import com.appempresarial.ms_appempresarial_inventario.services.AuthService;
import com.appempresarial.ms_appempresarial_inventario.services.JwtService;

@Service
public class AuthServiceImpl implements AuthService{

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final PasswordEncoder encoder;



    public AuthServiceImpl(UsuarioRepository usuarioRepository, JwtService jwtService, PasswordEncoder encoder) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.encoder = encoder;
    }

    @Override
    public JwtResponseDTO login(LoginRequestDTO req) {
      Usuario usuario = this.usuarioRepository.findByUsername(req.getUsuario())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!encoder.matches(req.getPassword(), usuario.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        String token = jwtService.generarToken(usuario.getUsername());
        return new JwtResponseDTO(usuario.getUsername(), usuario.getRol());
    }

    
}