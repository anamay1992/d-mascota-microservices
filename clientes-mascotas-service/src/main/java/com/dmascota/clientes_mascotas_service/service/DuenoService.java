package com.dmascota.clientes_mascotas_service.service;

import com.dmascota.clientes_mascotas_service.model.Dueno;
import com.dmascota.clientes_mascotas_service.repository.DuenoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class DuenoService {

    private final DuenoRepository duenoRepository;

    public DuenoService(DuenoRepository duenoRepository) {
        this.duenoRepository = duenoRepository;
    }

    public Dueno crear(Dueno dueno) {
        if (duenoRepository.existsByDni(dueno.getDni())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con ese DNI");
        }
        if (duenoRepository.existsByEmail(dueno.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con ese correo");
        }
        dueno.setActivo(true);
        return duenoRepository.save(dueno);
    }

    public List<Dueno> listarActivos() {
        return duenoRepository.findByActivoTrue();
    }

    public Dueno obtenerPorId(Long id) {
        return duenoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
    }
}
