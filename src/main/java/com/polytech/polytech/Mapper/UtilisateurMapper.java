package com.polytech.polytech.Mapper;

import com.polytech.polytech.dto.UtilisateurDTO;
import com.polytech.polytech.entity.Utilisateur;

public class UtilisateurMapper {

    public static UtilisateurDTO mapToDTO(Utilisateur u) {
        return new UtilisateurDTO(u.getId(), u.getNom(), u.getPrenom(), u.getEmail());
    }

    public static  Utilisateur mapToEntity(UtilisateurDTO dto) {
        return new Utilisateur(dto.id(), dto.nom(), dto.prenom(), dto.email());
    }
}
