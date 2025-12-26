package com.skill.SkillTrade.repositories;

import com.skill.SkillTrade.entities.Settings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SettingsRepository extends JpaRepository<Settings, Long> {

    // Get the first settings record (assuming single settings instance)
    default Settings findFirst() {
        return findAll().stream().findFirst().orElse(null);
    }
}
