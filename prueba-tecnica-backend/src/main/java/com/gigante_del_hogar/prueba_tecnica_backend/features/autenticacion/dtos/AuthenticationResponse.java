package com.gigante_del_hogar.prueba_tecnica_backend.features.autenticacion.dtos;

public record AuthenticationResponse(
        UserSessionDto session,
        String token
) {}
