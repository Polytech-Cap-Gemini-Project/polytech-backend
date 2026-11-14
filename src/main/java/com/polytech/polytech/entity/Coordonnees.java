package com.polytech.polytech.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "coordonnees")
public class Coordonnees {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String geolocalisation;

    public Coordonnees() {}

    public Coordonnees(Long id, String geolocalisation) {
        this.id = id;
        this.geolocalisation = geolocalisation;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGeolocalisation() {
        return geolocalisation;
    }

    public void setGeolocalisation(String geolocalisation) {
        this.geolocalisation = geolocalisation;
    }
}