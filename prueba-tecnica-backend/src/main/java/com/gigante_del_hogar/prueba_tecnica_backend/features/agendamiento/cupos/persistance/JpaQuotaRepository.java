package com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.cupos.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaQuotaRepository extends JpaRepository<JpaQuotaEntity, Long> {
    List<JpaQuotaEntity> findByAppointment_IdAndApplicant_Id(Long appointmentId, Long applicantId);

    boolean existsByAppointment_IdAndApplicant_Id(Long appointmentId, Long applicantId);
}
