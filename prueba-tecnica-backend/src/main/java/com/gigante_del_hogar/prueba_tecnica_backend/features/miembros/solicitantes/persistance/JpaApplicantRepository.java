package com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.solicitantes.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaApplicantRepository extends JpaRepository<JpaApplicantEntity, Long> {
    Optional<JpaApplicantEntity> findByUser_Username(String userUsername);
}
