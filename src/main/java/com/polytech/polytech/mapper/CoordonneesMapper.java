package com.polytech.polytech.mapper;

import com.polytech.polytech.dto.CoordonneesDTO;
import com.polytech.polytech.entity.Coordonnees;

public class CoordonneesMapper {

    public static CoordonneesDTO mapToDTO(Coordonnees c) {
        if (c==null ||  c.getId()==null ||  c.getLatitude() == null || c.getLongitude() == null) {return null;}
        return new CoordonneesDTO(c.getId(), c.getLatitude(), c.getLongitude());
    }

    public static Coordonnees mapToEntity(CoordonneesDTO dto) {
        return new Coordonnees(dto.id(), dto.latitude(), dto.longitude(), null);
    }
}