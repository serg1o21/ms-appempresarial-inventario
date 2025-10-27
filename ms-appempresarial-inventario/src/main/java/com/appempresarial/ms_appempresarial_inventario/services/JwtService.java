package com.appempresarial.ms_appempresarial_inventario.services;

public interface JwtService {

    String generarToken(String username);

    String obtenerUsuario(String token);

    boolean validarToken(String token);

}
