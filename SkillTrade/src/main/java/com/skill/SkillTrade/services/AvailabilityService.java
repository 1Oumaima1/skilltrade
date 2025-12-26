package com.skill.SkillTrade.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Availability;
import com.skill.SkillTrade.repositories.AvailabilityRepository;

@Service
public class AvailabilityService {

    @Autowired
    private AvailabilityRepository availabilityRepository;

    public List<Availability> getAllAvailabilities() {
        return availabilityRepository.findAll();
    }

    public Optional<Availability> getAvailabilityById(Long id) {
        return availabilityRepository.findById(id);
    }

    public List<Availability> getAvailabilitiesByProviderId(Long providerId) {
        return availabilityRepository.findByProviderId(providerId);
    }

    public List<Availability> getAvailabilitiesByProviderIdAndDate(Long providerId, LocalDate date) {
        return availabilityRepository.findByProviderIdAndDate(providerId, date);
    }

    public Availability saveAvailability(Availability availability) {
        return availabilityRepository.save(availability);
    }

    public void deleteAvailability(Long id) {
        availabilityRepository.deleteById(id);
    }
}