package com.dmascota.citas_service.service;

import com.dmascota.citas_service.model.Cita;
import com.dmascota.citas_service.repository.CitaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final RestClient restClient;

    public CitaService(CitaRepository citaRepository, @Value("${clientes-service.url}") String clientesServiceUrl) {
        this.citaRepository = citaRepository;
        this.restClient = RestClient.builder().baseUrl(clientesServiceUrl).build();
    }

    public record MascotaResumen(Long id, Long duenoId, String nombre, Boolean activo) {}

    public record EstadoRequest(String estado) {}

    public Cita crear(Cita cita) {
        if (cita.getFechaHora().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede agendar una cita en el pasado");
        }

        MascotaResumen mascota;
        try {
            mascota = restClient.get()
                    .uri("/api/mascotas/{id}", cita.getMascotaId())
                    .retrieve()
                    .body(MascotaResumen.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La mascota indicada no existe");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo validar la mascota con clientes-mascotas-service");
        }

        if (mascota == null || !Boolean.TRUE.equals(mascota.activo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La mascota no está activa");
        }

        if (citaRepository.existsByFechaHoraAndEstadoNot(cita.getFechaHora(), "CANCELADA")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cita activa en ese horario");
        }

        cita.setDuenoId(mascota.duenoId());
        cita.setEstado("PENDIENTE");
        return citaRepository.save(cita);
    }

    public List<Cita> listar(String estado) {
        if (estado != null && !estado.isBlank()) {
            return citaRepository.findByEstado(estado.toUpperCase());
        }
        return citaRepository.findAll();
    }

    public Cita obtenerPorId(Long id) {
        return citaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada"));
    }

    public Cita actualizarEstado(Long id, String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar el estado de la cita");
        }
        Cita cita = obtenerPorId(id);
        String estadoNormalizado = nuevoEstado.trim().toUpperCase();
        List<String> permitidos = List.of("PENDIENTE", "CONFIRMADA", "ATENDIDA", "CANCELADA");
        if (!permitidos.contains(estadoNormalizado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de cita no válido");
        }
        cita.setEstado(estadoNormalizado);
        return citaRepository.save(cita);
    }

    public void eliminar(Long id) {
        Cita cita = obtenerPorId(id);
        citaRepository.delete(cita);
    }
}
