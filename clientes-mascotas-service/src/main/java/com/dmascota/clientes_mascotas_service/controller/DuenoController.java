package com.dmascota.clientes_mascotas_service.controller;

import com.dmascota.clientes_mascotas_service.model.Dueno;
import com.dmascota.clientes_mascotas_service.service.DuenoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/clientes")
public class DuenoController {

    private final DuenoService duenoService;

    public DuenoController(DuenoService duenoService) {
        this.duenoService = duenoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Dueno crear(@Valid @RequestBody Dueno dueno) {
        return duenoService.crear(dueno);
    }

    @GetMapping
    public List<Dueno> listar() {
        return duenoService.listarActivos();
    }

    @GetMapping("/{id}")
    public Dueno obtenerPorId(@PathVariable Long id) {
        return duenoService.obtenerPorId(id);
    }
}
