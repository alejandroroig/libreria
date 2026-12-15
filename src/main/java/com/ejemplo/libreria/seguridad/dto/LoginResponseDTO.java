package com.ejemplo.libreria.seguridad.dto;

public record LoginResponseDTO(
        String accessToken, String tokenType, long expiresInSeconds
) {}
