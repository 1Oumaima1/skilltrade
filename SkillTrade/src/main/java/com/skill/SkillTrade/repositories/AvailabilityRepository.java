package com.skill.SkillTrade.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.skill.SkillTrade.entities.Availability;

@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    List<Availability> findByProviderIdAndDate(Long providerId, LocalDate date);
    List<Availability> findByProviderId(Long providerId);
}