package com.polytech.polytech.service;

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

    public List<Reservation> getAll() {
        return reservationRepository.findAll();
    }

    public Reservation getById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Réservation introuvable avec l'id : " + id));
    }

    public List<Reservation> getByUtilisateurId(Long utilisateurId) {
        utilisateurService.getById(utilisateurId); // Vérifie que l'utilisateur existe
        return reservationRepository.findByUtilisateurId(utilisateurId);
    }

    public List<Reservation> getByTerrainId(Long terrainId) {
        terrainService.getById(terrainId); // Vérifie que le terrain existe
        return reservationRepository.findByTerrainId(terrainId);
    }

    @Transactional
    public Reservation reserverTerrain(Long utilisateurId, Long terrainId) {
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

        return reservationRepository.save(reservation);
    }

    @Transactional
    public void annulerReservation(Long utilisateurId, Long terrainId) {
        Reservation reservation = reservationRepository.findByUtilisateurIdAndTerrainId(utilisateurId, terrainId)
                .orElseThrow(() -> new BadRequestException("Aucune réservation trouvée pour ce terrain et cet utilisateur."));

        reservationRepository.delete(reservation);
    }
}