package com.skill.SkillTrade.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.skill.SkillTrade.entities.Settings;
import com.skill.SkillTrade.repositories.SettingsRepository;

@Service
public class SettingsService {

    @Autowired
    private SettingsRepository settingsRepository;

    public Settings getSettings() {
        return settingsRepository.findFirst();
    }

    public Settings saveSettings(Settings settings) {
        return settingsRepository.save(settings);
    }
}