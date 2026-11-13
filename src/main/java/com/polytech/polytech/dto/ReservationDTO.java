package com.polytech.polytech.dto;

import com.polytech.polytech.entity.Terrain;
import com.polytech.polytech.entity.Utilisateur;
import jakarta.persistence.*;

public record ReservationDTO (
        Long Id,
        Utilisateur utilisateur,
        Terrain terrain
)
{}

