package com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.security;

import com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.persistance.repository.JpaUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {
    private final JpaUserRepository repository;

    public CustomUserDetailsService(JpaUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        return repository.findByUsername(username)
                .map(e -> new User(
                        e.getUsername(),
                        e.getPasswordHashed(),
                        e.getRoles().stream()
                                .map(r -> new SimpleGrantedAuthority(
                                        "ROLE_" + r.getName().toUpperCase()
                                ))
                                .collect(Collectors.toSet())
                ))
                .orElseThrow(() ->
                        new UsernameNotFoundException("Usuario no encontrado"));
    }
}
