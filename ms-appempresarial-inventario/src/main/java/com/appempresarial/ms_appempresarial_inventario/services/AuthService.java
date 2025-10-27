package com.appempresarial.ms_appempresarial_inventario.services;

import com.appempresarial.ms_appempresarial_inventario.dto.JwtResponseDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.LoginRequestDTO;

public interface AuthService {
JwtResponseDTO login(LoginRequestDTO req);


}
