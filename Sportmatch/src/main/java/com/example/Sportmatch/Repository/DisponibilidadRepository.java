package com.example.Sportmatch.Repository;

import com.example.Sportmatch.Entity.DisponibilidadEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisponibilidadRepository extends JpaRepository<DisponibilidadEntity, Long> {

    @Query(value = "SELECT * FROM public.disponibilidad WHERE usuario_id = :jugadorId ORDER BY disponibilidad_id ASC", nativeQuery = true)
    List<DisponibilidadEntity> listar_por_jugador(@Param("jugadorId") Long jugadorId);
}
