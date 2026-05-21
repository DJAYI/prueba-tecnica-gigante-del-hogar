package com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.cupos.persistance;

import com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.persistance.JpaAppointmentEntity;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.solicitantes.persistance.JpaApplicantEntity;
import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
@Builder

@Entity
@Table(name = "quotas", uniqueConstraints = {
        @UniqueConstraint(
                columnNames = {"appointment_id", "applicant_id"}
        )
})
public class JpaQuotaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", referencedColumnName = "id")
    JpaAppointmentEntity appointment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id", referencedColumnName = "id")
    JpaApplicantEntity applicant;
}
