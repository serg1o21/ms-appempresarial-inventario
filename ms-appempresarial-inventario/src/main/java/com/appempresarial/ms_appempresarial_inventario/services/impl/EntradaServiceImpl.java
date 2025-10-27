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

import com.appempresarial.ms_appempresarial_inventario.dto.EntradaRequestDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.EntradaResponseDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.ProductoDTO;
import com.appempresarial.ms_appempresarial_inventario.exceptions.ResourceNotFoundException;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleEntrada;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Entrada;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Producto;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Usuario;
import com.appempresarial.ms_appempresarial_inventario.persistance.repository.EntradaRepository;
import com.appempresarial.ms_appempresarial_inventario.security.UsuarioPrincipal;
import com.appempresarial.ms_appempresarial_inventario.services.DetalleEntradaService;
import com.appempresarial.ms_appempresarial_inventario.services.EntradaService;
import com.appempresarial.ms_appempresarial_inventario.services.ProductoService;
import com.appempresarial.ms_appempresarial_inventario.services.UsuarioService;
import com.appempresarial.ms_appempresarial_inventario.util.PDFUtil;

import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;

@Service
public class EntradaServiceImpl implements EntradaService {

    //inyectamos
    private final EntradaRepository entradaRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final DetalleEntradaService detalleEntradaService;

    public EntradaServiceImpl(EntradaRepository entradaRepository, UsuarioService usuarioService, ProductoService productoService, DetalleEntradaService detalleEntradaService) {
        this.entradaRepository = entradaRepository;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
        this.detalleEntradaService = detalleEntradaService;
    }

    @Override
    public Page<EntradaResponseDTO> listarEntradas(Pageable pageable, LocalDate fechaInicio, LocalDate fechaFin) {
        Page<Entrada> entradas;
        Usuario usuarioAutenticado = this.usuarioAutenticado();
        if (usuarioAutenticado.getRol().equals("ADMIN")) {
            if (fechaInicio != null && fechaFin != null) {
                entradas = entradaRepository.findByFechaEntradaBetween(
                        fechaInicio.atStartOfDay(),
                        fechaFin.atTime(LocalTime.MAX),
                        pageable
                );
            } else {
                entradas = entradaRepository.findAll(pageable);
            }
        } else {
            if (fechaInicio != null && fechaFin != null) {
                entradas = entradaRepository.findByFechaEntradaBetweenAndUsuarioId(
                        fechaInicio.atStartOfDay(),
                        fechaFin.atTime(LocalTime.MAX),
                        usuarioAutenticado.getId(),
                        pageable
                );
            } else {
                entradas = entradaRepository.findByUsuarioId(usuarioAutenticado.getId(), pageable);
            }
        }

        // Convertir Page<Entrada> -> Page<EntradaResponseDTO>
        return entradas.map(e -> new EntradaResponseDTO(
                e.getId(),
                e.getDescripcion(),
                e.getFechaEntrada(),
                e.getTotal(),
                e.getUsuario().getNombres()
        ));
    }

    @Transactional
    @Override
    public EntradaResponseDTO crearEntrada(EntradaRequestDTO entradaRequestDTO) {
        // Obtener usuario autenticado
        Usuario usuario = this.usuarioAutenticado();

        // Crear la entrada
        LocalDateTime fechaActual = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Entrada entrada = new Entrada();
        entrada.setDescripcion(entradaRequestDTO.getDescripcion());
        entrada.setFechaEntrada(fechaActual);
        entrada.setUsuario(usuario);
        this.entradaRepository.save(entrada);

        // Validar lista de productos
        List<ProductoDTO> listaProductos = entradaRequestDTO.getListaProductos();
        if (listaProductos == null || listaProductos.isEmpty()) {
            throw new ValidationException("La lista de productos no puede estar vacía");
        }

        // Validar existencia y cantidades antes de procesar
        for (ProductoDTO item : listaProductos) {
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new ValidationException(
                        "La cantidad del producto " + item.getNombre() + " debe ser mayor a 0"
                );
            }
            Producto producto = this.productoService.buscarProductoPorId(item.getId());
            if (producto == null) {
                throw new ValidationException("El producto con id " + item.getId() + " no existe");
            }
        }

        // Procesar productos válidos
        double total = 0;
        for (ProductoDTO item : listaProductos) {
            Producto productoEncontrado = this.productoService.buscarProductoPorId(item.getId());

            int cantidad = item.getCantidad();
            int stockActual = productoEncontrado.getStock();
            int nuevoStock = stockActual + cantidad;

            // Actualizar stock
            productoService.actualizarStock(nuevoStock, productoEncontrado);

            // Registrar detalle
            DetalleEntrada nuevoDetalle = new DetalleEntrada();
            nuevoDetalle.setEntrada(entrada);
            nuevoDetalle.setProducto(productoEncontrado);
            nuevoDetalle.setCantidad(cantidad);
            nuevoDetalle.setPrecioUnitario(productoEncontrado.getPrecio());

            this.detalleEntradaService.crearDetalleEntrada(nuevoDetalle);

            // Acumular total
            total += productoEncontrado.getPrecio() * cantidad;
        }

        // Armar respuesta
        EntradaResponseDTO response = new EntradaResponseDTO();
        response.setId(entrada.getId());
        response.setDescripcion(entrada.getDescripcion());
        response.setFechaEntrada(entrada.getFechaEntrada());
        response.setUsuario(usuario.getUsername());
        response.setTotal(total);
        //actualizamos la entrada
        this.actualizarTotal(entrada, total);
        return response;
    }

    @Override
    public Entrada actualizarEntrada(int id, Entrada entrada) {
        //buscamos al usuario
        Usuario usuarioEncontrado = this.usuarioService.buscarUsuarioPorId(id);
        Entrada entradaEncontrada = this.buscarEntradaPorId(id);
        entradaEncontrada.setDescripcion(entrada.getDescripcion());
        entradaEncontrada.setFechaEntrada(entrada.getFechaEntrada());
        entradaEncontrada.setUsuario(usuarioEncontrado);
        return this.entradaRepository.save(entradaEncontrada);
    }

    @Override
    public Entrada buscarEntradaPorId(int id) {
        return this.entradaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Entrada no encontrada"));
    }

    @Override
    public byte[] generarPDFDetalleEntrada(int entradaId) {
        List<DetalleEntrada> detalles = this.detalleEntradaService.listarDetallesEntradasPorEntradaId(entradaId);

        String tituloDocumento = "Detalle de Entrada #" + entradaId;
        String logoPath = "src/main/resources/static/images/appempresarial.png";
        return PDFUtil.generarPDFDetalleEntrada(tituloDocumento, detalles, logoPath);
    }

    private Usuario usuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UsuarioPrincipal usuarioPrincipal = (UsuarioPrincipal) auth.getPrincipal();
        int idUsuario = usuarioPrincipal.getId();
        Usuario usuario = this.usuarioService.buscarUsuarioPorId(idUsuario);
        return usuario;
    }

    private Entrada actualizarTotal(Entrada entrada, double total) {
        entrada.setTotal(total);
        this.entradaRepository.save(entrada);
        return entrada;
    }

}
