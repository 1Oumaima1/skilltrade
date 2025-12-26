package com.skill.SkillTrade.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skill.SkillTrade.entities.Rate;

@Repository
public interface RateRepository extends JpaRepository<Rate, Long> {
    List<Rate> findByProviderId(Long providerId);
}