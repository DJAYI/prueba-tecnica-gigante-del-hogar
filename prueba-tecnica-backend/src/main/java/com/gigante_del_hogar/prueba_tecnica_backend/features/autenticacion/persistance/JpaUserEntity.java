package com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter

@Builder

@Entity
@Table(name = "users")
public class JpaUserEntity {

    @Id
    @UuidGenerator
    private UUID id;

    private String username;

    private String passwordHashed;

    private String socialReason;


    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "users_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<JpaRoleEntity> roles;
}
