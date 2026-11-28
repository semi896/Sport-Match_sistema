package com.example.Sportmatch.Repository;

import com.example.Sportmatch.Entity.OrganizadorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrganizadorRepository extends JpaRepository<OrganizadorEntity, Long> {
}
