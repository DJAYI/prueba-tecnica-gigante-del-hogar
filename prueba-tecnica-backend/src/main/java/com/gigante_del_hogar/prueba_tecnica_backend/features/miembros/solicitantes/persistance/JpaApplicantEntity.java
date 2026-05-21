package com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.solicitantes.persistance;

import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance.JpaUserEntity;
import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
@Builder

@Entity
@Table(name = "applicants")
public class JpaApplicantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    JpaUserEntity user;
}
