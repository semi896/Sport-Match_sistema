package com.example.Sportmatch.Repository;

import com.example.Sportmatch.Entity.ReporteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReporteRepository extends JpaRepository<ReporteEntity, Long> {

    @Query(value = "SELECT * FROM public.reporte WHERE usuario_id = :usuarioId ORDER BY fecha DESC", nativeQuery = true)
    List<ReporteEntity> listar_por_usuario(@Param("usuarioId") Long usuarioId);
}
