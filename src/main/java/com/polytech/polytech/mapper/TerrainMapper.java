package com.polytech.polytech.mapper;

import com.polytech.polytech.dto.CoordonneesDTO;
import com.polytech.polytech.dto.TerrainDTO;
import com.polytech.polytech.entity.Coordonnees;
import com.polytech.polytech.entity.Terrain;

public class TerrainMapper {

    public static TerrainDTO mapToDTO(Terrain t) {
        CoordonneesDTO coordonnees;
        if (t.getCoordonnees() != null) {
            coordonnees = CoordonneesMapper.mapToDTO(t.getCoordonnees());
        } else {
            coordonnees = null;
        }

        return new TerrainDTO(t.getId(), t.getCapacite(), t.getNom(), coordonnees);
    }

    public static Terrain mapToEntity(TerrainDTO dto) {
        Coordonnees coordonnees;
        if (dto.coordonnees() != null) {
            coordonnees = CoordonneesMapper.mapToEntity(dto.coordonnees());
        } else {
            coordonnees = null;
        }
        return new Terrain(dto.id(), dto.capacite(), dto.nom(), coordonnees);
    }
}