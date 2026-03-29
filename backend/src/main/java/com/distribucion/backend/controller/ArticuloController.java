package com.distribucion.backend.controller;

import com.distribucion.backend.dto.ArticuloDTO;
import com.distribucion.backend.exception.BadRequestException;
import com.distribucion.backend.service.ArticuloService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articulos")
@CrossOrigin(origins = "http://localhost:4200")
public class ArticuloController {

    @Autowired
    private ArticuloService articuloService;

    @GetMapping
    public ResponseEntity<List<ArticuloDTO>> getAllArticulos() {
        List<ArticuloDTO> articulos = articuloService.findAll();
        return ResponseEntity.ok(articulos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArticuloDTO> getArticuloById(@PathVariable Long id) {
        if (id == null) {
            throw new BadRequestException("ID no puede ser nulo");
        }
        ArticuloDTO articulo = articuloService.findById(id);
        return ResponseEntity.ok(articulo);
    }

    @PostMapping
    public ResponseEntity<ArticuloDTO> createArticulo(@Valid @RequestBody ArticuloDTO articuloDTO) {
        ArticuloDTO nuevoArticulo = articuloService.create(articuloDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoArticulo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ArticuloDTO> updateArticulo(@PathVariable Long id, @Valid @RequestBody ArticuloDTO articuloDTO) {
        if (id == null) {
            throw new BadRequestException("ID no puede ser nulo");
        }
        ArticuloDTO articuloActualizado = articuloService.update(id, articuloDTO);
        return ResponseEntity.ok(articuloActualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteArticulo(@PathVariable Long id) {
        if (id == null) {
            throw new BadRequestException("ID no puede ser nulo");
        }
        articuloService.delete(id);
        return ResponseEntity.ok("Artículo eliminado exitosamente");
    }
}
