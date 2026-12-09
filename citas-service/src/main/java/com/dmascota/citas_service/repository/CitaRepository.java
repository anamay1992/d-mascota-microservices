package com.dmascota.citas_service.repository;

import com.dmascota.citas_service.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findByEstado(String estado);
    boolean existsByFechaHoraAndEstadoNot(LocalDateTime fechaHora, String estado);
}
