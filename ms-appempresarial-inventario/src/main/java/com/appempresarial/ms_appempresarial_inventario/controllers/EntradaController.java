package com.appempresarial.ms_appempresarial_inventario.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.appempresarial.ms_appempresarial_inventario.dto.EntradaRequestDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.EntradaResponseDTO;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleEntrada;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Entrada;
import com.appempresarial.ms_appempresarial_inventario.services.DetalleEntradaService;
import com.appempresarial.ms_appempresarial_inventario.services.EntradaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/entradas")
public class EntradaController {

    //inyectamos al servicio
    private final EntradaService entradaService;
    private final DetalleEntradaService detalleEntradaService;

    public EntradaController(EntradaService entradaService, DetalleEntradaService detalleEntradaService) {
        this.entradaService = entradaService;
        this.detalleEntradaService = detalleEntradaService;
    }

    @GetMapping
    public ResponseEntity<Page<EntradaResponseDTO>> listarEntradas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<EntradaResponseDTO> entradas = this.entradaService.listarEntradas(pageable, fechaInicio, fechaFin);
        return ResponseEntity.ok(entradas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarEntradaPorId(@PathVariable int id) {
        Entrada entradaEncontrada = this.entradaService.buscarEntradaPorId(id);
        return ResponseEntity.ok(entradaEncontrada);
    }

    //detalle
    @GetMapping("/{id}/detalles")
    public ResponseEntity<?> listarDetallesPorId(@PathVariable int id) {
        List<DetalleEntrada> listarDetalles = this.detalleEntradaService.listarDetallesEntradasPorEntradaId(id);
        return ResponseEntity.ok(listarDetalles);
    }

    @PostMapping
    public ResponseEntity<EntradaResponseDTO> crearEntrada(@Valid @RequestBody EntradaRequestDTO entradaRequestDTO) {
        EntradaResponseDTO nuevaEntrada = this.entradaService.crearEntrada(entradaRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaEntrada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarEntrada(@PathVariable int id, @RequestBody Entrada entrada) {
        Entrada actualizarEntrada = this.entradaService.actualizarEntrada(id, entrada);
        return ResponseEntity.ok(actualizarEntrada);
    }

    //descarga pdf
    @GetMapping("/{id}/detalle/pdf")
    public ResponseEntity<byte[]> descargarDetallePDF(@PathVariable int id) {
        byte[] pdf = entradaService.generarPDFDetalleEntrada(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_entrada_" + id + "_detalle" + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

}
