package com.appempresarial.ms_appempresarial_inventario.services.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.appempresarial.ms_appempresarial_inventario.dto.CategoriaMovimientoDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.MovimientoMensualDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.ProductoMovimientoDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.ResumenAdministradorDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.ResumenInventarioDTO;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Usuario;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.CategoriaRepository;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.EntradaRepository;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.ProductoRepository;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.SalidaRepository;
import com.appempresarial.ms_appempresarial_inventario.security.UsuarioPrincipal;
import com.appempresarial.ms_appempresarial_inventario.services.DashboardService;
import com.appempresarial.ms_appempresarial_inventario.services.UsuarioService;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final EntradaRepository entradaRepository;
    private final SalidaRepository salidaRepository;
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioService usuarioService;

    public DashboardServiceImpl(EntradaRepository entradaRepository,
            SalidaRepository salidaRepository,
            ProductoRepository productoRepository, UsuarioService usuarioService, CategoriaRepository categoriaRepository) {
        this.entradaRepository = entradaRepository;
        this.salidaRepository = salidaRepository;
        this.productoRepository = productoRepository;
        this.usuarioService = usuarioService;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public List<MovimientoMensualDTO> getMovimientosMensuales() {
        List<MovimientoMensualDTO> movimientos = entradaRepository.getMovimientosMensuales();

        for (int i = 0; i < movimientos.size(); i++) {
            MovimientoMensualDTO m = movimientos.get(i);
            int salidas = salidaRepository.getSalidasPorMes(m.getMes());
            movimientos.set(i, new MovimientoMensualDTO(m.getMes(), m.getEntradas(), salidas));
        }
        return movimientos;
    }

    @Override
    public List<CategoriaMovimientoDTO> getCategoriasMasUsadas() {
        return productoRepository.getProductosPorCategoria();
    }

    @Override
    public List<ProductoMovimientoDTO> getProductosAndStock() {
        return productoRepository.getProductosAndStock();
    }

    @Override
    public ResumenInventarioDTO obtenerResumenAlmacenero() {
        Usuario usuario = this.usuarioAutenticado();
        long totalProductos = productoRepository.count();
        long productosAgotados = productoRepository.countByStockEquals(0);
        LocalDate hoy = LocalDate.now();
        LocalDateTime inicioDia = hoy.atStartOfDay();
        LocalDateTime finDia = hoy.atTime(23, 59, 59);
        long entradasHoy = entradaRepository.countByFechaEntradaBetweenAndUsuarioId(inicioDia, finDia, usuario.getId());
        long salidasHoy = salidaRepository.countByFechaSalidaBetweenAndUsuarioId(inicioDia, finDia, usuario.getId());
        return new ResumenInventarioDTO(totalProductos, productosAgotados, entradasHoy, salidasHoy);
    }

    @Override
    public ResumenAdministradorDTO obtenerResumenAdministrador() {
        //productos
        long totalProductos = productoRepository.count();
        //categorias
        long totalCategorias = categoriaRepository.count();
        //usuarios
        long totalUsuarios = usuarioService.countUsuarios();
        //entradas
        long totalEntradas = entradaRepository.count();
        //salidas
        long totalSalidas = salidaRepository.count();

        return new ResumenAdministradorDTO(totalProductos, totalCategorias, totalUsuarios, totalEntradas, totalSalidas);
    }

    private Usuario usuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal usuarioPrincipal = (UsuarioPrincipal) auth.getPrincipal();
        int idUsuario = usuarioPrincipal.getId();
        Usuario usuario = this.usuarioService.buscarUsuarioPorId(idUsuario);
        return usuario;
    }

}
