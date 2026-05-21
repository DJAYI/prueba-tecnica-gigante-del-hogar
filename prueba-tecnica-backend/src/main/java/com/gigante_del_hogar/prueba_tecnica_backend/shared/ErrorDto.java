package com.gigante_del_hogar.prueba_tecnica_backend.shared;

public record ErrorDto(
        String path,
        String message,
        int code,
        String error
) {}
