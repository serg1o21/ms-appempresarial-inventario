package com.appempresarial.ms_appempresarial_inventario.services;

import java.util.List;

import com.appempresarial.ms_appempresarial_inventario.dto.CategoriaMovimientoDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.MovimientoMensualDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.ProductoMovimientoDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.ResumenAdministradorDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.ResumenInventarioDTO;

public interface DashboardService {

    List<MovimientoMensualDTO> getMovimientosMensuales();

    List<CategoriaMovimientoDTO> getCategoriasMasUsadas();

    List<ProductoMovimientoDTO> getProductosAndStock();

    ResumenInventarioDTO obtenerResumenAlmacenero();

    ResumenAdministradorDTO obtenerResumenAdministrador();
}
