package com.polytech.polytech.dto;

public record UtilisateurDTO(
        Long id,
        String nom,
        String prenom,
        String email,
        String username,
        String password
) {}