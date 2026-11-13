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

    public Utilisateur update(Long id, Utilisateur details) {
        Utilisateur existing = getById(id);
        existing.setNom(details.getNom());
        existing.setPrenom(details.getPrenom());
        existing.setEmail(details.getEmail());
        return utilisateurRepository.save(existing);
    }

    public void delete(Long id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new NotFoundException("Utilisateur introuvable avec l'id : " + id);
        }
        utilisateurRepository.deleteById(id);
    }

    public Utilisateur reserverTerrain(Long utilisateurId, Long terrainId) {
        Utilisateur utilisateur = getById(utilisateurId);
        Terrain terrain = terrainRepository.findById(terrainId)
                .orElseThrow(() -> new NotFoundException("Terrain introuvable avec l'id : " + terrainId));

        if (utilisateur.getTerrainList().contains(terrain)) {
            throw new BadRequestException("L'utilisateur a déjà réservé ce terrain.");
        }

        if (terrain.getCapacite() != null && terrain.getUtilisateurList().size() >= terrain.getCapacite()) {
            throw new BadRequestException("Ce terrain a atteint sa capacité maximale.");
        }

        utilisateur.getTerrainList().add(terrain);
        return utilisateurRepository.save(utilisateur);
    }

    public Utilisateur annulerReservation(Long utilisateurId, Long terrainId) {
        Utilisateur utilisateur = getById(utilisateurId);
        Terrain terrain = terrainRepository.findById(terrainId)
                .orElseThrow(() -> new NotFoundException("Terrain introuvable avec l'id : " + terrainId));

        if (!utilisateur.getTerrainList().remove(terrain)) {
            throw new BadRequestException("Aucune réservation trouvée pour ce terrain et cet utilisateur.");
        }

        return utilisateurRepository.save(utilisateur);
    }
}