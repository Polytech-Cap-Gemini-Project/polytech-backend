package com.polytech.polytech.dto;

import java.time.LocalDateTime;

public record ReservationDTO(
        Long id,
        Long utilisateurId,
        Long terrainId,
        Integer reservation,
        LocalDateTime dateDebut,
        LocalDateTime dateFin
) {}