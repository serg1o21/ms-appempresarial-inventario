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

import com.appempresarial.ms_appempresarial_inventario.dto.SalidaRequestDTO;
import com.appempresarial.ms_appempresarial_inventario.dto.SalidaResponseDTO;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleSalida;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Salida;
import com.appempresarial.ms_appempresarial_inventario.services.DetalleSalidaService;
import com.appempresarial.ms_appempresarial_inventario.services.SalidaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/salidas")
public class SalidaController {

    private final SalidaService salidaService;
    private final DetalleSalidaService detalleSalidaService;

    public SalidaController(SalidaService salidaService, DetalleSalidaService detalleSalidaService) {
        this.salidaService = salidaService;
        this.detalleSalidaService = detalleSalidaService;
    }

    @GetMapping
    public ResponseEntity<Page<SalidaResponseDTO>> listarSalidas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SalidaResponseDTO> salidas = this.salidaService.listarSalidas(pageable, fechaInicio, fechaFin);
        return ResponseEntity.ok(salidas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarSalidaPorId(@PathVariable int id) {
        Salida salidaEncontrada = this.salidaService.buscarSalidaPorId(id);
        return ResponseEntity.ok(salidaEncontrada);
    }

    //detalle
    @GetMapping("/{id}/detalles")
    public ResponseEntity<?> listarDetallesPorId(@PathVariable int id) {
        List<DetalleSalida> listarDetalles = this.detalleSalidaService.listarDetallesSalidasPorSalidaId(id);
        return ResponseEntity.ok(listarDetalles);
    }

    @PostMapping
    public ResponseEntity<SalidaResponseDTO> crearSalida(@Valid @RequestBody SalidaRequestDTO salidaRequestDTO) {
        SalidaResponseDTO nuevaSalida = this.salidaService.crearSalida(salidaRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaSalida);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarSalida(@PathVariable int id, @RequestBody Salida salida) {
        Salida actualizarEntrada = this.salidaService.actualizarSalida(id, salida);
        return ResponseEntity.ok(actualizarEntrada);
    }

    //descarga pdf
    @GetMapping("/{id}/detalle/pdf")
    public ResponseEntity<byte[]> descargarDetallePDF(@PathVariable int id) {
        byte[] pdf = this.salidaService.generarPDFDetalleSalida(id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_salida_" + id + "_detalle" + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
