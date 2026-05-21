package com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.dtos;

import java.util.Set;

public record RegisterUserDto(String username, String socialReason, String password, Set<String> roles) {
}
