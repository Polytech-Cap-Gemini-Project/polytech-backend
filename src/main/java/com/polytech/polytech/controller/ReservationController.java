package com.polytech.polytech.controller;

import com.polytech.polytech.dto.ReservationDTO;
import com.polytech.polytech.exception.BadRequestException;
import com.polytech.polytech.service.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public ResponseEntity<List<ReservationDTO>> getAllReservations() {
        return ResponseEntity.ok(reservationService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationDTO> getReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getById(id));
    }

    @GetMapping("/utilisateur/{utilisateurId}")
    public ResponseEntity<List<ReservationDTO>> getReservationsByUtilisateur(@PathVariable Long utilisateurId) {
        return ResponseEntity.ok(reservationService.getByUtilisateurId(utilisateurId));
    }

    @PostMapping
    public ResponseEntity<ReservationDTO> createReservation(@RequestBody ReservationDTO reservationDTO) {
        if (reservationDTO == null) {
            throw new BadRequestException("Les données de réservation sont obligatoires.");
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.reserverTerrain(reservationDTO.utilisateurId(), reservationDTO.terrainId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationDTO> updateReservation(@PathVariable Long id, @RequestBody ReservationDTO reservationDTO) {
        return ResponseEntity.ok(reservationService.update(id, reservationDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        reservationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}