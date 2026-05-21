package com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance.repository;

import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance.JpaRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaRoleRepository extends JpaRepository<JpaRoleEntity, Long> {
    Optional<JpaRoleEntity> findByName(String name);
}
