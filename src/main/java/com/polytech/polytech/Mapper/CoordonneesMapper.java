package com.polytech.polytech.Mapper;

import com.polytech.polytech.dto.CoordonneesDTO;
import com.polytech.polytech.entity.Coordonnees;

public class CoordonneesMapper {

    public static CoordonneesDTO mapToDTO(Coordonnees c) {
        return new CoordonneesDTO(c.getId(), c.getGeolocalisation());
    }

    public static Coordonnees mapToEntity(CoordonneesDTO dto) {
        return new Coordonnees(dto.id(), dto.geolocalisation());
    }
}