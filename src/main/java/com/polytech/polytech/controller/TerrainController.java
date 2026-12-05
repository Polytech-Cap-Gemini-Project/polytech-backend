package com.polytech.polytech.controller;

import com.polytech.polytech.dto.TerrainDTO;
import com.polytech.polytech.service.TerrainService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/terrains")
public class TerrainController {
    private final TerrainService terrainService;

    public TerrainController(TerrainService terrainService) {
        this.terrainService = terrainService;
    }

    @GetMapping
    public ResponseEntity<List<TerrainDTO>> getAllTerrains() {
        return ResponseEntity.ok(terrainService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TerrainDTO> getTerrain(@PathVariable Long id) {
        return ResponseEntity.ok(terrainService.getById(id));
    }

    @PostMapping
    public ResponseEntity<TerrainDTO> createTerrain(@RequestBody TerrainDTO terrainDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(terrainService.create(terrainDTO)); //PErmet de renvoyer HTTP : 201 Created
    }
    @PutMapping("/{id}")
    public ResponseEntity<TerrainDTO> updateTerrain(@PathVariable Long id, @RequestBody TerrainDTO terrainDTO) {
        return ResponseEntity.ok(terrainService.update(id, terrainDTO));

    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTerrain(@PathVariable Long id) {
        terrainService.delete(id);
        return ResponseEntity.noContent().build(); //Permet de renvoyer HTTP : 204 No Content
    }
}
