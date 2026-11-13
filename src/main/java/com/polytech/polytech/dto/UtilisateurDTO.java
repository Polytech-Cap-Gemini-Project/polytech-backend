package com.polytech.polytech.dto;

import jakarta.persistence.*;

import java.util.List;

public record UtilisateurDTO(
        Long id,
        String nom,
        String prenom,
        String email,
        List<ReservationDTO> reservations
) {}
