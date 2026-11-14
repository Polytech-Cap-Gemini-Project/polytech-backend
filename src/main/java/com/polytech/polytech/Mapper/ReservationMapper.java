package com.polytech.polytech.Mapper;


import com.polytech.polytech.dto.ReservationDTO;
import com.polytech.polytech.entity.Reservation;



public class ReservationMapper {

    public static ReservationDTO mapToDTO(Reservation r) {
        return new ReservationDTO(r.getId(), r.getUtilisateur().getId(), r.getTerrain().getId());
    }
}