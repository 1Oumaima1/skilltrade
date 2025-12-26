package com.skill.SkillTrade.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skill.SkillTrade.entities.Skill;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByProviderId(Long providerId);
    List<Skill> findByCategory(String category);
}