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

    public ReservationService(ReservationRepository reservationRepository,
                              UtilisateurService utilisateurService,
                              TerrainService terrainService) {
        this.reservationRepository = reservationRepository;
        this.utilisateurService = utilisateurService;
        this.terrainService = terrainService;
    }

    public List<ReservationDTO> getAll() {
        return reservationRepository.findAll()
                .stream()
                .map(ReservationMapper::mapToDTO)
                .toList();
    }

    public ReservationDTO getById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Réservation introuvable avec l'id : " + id));
        return ReservationMapper.mapToDTO(reservation);
    }

    public List<ReservationDTO> getByUtilisateurId(Long utilisateurId) {
        utilisateurService.getById(utilisateurId); // Vérifie que l'utilisateur existe
        return reservationRepository.findByUtilisateurId(utilisateurId)
                .stream()
                .map(ReservationMapper::mapToDTO)
                .toList();
    }

    public List<ReservationDTO> getByTerrainId(Long terrainId) {
        terrainService.getById(terrainId); // Vérifie que le terrain existe
        return reservationRepository.findByTerrainId(terrainId)
                .stream()
                .map(ReservationMapper::mapToDTO)
                .toList();
    }

    @Transactional
    public ReservationDTO reserverTerrain(Long utilisateurId, Long terrainId) {
        // Note : assure-toi que utilisateurService.getById et terrainService.getById renvoient bien les Entités (ou garde une méthode interne qui renvoie l'entité)
        Utilisateur utilisateur = utilisateurService.getById(utilisateurId);
        Terrain terrain = terrainService.getById(terrainId);

        if (reservationRepository.existsByUtilisateurIdAndTerrainId(utilisateurId, terrainId)) {
            throw new BadRequestException("L'utilisateur a déjà réservé ce terrain.");
        }

        long nbReservations = reservationRepository.countByTerrainId(terrainId);
        if (terrain.getCapacite() != null && nbReservations >= terrain.getCapacite()) {
            throw new BadRequestException("Ce terrain a atteint sa capacité maximale.");
        }

        Reservation reservation = new Reservation();
        reservation.setUtilisateur(utilisateur);
        reservation.setTerrain(terrain);

        Reservation saved = reservationRepository.save(reservation);
        return ReservationMapper.mapToDTO(saved);
    }

    @Transactional
    public void annulerReservation(Long utilisateurId, Long terrainId) {
        Reservation reservation = reservationRepository.findByUtilisateurIdAndTerrainId(utilisateurId, terrainId)
                .orElseThrow(() -> new BadRequestException("Aucune réservation trouvée pour ce terrain et cet utilisateur."));

        reservationRepository.delete(reservation);
    }
}