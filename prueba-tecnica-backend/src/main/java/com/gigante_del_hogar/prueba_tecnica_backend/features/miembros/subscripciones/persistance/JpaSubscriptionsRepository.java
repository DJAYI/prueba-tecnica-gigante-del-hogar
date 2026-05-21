package com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.subscripciones.persistance;

import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.persistance.JpaLenderEntity;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.solicitantes.persistance.JpaApplicantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaSubscriptionsRepository extends JpaRepository<JpaSubscriptionsEntity, Long> {
    boolean existsByApplicantAndLender(JpaApplicantEntity applicant, JpaLenderEntity lender);

    List<JpaSubscriptionsEntity> findAllByApplicant_Id(Long applicantId);
}
