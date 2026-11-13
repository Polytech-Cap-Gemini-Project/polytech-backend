package com.polytech.polytech.repository;

import com.polytech.polytech.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsByUtilisateurIdAndTerrainId(Long utilisateurId, Long terrainId);
    long countByTerrainId(Long terrainId);
    Optional<Reservation> findByUtilisateurIdAndTerrainId(Long utilisateurId, Long terrainId);
    List<Reservation> findByUtilisateurId(Long utilisateurId);
    List<Reservation> findByTerrainId(Long terrainId);
}