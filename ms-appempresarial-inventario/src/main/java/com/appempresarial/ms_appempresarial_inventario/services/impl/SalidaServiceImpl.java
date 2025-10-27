package com.appempresarial.ms_appempresarial_inventario.services.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.appempresarial.ms_appempresarial_inventario.dto.ProductoDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.SalidaRequestDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.SalidaResponseDTO;
import com.appempresarial.ms_appempresarial_inventario.exceptions.ResourceNotFoundException;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleSalida;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Producto;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Salida;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Usuario;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.SalidaRepository;
import com.appempresarial.ms_appempresarial_inventario.security.UsuarioPrincipal;
import com.appempresarial.ms_appempresarial_inventario.services.DetalleSalidaService;
import com.appempresarial.ms_appempresarial_inventario.services.ProductoService;
import com.appempresarial.ms_appempresarial_inventario.services.SalidaService;
import com.appempresarial.ms_appempresarial_inventario.services.UsuarioService;
import com.appempresarial.ms_appempresarial_inventario.util.PDFUtil;

import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;

@Service
public class SalidaServiceImpl implements SalidaService {

    private final SalidaRepository salidaRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final DetalleSalidaService detalleSalidaService;

    public SalidaServiceImpl(SalidaRepository salidaRepository, UsuarioService usuarioService, ProductoService productoService, DetalleSalidaService detalleSalidaService) {
        this.salidaRepository = salidaRepository;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
        this.detalleSalidaService = detalleSalidaService;
    }

    @Override
    @Transactional
    public SalidaResponseDTO crearSalida(SalidaRequestDTO salidaRequestDTO) {
        // Validar lista de productos
        List<ProductoDTO> listaProductos = salidaRequestDTO.getListaProductos();
        if (listaProductos == null || listaProductos.isEmpty()) {
            throw new ValidationException("La lista de productos no puede estar vacía");
        }
        //Validar existencia y stock de productos antes de guardar nada
        for (ProductoDTO item : listaProductos) {
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new ValidationException(
                        "La cantidad del producto " + item.getNombre() + " debe ser mayor a 0"
                );
            }

            Producto producto = this.productoService.buscarProductoPorId(item.getId());
            if (producto == null) {
                throw new ValidationException(
                        "El producto con ID " + item.getId() + " no existe"
                );
            }

            if (producto.getStock() < item.getCantidad()) {
                throw new ValidationException(
                        "Stock insuficiente para el producto " + producto.getNombre()
                );
            }
        }

        Usuario usuario = this.usuarioAutenticado();

        LocalDateTime fechaActual = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Salida salida = new Salida();
        salida.setDescripcion(salidaRequestDTO.getDescripcion());
        salida.setFechaSalida(fechaActual);
        salida.setUsuario(usuario);
        this.salidaRepository.save(salida);

        double total = 0;
        for (ProductoDTO item : listaProductos) {
            Producto producto = this.productoService.buscarProductoPorId(item.getId());

            int nuevoStock = producto.getStock() - item.getCantidad();
            productoService.actualizarStock(nuevoStock, producto);

            DetalleSalida detalle = new DetalleSalida();
            detalle.setSalida(salida);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());

            this.detalleSalidaService.crearDetalleSalida(detalle);

            total += producto.getPrecio() * item.getCantidad();
        }

        SalidaResponseDTO response = new SalidaResponseDTO();
        response.setDescripcion(salida.getDescripcion());
        response.setFechaSalida(fechaActual);
        response.setUsuario(usuario.getUsername());
        response.setTotal(total);
        this.actualizarTotal(salida, total);
        return response;
    }

    @Override
    public Salida actualizarSalida(int id, Salida salida) {
        //buscamos al usuario
        Usuario usuarioEncontrado = this.usuarioService.buscarUsuarioPorId(id);
        Salida salidaEncontrada = this.buscarSalidaPorId(id);
        salidaEncontrada.setDescripcion(salida.getDescripcion());
        salidaEncontrada.setFechaSalida(salida.getFechaSalida());
        salidaEncontrada.setUsuario(usuarioEncontrado);
        return this.salidaRepository.save(salidaEncontrada);
    }

    @Override
    public Salida buscarSalidaPorId(int id) {
        return this.salidaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Entrada no encontrada"));
    }

    @Override
    public Page<SalidaResponseDTO> listarSalidas(Pageable pageable, LocalDate fechaInicio, LocalDate fechaFin) {
        Page<Salida> salidas;
        Usuario usuarioAutenticado = this.usuarioAutenticado();
        if (usuarioAutenticado.getRol().equals("ADMIN")) {
            if (fechaInicio != null && fechaFin != null) {
                salidas = this.salidaRepository.findByFechaSalidaBetween(
                        fechaInicio.atStartOfDay(),
                        fechaFin.atTime(LocalTime.MAX),
                        pageable
                );
            } else {
                salidas = this.salidaRepository.findAll(pageable);
            }

        } else {
            if (fechaInicio != null && fechaFin != null) {
                salidas = this.salidaRepository.findByFechaSalidaBetweenAndUsuarioId(
                        fechaInicio.atStartOfDay(),
                        fechaFin.atTime(LocalTime.MAX),
                        usuarioAutenticado.getId(),
                        pageable
                );
            } else {
                salidas = this.salidaRepository.findByUsuarioId(usuarioAutenticado.getId(), pageable);
            }
        }
        // Convertir Page<Entrada> -> Page<EntradaResponseDTO>
        return salidas.map(e -> new SalidaResponseDTO(
                e.getId(),
                e.getDescripcion(),
                e.getFechaSalida(),
                e.getTotal(),
                e.getUsuario().getNombres()
        ));
    }

    @Override
    public byte[] generarPDFDetalleSalida(int salidaId) {
        List<DetalleSalida> detalles = this.detalleSalidaService.listarDetallesSalidasPorSalidaId(salidaId);

        String tituloDocumento = "Detalle de Salida #" + salidaId;
        String logoPath = "src/main/resources/static/images/appempresarial.png";
        return PDFUtil.generarPDFDetalleSalida(tituloDocumento, detalles, logoPath);
    }

    private Salida actualizarTotal(Salida salida, double total) {
        salida.setTotal(total);
        this.salidaRepository.save(salida);
        return salida;
    }

    private Usuario usuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal usuarioPrincipal = (UsuarioPrincipal) auth.getPrincipal();
        int idUsuario = usuarioPrincipal.getId();
        Usuario usuario = this.usuarioService.buscarUsuarioPorId(idUsuario);
        return usuario;
    }
}
