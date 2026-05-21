package com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.subscripciones.persistance;

import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.persistance.JpaLenderEntity;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.solicitantes.persistance.JpaApplicantEntity;
import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
@Builder

@Entity
@Table(name = "subscriptions")
public class JpaSubscriptionsEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id", referencedColumnName = "id")
    private JpaLenderEntity lender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lender_id", referencedColumnName = "id")
    private JpaApplicantEntity applicant;
}
