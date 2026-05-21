package com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.persistance;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaLenderRepository extends JpaRepository<JpaLenderEntity, Long> {

    @EntityGraph(attributePaths = "user")
    List<JpaLenderEntity> findAll();

    Optional<JpaLenderEntity> findByUser_Id(UUID userId);

    Optional<JpaLenderEntity> findByUser_Username(String userUsername);
}
