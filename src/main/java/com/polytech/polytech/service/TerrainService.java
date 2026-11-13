package com.polytech.polytech.service;

import com.polytech.polytech.entity.Terrain;
import com.polytech.polytech.exception.NotFoundException;
import com.polytech.polytech.repository.TerrainRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TerrainService {

    private final TerrainRepository terrainRepository;

    public TerrainService(TerrainRepository terrainRepository) {
        this.terrainRepository = terrainRepository;
    }

    public List<Terrain> getAll() {
        return terrainRepository.findAll();
    }

    public Terrain getById(Long id) {
        return terrainRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Terrain introuvable avec l'id : " + id));
    }

    public Terrain create(Terrain terrain) {
        terrain.setId(null);
        return terrainRepository.save(terrain);
    }

    public Terrain update(Long id, Terrain terrainDetails) {
        Terrain existing = getById(id);
        existing.setNom(terrainDetails.getNom());
        existing.setCapacite(terrainDetails.getCapacite());
        existing.setCoordonnees(terrainDetails.getCoordonnees());
        return terrainRepository.save(existing);
    }

    public void delete(Long id) {
        if (!terrainRepository.existsById(id)) {
            throw new NotFoundException("Terrain introuvable avec l'id : " + id);
        }
        terrainRepository.deleteById(id);
    }
}