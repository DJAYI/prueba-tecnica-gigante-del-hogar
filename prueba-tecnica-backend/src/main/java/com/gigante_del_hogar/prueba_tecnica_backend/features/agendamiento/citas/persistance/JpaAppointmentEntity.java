package com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.persistance;

import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.persistance.JpaLenderEntity;
import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
@Builder

@Entity
@Table(name = "appointments")
public class JpaAppointmentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;

    private Integer totalQuotas;

    private Integer availableQuotas;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lender_id", referencedColumnName = "id")
    private JpaLenderEntity lender;
}
