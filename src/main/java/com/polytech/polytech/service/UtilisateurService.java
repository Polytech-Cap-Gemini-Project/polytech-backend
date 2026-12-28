package com.polytech.polytech.service;

import com.polytech.polytech.dto.UtilisateurDTO;
import com.polytech.polytech.entity.Utilisateur;
import com.polytech.polytech.exception.BadRequestException;
import com.polytech.polytech.exception.NotFoundException;
import com.polytech.polytech.mapper.UtilisateurMapper;
import com.polytech.polytech.repository.ReservationRepository;
import com.polytech.polytech.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final ReservationRepository reservationRepository;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder, ReservationRepository reservationRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.reservationRepository = reservationRepository;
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
    public UtilisateurDTO create(UtilisateurDTO utilisateurDTO) {
        if (utilisateurDTO == null || utilisateurDTO.email() == null || utilisateurDTO.email().isBlank()) {
            throw new BadRequestException("L'email est obligatoire.");
        }
        if (utilisateurRepository.existsByEmail(utilisateurDTO.email())) {
            throw new BadRequestException("Cet email est déjà utilisé.");
        }
        if (utilisateurDTO.username() == null || utilisateurDTO.username().isBlank() ||
                utilisateurDTO.password() == null || utilisateurDTO.password().isBlank()) {
            throw new BadRequestException("Le username et le mot de passe sont obligatoires.");
        }
        if (utilisateurRepository.existsByUsername(utilisateurDTO.username())) {
            throw new BadRequestException("Ce username est déjà utilisé.");
        }
        Utilisateur utilisateur = UtilisateurMapper.mapToEntity(utilisateurDTO);
        utilisateur.setId(null);
        utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));
        Utilisateur saved = utilisateurRepository.save(utilisateur);
        return UtilisateurMapper.mapToDTO(saved);
    }

    @Transactional
    public UtilisateurDTO update(Long id, UtilisateurDTO details) {
        if (details == null || details.email() == null || details.email().isBlank()) {
            throw new BadRequestException("L'email est obligatoire.");
        }
        Utilisateur existing = getEntityById(id);

        if (!existing.getEmail().equals(details.email())
                && utilisateurRepository.existsByEmail(details.email())) {
            throw new BadRequestException("Cet email est déjà utilisé par un autre compte.");
        }
        if (details.username() != null && !details.username().isBlank()) {
            if (!existing.getUsername().equals(details.username()) && utilisateurRepository.existsByUsername(details.username())) {
                throw new BadRequestException("Ce username est déjà utilisé par un autre compte.");
            }
            existing.setUsername(details.username());
        }
        if (details.password() != null && !details.password().isBlank()) {
            existing.setPassword(passwordEncoder.encode(details.password()));
        }

        existing.setNom(details.nom());
        existing.setPrenom(details.prenom());
        existing.setEmail(details.email());
        Utilisateur updated = utilisateurRepository.save(existing);
        return UtilisateurMapper.mapToDTO(updated);
    }

    @Transactional
    public void delete(Long id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new NotFoundException("Utilisateur introuvable avec l'id : " + id);
        }
        if (reservationRepository.existsByUtilisateurIdAndDateFinAfter(id, LocalDateTime.now())) {
            throw new BadRequestException("Impossible de supprimer cet utilisateur : il possède des réservations en cours ou futures.");
        }
        utilisateurRepository.deleteById(id);
    }

    public UtilisateurDTO login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BadRequestException("Identifiants manquants.");
        }
        Utilisateur user = utilisateurRepository.findByUsername(username).orElseThrow(() -> new BadRequestException("Identifiants incorrects."));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadRequestException("Identifiants incorrects.");
        }
        return UtilisateurMapper.mapToDTO(user);
    }
}