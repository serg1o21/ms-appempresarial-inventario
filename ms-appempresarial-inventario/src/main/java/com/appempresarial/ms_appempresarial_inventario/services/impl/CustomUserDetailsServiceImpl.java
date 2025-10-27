package com.appempresarial.ms_appempresarial_inventario.services.impl;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Usuario;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.UsuarioRepository;
import com.appempresarial.ms_appempresarial_inventario.security.UsuarioPrincipal;
import com.appempresarial.ms_appempresarial_inventario.services.CustomUserDetailsService;

@Service
public class CustomUserDetailsServiceImpl implements CustomUserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        return UsuarioPrincipal.build(usuario); // Devuelve tu clase con id, username, rol, etc.
    }

}
