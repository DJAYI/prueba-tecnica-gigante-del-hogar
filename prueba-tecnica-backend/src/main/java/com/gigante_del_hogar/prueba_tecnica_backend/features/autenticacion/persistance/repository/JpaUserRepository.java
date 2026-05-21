package com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance.repository;

import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance.JpaUserEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaUserRepository extends JpaRepository<JpaUserEntity, UUID> {

    @EntityGraph(attributePaths = "roles")
    Optional<JpaUserEntity> findByUsername(String username);
}
