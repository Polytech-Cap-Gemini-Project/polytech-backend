package com.polytech.polytech.mapper;

import com.polytech.polytech.dto.CoordonneesDTO;
import com.polytech.polytech.entity.Coordonnees;

public class CoordonneesMapper {

    public static CoordonneesDTO mapToDTO(Coordonnees c) {
        if (c==null ||  c.getId()==null ||  c.getGeolocalisation()==null) {return null;}
        return new CoordonneesDTO(c.getId(), c.getGeolocalisation());
    }

    public static Coordonnees mapToEntity(CoordonneesDTO dto) {
        return new Coordonnees(dto.id(), dto.geolocalisation());
    }
}