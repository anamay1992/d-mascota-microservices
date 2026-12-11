package com.dmascota.clientes_mascotas_service.controller;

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
        info.put("servicio", "clientes-mascotas-service");
        info.put("estado", "en línea");
        info.put("descripcion", "Microservicio de clientes y mascotas de D Mascota (API REST)");
        info.put("endpoints", List.of(
                "GET /api/clientes",
                "GET /api/clientes/{id}",
                "POST /api/clientes",
                "GET /api/mascotas/{id}",
                "GET /api/mascotas/dueno/{duenoId}",
                "POST /api/mascotas",
                "GET /actuator/health"));
        return info;
    }
}
