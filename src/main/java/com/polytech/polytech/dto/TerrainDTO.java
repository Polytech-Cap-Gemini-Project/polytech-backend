package com.polytech.polytech.dto;

import com.polytech.polytech.entity.Coordonnees;

import java.util.List;


public record TerrainDTO(
        Long id,
        Long capacite,
        String nom,
        Coordonnees cordonnees,
        List<ReservationDTO> reservations
) {}
