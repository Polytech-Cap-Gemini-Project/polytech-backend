package com.polytech.polytech.repository;

import com.polytech.polytech.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    java.util.Optional<Utilisateur> findByUsername(String username);
}