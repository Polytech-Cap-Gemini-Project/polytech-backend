package com.polytech.polytech.service;

import com.polytech.polytech.dto.TerrainDTO;
import com.polytech.polytech.entity.Terrain;
import com.polytech.polytech.exception.BadRequestException;
import com.polytech.polytech.exception.NotFoundException;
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
    public Terrain update(Long id, Terrain terrainDetails) {
        Terrain existing = getById(id);
        existing.setNom(terrainDetails.getNom());
        existing.setCapacite(terrainDetails.getCapacite());

        if (terrainDetails.getCoordonnees() != null) {
            if (existing.getCoordonnees() != null) {
                existing.getCoordonnees().setGeolocalisation(
                        terrainDetails.getCoordonnees().getGeolocalisation()
                );
            } else {
                terrainDetails.getCoordonnees().setId(null);
                existing.setCoordonnees(terrainDetails.getCoordonnees());
            }
        }

        return terrainRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!terrainRepository.existsById(id)) {
            throw new NotFoundException("Terrain introuvable avec l'id : " + id);
        }
        terrainRepository.deleteById(id);
    }
}