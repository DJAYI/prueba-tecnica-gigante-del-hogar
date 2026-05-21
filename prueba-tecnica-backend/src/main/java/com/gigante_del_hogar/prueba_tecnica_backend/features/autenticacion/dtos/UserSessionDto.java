package com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.dtos;

import java.util.Set;
import java.util.UUID;

public record UserSessionDto(UUID userId, String username, Set<String> roles) {
}
