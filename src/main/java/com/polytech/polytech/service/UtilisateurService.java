package com.polytech.polytech.service;

import com.polytech.polytech.dto.UtilisateurDTO;
import com.polytech.polytech.entity.Utilisateur;
import com.polytech.polytech.exception.BadRequestException;
import com.polytech.polytech.exception.NotFoundException;
import com.polytech.polytech.mapper.UtilisateurMapper;
import com.polytech.polytech.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    public List<UtilisateurDTO> getAll() {
        return utilisateurRepository.findAll().stream().map(UtilisateurMapper::mapToDTO).toList();
    }

    public Utilisateur getEntityById(Long id) {
        return utilisateurRepository.findById(id).orElseThrow(() -> new NotFoundException("Utilisateur introuvable avec l'id : " + id));
    }

    public UtilisateurDTO getById(Long id) {
        return UtilisateurMapper.mapToDTO(getEntityById(id));
    }

    @Transactional
    public Utilisateur create(Utilisateur utilisateur) {
        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new BadRequestException("Cet email est déjà utilisé.");
        }
        utilisateur.setId(null);
        return utilisateurRepository.save(utilisateur);
    }

    @Transactional
    public Utilisateur update(Long id, Utilisateur details) {
        Utilisateur existing = getById(id);

        if (!existing.getEmail().equals(details.getEmail())
                && utilisateurRepository.existsByEmail(details.getEmail())) {
            throw new BadRequestException("Cet email est déjà utilisé par un autre compte.");
        }

        existing.setNom(details.getNom());
        existing.setPrenom(details.getPrenom());
        existing.setEmail(details.getEmail());
        return utilisateurRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new NotFoundException("Utilisateur introuvable avec l'id : " + id);
        }
        utilisateurRepository.deleteById(id);
    }
}