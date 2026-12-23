package com.polytech.polytech.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "terrain")
public class Terrain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false)
    private Integer quantite;

    @Column(length = 200)
    private String description;

    @OneToOne(mappedBy = "terrain", cascade = CascadeType.ALL)
    private Coordonnees coordonnees;

    @OneToMany(mappedBy = "terrain", cascade = CascadeType.ALL)
    private List<Reservation> reservations;

    public Terrain() {}

    public Terrain(Long id, String nom, Integer quantite, String description, Coordonnees coordonnees) {
        this.id = id;
        this.nom = nom;
        this.quantite = quantite;
        this.description = description;
        this.coordonnees = coordonnees;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }

    public void setNom(String nom) { this.nom = nom; }

    public Integer getQuantite() { return quantite; }

    public void setQuantite(Integer quantite) { this.quantite = quantite; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public Coordonnees getCoordonnees() { return coordonnees; }

    public void setCoordonnees(Coordonnees coordonnees) {
        this.coordonnees = coordonnees;
        if (coordonnees != null) {
            coordonnees.setTerrain(this);
        }
    }

    public List<Reservation> getReservations() { return reservations; }
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }
}