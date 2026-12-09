package com.dmascota.citas_service.controller;

import com.dmascota.citas_service.model.Cita;
import com.dmascota.citas_service.service.CitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cita crear(@Valid @RequestBody Cita cita) {
        return citaService.crear(cita);
    }

    @GetMapping
    public List<Cita> listar(@RequestParam(required = false) String estado) {
        return citaService.listar(estado);
    }

    @GetMapping("/{id}")
    public Cita obtenerPorId(@PathVariable Long id) {
        return citaService.obtenerPorId(id);
    }

    @PatchMapping("/{id}/estado")
    public Cita actualizarEstado(@PathVariable Long id, @RequestBody CitaService.EstadoRequest request) {
        return citaService.actualizarEstado(id, request.estado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        citaService.eliminar(id);
    }
}
