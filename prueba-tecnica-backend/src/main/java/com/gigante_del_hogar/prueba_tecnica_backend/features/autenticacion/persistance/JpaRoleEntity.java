package com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance;

import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
@Builder

@Entity
@Table(name = "roles")
public class JpaRoleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;
}
