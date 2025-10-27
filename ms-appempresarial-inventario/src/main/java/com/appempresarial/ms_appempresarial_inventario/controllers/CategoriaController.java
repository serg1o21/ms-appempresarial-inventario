package com.appempresarial.ms_appempresarial_inventario.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.Categoria;
import com.appempresarial.ms_appempresarial_inventario.services.CategoriaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/categorias")

public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<Page<Categoria>> listaCategorias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String nombre
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Categoria> categorias = categoriaService.listarCategorias(pageable, nombre);
        return ResponseEntity.ok(categorias);
    }

    @PostMapping
    public ResponseEntity<?> crearCategoria(@Valid @RequestBody Categoria categoria) {
        Categoria nuevaCategoria = this.categoriaService.crearCategoria(categoria);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarCategoria(@PathVariable int id,@Valid  @RequestBody Categoria categoria) {
        Categoria actualizarCategoria = this.categoriaService.actualizarCategoria(id, categoria);
        return ResponseEntity.status(HttpStatus.OK).body(actualizarCategoria);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarCategoria(@PathVariable int id) {
        this.categoriaService.eliminarCategoria(id);
        return ResponseEntity.status(HttpStatus.OK).body("categoría eliminada");
    }

}
