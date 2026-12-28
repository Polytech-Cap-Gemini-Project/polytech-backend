package com.polytech.polytech.service;

import com.polytech.polytech.mapper.ReservationMapper;
import com.polytech.polytech.dto.ReservationDTO;
import com.polytech.polytech.entity.Reservation;
import com.polytech.polytech.entity.Terrain;
import com.polytech.polytech.entity.Utilisateur;
import com.polytech.polytech.exception.BadRequestException;
import com.polytech.polytech.exception.NotFoundException;
import com.polytech.polytech.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final UtilisateurService utilisateurService;
    private final TerrainService terrainService;

    public ReservationService(ReservationRepository reservationRepository, UtilisateurService utilisateurService, TerrainService terrainService) {
        this.reservationRepository = reservationRepository;
        this.utilisateurService = utilisateurService;
        this.terrainService = terrainService;
    }

    public List<ReservationDTO> getAll() {
        return reservationRepository.findAll().stream().map(ReservationMapper::mapToDTO).toList();
    }

    public ReservationDTO getById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Réservation introuvable avec l'id : " + id));
        return ReservationMapper.mapToDTO(reservation);
    }

    public List<ReservationDTO> getByUtilisateurId(Long utilisateurId) {
        utilisateurService.getById(utilisateurId); // Vérifie que l'utilisateur existe
        return reservationRepository.findByUtilisateurId(utilisateurId).stream().map(ReservationMapper::mapToDTO).toList();
    }

    public List<ReservationDTO> getByTerrainId(Long terrainId) {
        terrainService.getById(terrainId); // Vérifie que le terrain existe
        return reservationRepository.findByTerrainId(terrainId).stream().map(ReservationMapper::mapToDTO).toList();
    }

    @Transactional
    public ReservationDTO reserverTerrain(ReservationDTO dto) {
        if (dto == null || dto.utilisateurId() == null || dto.terrainId() == null || dto.reservation() == null || dto.dateDebut() == null || dto.dateFin() == null) {
            throw new BadRequestException("Tous les champs de réservation sont obligatoires.");
        }

        Utilisateur utilisateur = utilisateurService.getEntityById(dto.utilisateurId());
        Terrain terrain = terrainService.getEntityById(dto.terrainId());

        validerReservation(dto, terrain, null);

        Reservation reservation = new Reservation();
        reservation.setUtilisateur(utilisateur);
        reservation.setTerrain(terrain);
        reservation.setReservation(dto.reservation());
        reservation.setDateDebut(dto.dateDebut());
        reservation.setDateFin(dto.dateFin());

        Reservation saved = reservationRepository.save(reservation);
        return ReservationMapper.mapToDTO(saved);
    }

    @Transactional
    public ReservationDTO update(Long id, ReservationDTO dto) {
        if (dto == null || dto.utilisateurId() == null || dto.terrainId() == null || dto.reservation() == null || dto.dateDebut() == null || dto.dateFin() == null) {
            throw new BadRequestException("Il manque des entrées obligatoires.");
        }

        Reservation existing = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Réservation introuvable avec l'id : " + id));

        Utilisateur utilisateur = utilisateurService.getEntityById(dto.utilisateurId());
        Terrain terrain = terrainService.getEntityById(dto.terrainId());

        validerReservation(dto, terrain, id);

        existing.setUtilisateur(utilisateur);
        existing.setTerrain(terrain);
        existing.setReservation(dto.reservation());
        existing.setDateDebut(dto.dateDebut());
        existing.setDateFin(dto.dateFin());

        return ReservationMapper.mapToDTO(reservationRepository.save(existing));
    }

    @Transactional
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new NotFoundException("Réservation introuvable avec l'id : " + id);
        }
        reservationRepository.deleteById(id);
    }

    private void validerReservation(ReservationDTO dto, Terrain terrain, Long excludeId) {
        if (dto == null || dto.utilisateurId() == null || dto.terrainId() == null
                || dto.reservation() == null || dto.dateDebut() == null || dto.dateFin() == null) {
            throw new BadRequestException("Tous les champs de la réservation sont obligatoires.");
        }

        if (dto.reservation() < 1) {
            throw new BadRequestException("La quantité réservée doit être au moins de 1.");
        }

        if (!dto.dateDebut().isBefore(dto.dateFin())) {
            throw new BadRequestException("La date de début doit être strictement antérieure à la date de fin.");
        }

        if (dto.dateDebut().isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new BadRequestException("Impossible de réserver sur une date passée.");
        }

        if (terrain.getQuantite() == null || dto.reservation() > terrain.getQuantite()) {
            throw new BadRequestException(
                    "Quantité demandée (" + dto.reservation() + ") supérieure au stock du terrain (" + terrain.getQuantite() + ")."
            );
        }

        boolean dejaReserveParUser = reservationRepository.existsChevauchementUtilisateur(
                dto.utilisateurId(), dto.terrainId(), dto.dateDebut(), dto.dateFin(), excludeId
        );
        if (dejaReserveParUser) {
            throw new BadRequestException("Vous avez déjà une réservation sur ce terrain pour ce créneau.");
        }

        int dejaReserve = reservationRepository.sumQuantiteReserveeSurCreneau(
                dto.terrainId(), dto.dateDebut(), dto.dateFin(), excludeId
        );
        if (dejaReserve + dto.reservation() > terrain.getQuantite()) {
            int restant = Math.max(0, terrain.getQuantite() - dejaReserve);
            throw new BadRequestException(
                    "Plus assez de terrains disponibles sur ce créneau (disponibles : " + restant + ")."
            );
        }
    }
}