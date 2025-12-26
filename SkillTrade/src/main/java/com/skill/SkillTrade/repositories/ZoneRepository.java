package com.skill.SkillTrade.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skill.SkillTrade.entities.Zone;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, Long> {
}