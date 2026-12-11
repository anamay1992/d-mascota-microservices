package com.dmascota.clientes_mascotas_service.service;

import com.dmascota.clientes_mascotas_service.model.Dueno;
import com.dmascota.clientes_mascotas_service.model.Mascota;
import com.dmascota.clientes_mascotas_service.repository.DuenoRepository;
import com.dmascota.clientes_mascotas_service.repository.MascotaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class MascotaService {

    private final MascotaRepository mascotaRepository;
    private final DuenoRepository duenoRepository;

    public MascotaService(MascotaRepository mascotaRepository, DuenoRepository duenoRepository) {
        this.mascotaRepository = mascotaRepository;
        this.duenoRepository = duenoRepository;
    }

    public Mascota crear(Mascota mascota) {
        Long duenoId = mascota.getDuenoId();
        if (duenoId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar duenoId");
        }
        Dueno dueno = duenoRepository.findById(duenoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dueño no encontrado"));

        if (!Boolean.TRUE.equals(dueno.getActivo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El dueño está inactivo");
        }

        mascota.setDueno(dueno);
        mascota.setActivo(true);
        return mascotaRepository.save(mascota);
    }

    public Mascota obtenerPorId(Long id) {
        return mascotaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mascota no encontrada"));
    }

    public List<Mascota> listarPorDueno(Long duenoId) {
        if (!duenoRepository.existsById(duenoId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Dueño no encontrado");
        }
        return mascotaRepository.findByDueno_IdAndActivoTrue(duenoId);
    }
}
