package com.dmascota.clientes_mascotas_service.repository;

import com.dmascota.clientes_mascotas_service.model.Dueno;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DuenoRepository extends JpaRepository<Dueno, Long> {
    List<Dueno> findByActivoTrue();
    boolean existsByDni(String dni);
    boolean existsByEmail(String email);
}
