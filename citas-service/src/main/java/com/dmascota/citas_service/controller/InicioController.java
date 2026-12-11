package com.dmascota.citas_service.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Responde en la raíz del servicio para que abrir su URL sola no muestre un 404. */
@CrossOrigin(origins = "*")
@RestController
public class InicioController {

    @GetMapping("/")
    public Map<String, Object> inicio() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("servicio", "citas-service");
        info.put("estado", "en línea");
        info.put("descripcion", "Microservicio de citas de D Mascota (API REST)");
        info.put("endpoints", List.of(
                "GET /api/citas",
                "GET /api/citas/{id}",
                "POST /api/citas",
                "PATCH /api/citas/{id}/estado",
                "DELETE /api/citas/{id}",
                "GET /actuator/health"));
        return info;
    }
}
