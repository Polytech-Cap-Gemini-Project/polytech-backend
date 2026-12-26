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


        if (reservationRepository.existsByUtilisateurIdAndTerrainId(dto.utilisateurId(), dto.terrainId())) {
            throw new BadRequestException("L'utilisateur a déjà réservé ce terrain.");
        }

        long nbReservations = reservationRepository.countByTerrainId(dto.terrainId());
        if (terrain.getQuantite() != null && nbReservations >= terrain.getQuantite()) {
            throw new BadRequestException("Ce terrain a atteint sa capacité maximale.");
        }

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

        // Vérifier doublon uniquement si le couple (utilisateur, terrain) a changé
        boolean coupleModifie = !existing.getUtilisateur().getId().equals(dto.utilisateurId())
                || !existing.getTerrain().getId().equals(dto.terrainId());

        if (coupleModifie && reservationRepository.existsByUtilisateurIdAndTerrainId(dto.utilisateurId(), dto.terrainId())) {
            throw new BadRequestException("L'utilisateur a déjà réservé ce terrain.");
        }

        // Vérifier capacité uniquement si on change de terrain
        if (!existing.getTerrain().getId().equals(dto.terrainId())) {
            long nbReservations = reservationRepository.countByTerrainId(dto.terrainId());
            if (terrain.getQuantite() != null && nbReservations >= terrain.getQuantite()) {
                throw new BadRequestException("Ce terrain a atteint sa capacité maximale.");
            }
        }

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
}