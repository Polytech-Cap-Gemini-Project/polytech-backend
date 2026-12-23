package com.polytech.polytech.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "coordonnees")
public class Coordonnees {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String latitude;

    @Column(nullable = false, length = 100)
    private String longitude;

    @OneToOne
    @JoinColumn(name = "terrain_id", nullable = false)
    private Terrain terrain;

    public Coordonnees() {}

    public Coordonnees(Long id, String latitude, String longitude, Terrain terrain) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.terrain = terrain;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getLatitude() { return latitude; }

    public void setLatitude(String latitude) { this.latitude = latitude; }

    public String getLongitude() { return longitude; }

    public void setLongitude(String longitude) { this.longitude = longitude; }

    public Terrain getTerrain() { return terrain; }

    public void setTerrain(Terrain terrain) { this.terrain = terrain; }
}