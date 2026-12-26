package com.polytech.polytech.service;

import com.polytech.polytech.dto.TerrainDTO;
import com.polytech.polytech.entity.Coordonnees;
import com.polytech.polytech.entity.Terrain;
import com.polytech.polytech.exception.BadRequestException;
import com.polytech.polytech.exception.NotFoundException;
import com.polytech.polytech.mapper.CoordonneesMapper;
import com.polytech.polytech.mapper.TerrainMapper;
import com.polytech.polytech.repository.TerrainRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TerrainService {

    private final TerrainRepository terrainRepository;

    public TerrainService(TerrainRepository terrainRepository) {
        this.terrainRepository = terrainRepository;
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
        Terrain terrain = TerrainMapper.mapToEntity(terrainDTO);
        terrain.setId(null);
        terrain.getCoordonnees().setId(null);
        Terrain saved = terrainRepository.save(terrain);
        return TerrainMapper.mapToDTO(saved);
    }

    @Transactional
    public TerrainDTO update(Long id, TerrainDTO terrainDetails) {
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
        terrainRepository.deleteById(id);
    }
}