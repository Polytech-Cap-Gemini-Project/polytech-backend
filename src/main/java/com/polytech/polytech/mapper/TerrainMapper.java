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

        return new TerrainDTO(t.getId(), t.getNom(), t.getQuantite(), t.getDescription(), coordonnees);
    }

    public static Terrain mapToEntity(TerrainDTO dto) {
        Coordonnees coordonnees;
        if (dto.coordonnees() != null) {
            coordonnees = CoordonneesMapper.mapToEntity(dto.coordonnees());
        } else {
            coordonnees = null;
        }

        Terrain terrain = new Terrain(dto.id(), dto.nom(), dto.quantite(), dto.description(), null);
        if (coordonnees != null) {
            terrain.setCoordonnees(coordonnees);
        }
        return terrain;
    }
}