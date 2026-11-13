package com.polytech.polytech.dto;

public record TerrainDTO(
        Long id,
        Long capacite,
        String nom,
        CoordonneesDTO coordonnees
) {}