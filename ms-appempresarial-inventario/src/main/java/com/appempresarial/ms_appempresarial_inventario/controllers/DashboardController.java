package com.appempresarial.ms_appempresarial_inventario.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.appempresarial.ms_appempresarial_inventario.dto.CategoriaMovimientoDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.MovimientoMensualDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.ProductoMovimientoDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.ResumenAdministradorDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.ResumenInventarioDTO;
import com.appempresarial.ms_appempresarial_inventario.services.DashboardService;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/movimientos-mensuales")
    public List<MovimientoMensualDTO> getMovimientosMensuales() {
        return dashboardService.getMovimientosMensuales();
    }

    @GetMapping("/categorias")
    public List<CategoriaMovimientoDTO> getCategoriasMasUsadas() {
        return dashboardService.getCategoriasMasUsadas();
    }

    @GetMapping("/stock-productos")
    public List<ProductoMovimientoDTO> getProductosAndStock() {
        return dashboardService.getProductosAndStock();
    }

    @GetMapping("/resumen/almacenero")
    public ResumenInventarioDTO obtenerResumenAlmacenero() {
        return dashboardService.obtenerResumenAlmacenero();
    }

    @GetMapping("/resumen/administrador")
    public ResumenAdministradorDTO obtenerResumenAdministrador() {
        return dashboardService.obtenerResumenAdministrador();
    }
}
