package com.polytech.polytech.dto;

public record TerrainDTO(
        Long id,
        String nom,
        Integer quantite,
        String description,
        CoordonneesDTO coordonnees
) {}