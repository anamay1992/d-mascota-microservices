package com.dmascota.clientes_mascotas_service.controller;

import com.dmascota.clientes_mascotas_service.model.Mascota;
import com.dmascota.clientes_mascotas_service.service.MascotaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/mascotas")
public class MascotaController {

    private final MascotaService mascotaService;

    public MascotaController(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mascota crear(@Valid @RequestBody Mascota mascota) {
        return mascotaService.crear(mascota);
    }

    @GetMapping("/{id}")
    public Mascota obtenerPorId(@PathVariable Long id) {
        return mascotaService.obtenerPorId(id);
    }

    @GetMapping("/dueno/{duenoId}")
    public List<Mascota> listarPorDueno(@PathVariable Long duenoId) {
        return mascotaService.listarPorDueno(duenoId);
    }
}
