package com.polytech.polytech.service;

import com.polytech.polytech.dto.TerrainDTO;
import com.polytech.polytech.entity.Coordonnees;
import com.polytech.polytech.entity.Terrain;
import com.polytech.polytech.exception.BadRequestException;
import com.polytech.polytech.exception.NotFoundException;
import com.polytech.polytech.mapper.CoordonneesMapper;
import com.polytech.polytech.mapper.TerrainMapper;
import com.polytech.polytech.repository.ReservationRepository;
import com.polytech.polytech.repository.TerrainRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TerrainService {

    private final TerrainRepository terrainRepository;
    private final ReservationRepository reservationRepository;

    public TerrainService(TerrainRepository terrainRepository, ReservationRepository reservationRepository) {
        this.terrainRepository = terrainRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<TerrainDTO> getAll() {
        return terrainRepository.findAll().stream().map(TerrainMapper::mapToDTO).toList();
    }

    Terrain getEntityById(Long id) {
        return terrainRepository.findById(id).orElseThrow(() -> new NotFoundException("Terrain introuvable avec l'id : " + id));
    }

    public TerrainDTO getById(Long id) {
        return TerrainMapper.mapToDTO(getEntityById(id));
    }

    @Transactional
    public TerrainDTO create(TerrainDTO terrainDTO) {
        if (terrainDTO == null || terrainDTO.coordonnees() == null) {
            throw new BadRequestException("Les coordonnées sont obligatoires pour créer un terrain.");
        }

        validerTerrain(terrainDTO);

        Terrain terrain = TerrainMapper.mapToEntity(terrainDTO);
        terrain.setId(null);
        terrain.getCoordonnees().setId(null);
        Terrain saved = terrainRepository.save(terrain);
        return TerrainMapper.mapToDTO(saved);
    }

    @Transactional
    public TerrainDTO update(Long id, TerrainDTO terrainDetails) {
        validerTerrain(terrainDetails);

        Terrain existing = getEntityById(id);
        existing.setNom(terrainDetails.nom());
        existing.setQuantite(terrainDetails.quantite());
        existing.setDescription(terrainDetails.description());
        if (terrainDetails.coordonnees() != null) {
            if (existing.getCoordonnees() != null) {
                existing.getCoordonnees().setLatitude(terrainDetails.coordonnees().latitude());
                existing.getCoordonnees().setLongitude(terrainDetails.coordonnees().longitude());
            } else {
                Coordonnees newCoords = CoordonneesMapper.mapToEntity(terrainDetails.coordonnees());
                newCoords.setId(null);
                existing.setCoordonnees(newCoords);
            }
        }
        Terrain updated = terrainRepository.save(existing);
        return TerrainMapper.mapToDTO(updated);
    }

    @Transactional
    public void delete(Long id) {
        if (!terrainRepository.existsById(id)) {
            throw new NotFoundException("Terrain introuvable avec l'id : " + id);
        }
        if (reservationRepository.existsByTerrainIdAndDateFinAfter(id, LocalDateTime.now())) {
            throw new BadRequestException("Impossible de supprimer ce terrain : il possède des réservations en cours ou futures.");
        }
        terrainRepository.deleteById(id);
    }

    private void validerTerrain(TerrainDTO dto) {
        if (dto == null) {
            throw new BadRequestException("Les données du terrain sont obligatoires.");
        }
        if (dto.quantite() == null || dto.quantite() < 1) {
            throw new BadRequestException("La quantité du terrain doit être au moins de 1.");
        }
        if (dto.coordonnees() != null) {
            try {
                double lat = Double.parseDouble(dto.coordonnees().latitude());
                double lon = Double.parseDouble(dto.coordonnees().longitude());
                if (lat < -90 || lat > 90) {
                    throw new BadRequestException("La latitude doit être comprise entre -90 et 90.");
                }
                if (lon < -180 || lon > 180) {
                    throw new BadRequestException("La longitude doit être comprise entre -180 et 180.");
                }
            } catch (NumberFormatException | NullPointerException e) {
                throw new BadRequestException("Les coordonnées GPS (latitude / longitude) doivent être des nombres valides.");
            }
        }
    }
}