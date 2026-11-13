package com.polytech.polytech.dto;

import com.polytech.polytech.entity.Terrain;

import java.util.List;

public record UtilisateurDTO(
        Long id,
        String nom,
        String prenom,
        String email,
        List<TerrainDTO> terrainList
) {}

