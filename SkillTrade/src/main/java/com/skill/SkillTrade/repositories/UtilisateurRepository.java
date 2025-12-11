package com.skill.SkillTrade.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skill.SkillTrade.entities.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long>{
Utilisateur findByEmail(String email);
}
