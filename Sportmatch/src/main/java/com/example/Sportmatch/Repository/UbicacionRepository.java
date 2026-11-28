package com.example.Sportmatch.Repository;

import com.example.Sportmatch.Entity.UbicacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UbicacionRepository extends JpaRepository<UbicacionEntity, Long> {

    @Query(value = "SELECT * FROM public.ubicacion ORDER BY distrito ASC, direccion ASC", nativeQuery = true)
    List<UbicacionEntity> listar_ubicaciones_ordenadas();
}
