package com.dmascota.clientes_mascotas_service.repository;

import com.dmascota.clientes_mascotas_service.model.Mascota;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {
    List<Mascota> findByDueno_IdAndActivoTrue(Long duenoId);
}
