package com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.services;

import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.dtos.AuthenticationResponse;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.dtos.LoginUserDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.dtos.RegisterUserDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.dtos.UserSessionDto;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance.JpaRoleEntity;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance.JpaUserEntity;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance.repository.JpaRoleRepository;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance.repository.JpaUserRepository;
import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.security.JwtService;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.persistance.JpaLenderEntity;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.prestadores.persistance.JpaLenderRepository;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.solicitantes.persistance.JpaApplicantEntity;
import com.gigante_del_hogar.prueba_tecnica_backend.features.miembros.solicitantes.persistance.JpaApplicantRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.stream.Collectors;

@Service
public class AuthenticationService {
    private final JpaUserRepository userRepository;
    private final JpaRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JpaLenderRepository lenderRepository;
    private final JpaApplicantRepository applicantRepository;
    private final JwtService jwtService;


    public AuthenticationService(JpaUserRepository userRepository, JpaRoleRepository roleRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JpaLenderRepository lenderRepository, JpaApplicantRepository applicantRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.lenderRepository = lenderRepository;
        this.applicantRepository = applicantRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthenticationResponse login(LoginUserDto credentials) {
        var user = userRepository.findByUsername(credentials.username()).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        credentials.username(),
                        credentials.password()
                )
        );

        var session = new UserSessionDto(
                user.getId(),
                user.getUsername(),
                user.getRoles().stream().map(
                        JpaRoleEntity::getName
                ).collect(Collectors.toSet())
        );

        var token = jwtService.generateToken(user);

        return new AuthenticationResponse(session, token);
    }

    @Transactional
    public AuthenticationResponse register(RegisterUserDto register) {

        userRepository.findByUsername(register.username()).ifPresent(user -> {
            throw new RuntimeException("El usuario ya existe con este nombre de usuario");
        });

        var roles = register.roles().stream()
                .map(roleName ->
                        roleRepository.findByName(roleName)
                                .orElseThrow(() ->
                                        new RuntimeException("Rol no encontrado: " + roleName)
                                )
                )
                .collect(Collectors.toSet());

        var user = userRepository.save(
                JpaUserEntity.builder()
                        .username(register.username())
                        .socialReason(register.socialReason())
                        .passwordHashed(passwordEncoder.encode(register.password()))
                        .roles(roles)
                        .build()
        );

        assignMember(roles, user);

        var session = new UserSessionDto(
                user.getId(),
                user.getUsername(),
                user.getRoles().stream()
                        .map(JpaRoleEntity::getName)
                        .collect(Collectors.toSet())
        );

        var token = jwtService.generateToken(user);

        return new AuthenticationResponse(session, token);
    }

    @Transactional
    public UserSessionDto me() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        var user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return new UserSessionDto(
                user.getId(),
                user.getUsername(),
                user.getRoles().stream()
                        .map(JpaRoleEntity::getName)
                        .collect(Collectors.toSet())
        );
    }

    private void assignMember(Collection<JpaRoleEntity> roles, JpaUserEntity user) {
        boolean isLender = roles.stream()
                .anyMatch(role -> role.getName().equals("LENDER"));

        boolean isApplicant = roles.stream()
                .anyMatch(role -> role.getName().equals("APPLICANT"));

        if (isLender) {
            lenderRepository.save(
                    JpaLenderEntity.builder()
                            .user(user)
                            .build()
            );
        }

        if (isApplicant) {
            applicantRepository.save(
                    JpaApplicantEntity.builder()
                            .user(user)
                            .build()
            );
        }
    }
}
