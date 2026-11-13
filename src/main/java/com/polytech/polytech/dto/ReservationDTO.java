package com.polytech.polytech.dto;

public record ReservationDTO(
        Long id,
        Long utilisateurId,
        Long terrainId
) {}