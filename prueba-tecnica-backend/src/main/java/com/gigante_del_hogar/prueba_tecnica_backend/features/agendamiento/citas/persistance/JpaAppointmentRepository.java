package com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaAppointmentRepository extends JpaRepository<JpaAppointmentEntity, Long> {

    List<JpaAppointmentEntity> findByLender_Id(Long lenderId);
}
