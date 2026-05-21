package com.gigante_del_hogar.prueba_tecnica_backend.features.agendamiento.citas.dtos;

public record AppointmentDto(
        Long id,
        String description,
        Integer totalQuotas,
        Integer availableQuotas
) {}
