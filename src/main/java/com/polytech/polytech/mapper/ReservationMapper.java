package com.polytech.polytech.mapper;


import com.polytech.polytech.dto.ReservationDTO;
import com.polytech.polytech.entity.Reservation;



public class ReservationMapper {

    public static ReservationDTO mapToDTO(Reservation r) {
        if (r == null || r.getId() == null || r.getUtilisateur() == null || r.getTerrain() == null) {
            return null;
        }
        return new ReservationDTO(r.getId(), r.getUtilisateur().getId(), r.getTerrain().getId(), r.getReservation(), r.getDateDebut(), r.getDateFin());
    }
}