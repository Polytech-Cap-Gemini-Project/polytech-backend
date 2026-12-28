package com.polytech.polytech.repository;

import com.polytech.polytech.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    @Query("""
    SELECT COALESCE(SUM(r.reservation), 0)
    FROM Reservation r
    WHERE r.terrain.id = :terrainId
      AND (:excludeId IS NULL OR r.id <> :excludeId)
      AND r.dateDebut < :dateFin
      AND r.dateFin > :dateDebut
""")
    int sumQuantiteReserveeSurCreneau(
            @Param("terrainId") Long terrainId,
            @Param("dateDebut") LocalDateTime dateDebut,
            @Param("dateFin") LocalDateTime dateFin,
            @Param("excludeId") Long excludeId
    );

    @Query("""
    SELECT COUNT(r) > 0
    FROM Reservation r
    WHERE r.utilisateur.id = :utilisateurId
      AND r.terrain.id = :terrainId
      AND (:excludeId IS NULL OR r.id <> :excludeId)
      AND r.dateDebut < :dateFin
      AND r.dateFin > :dateDebut
""")
    boolean existsChevauchementUtilisateur(
            @Param("utilisateurId") Long utilisateurId,
            @Param("terrainId") Long terrainId,
            @Param("dateDebut") LocalDateTime dateDebut,
            @Param("dateFin") LocalDateTime dateFin,
            @Param("excludeId") Long excludeId
    );

    boolean existsByTerrainIdAndDateFinAfter(Long terrainId, LocalDateTime date);
    boolean existsByUtilisateurIdAndDateFinAfter(Long utilisateurId, LocalDateTime date);
    Optional<Reservation> findByUtilisateurIdAndTerrainId(Long utilisateurId, Long terrainId);
    List<Reservation> findByUtilisateurId(Long utilisateurId);
    List<Reservation> findByTerrainId(Long terrainId);
}