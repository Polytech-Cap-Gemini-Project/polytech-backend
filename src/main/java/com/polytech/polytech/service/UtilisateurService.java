package com.polytech.polytech.service;

import com.polytech.polytech.entity.Terrain;
import com.polytech.polytech.entity.Utilisateur;
import com.polytech.polytech.exception.BadRequestException;
import com.polytech.polytech.exception.NotFoundException;
import com.polytech.polytech.repository.TerrainRepository;
import com.polytech.polytech.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final TerrainRepository terrainRepository;

    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              TerrainRepository terrainRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.terrainRepository = terrainRepository;
    }

    public List<Utilisateur> getAll() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur getById(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable avec l'id : " + id));
    }

    public Utilisateur create(Utilisateur utilisateur) {
        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new BadRequestException("Cet email est déjà utilisé.");
        }
        utilisateur.setId(null);
        return utilisateurRepository.save(utilisateur);
    }
}