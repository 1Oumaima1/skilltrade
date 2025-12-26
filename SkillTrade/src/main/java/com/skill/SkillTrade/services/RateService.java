package com.skill.SkillTrade.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Rate;
import com.skill.SkillTrade.repositories.RateRepository;

@Service
public class RateService {

    @Autowired
    private RateRepository rateRepository;

    public List<Rate> getAllRates() {
        return rateRepository.findAll();
    }

    public Optional<Rate> getRateById(Long id) {
        return rateRepository.findById(id);
    }

    public List<Rate> getRatesByProviderId(Long providerId) {
        return rateRepository.findByProviderId(providerId);
    }

    public Rate saveRate(Rate rate) {
        return rateRepository.save(rate);
    }

    public void deleteRate(Long id) {
        rateRepository.deleteById(id);
    }
}