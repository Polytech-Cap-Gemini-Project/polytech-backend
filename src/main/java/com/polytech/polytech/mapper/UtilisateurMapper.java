package com.polytech.polytech.mapper;

import com.polytech.polytech.dto.UtilisateurDTO;
import com.polytech.polytech.entity.Utilisateur;

public class UtilisateurMapper {

    public static UtilisateurDTO mapToDTO(Utilisateur u) {
        if (u==null ||  u.getId()==null ||  u.getNom()==null ||  u.getPrenom()==null ||  u.getEmail()==null) {return null;}
        return new UtilisateurDTO(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(), u.getUsername(), null);
    }

    public static  Utilisateur mapToEntity(UtilisateurDTO dto) {
        return new Utilisateur(dto.id(), dto.nom(), dto.prenom(), dto.email(), dto.username(), dto.password());
    }
}
