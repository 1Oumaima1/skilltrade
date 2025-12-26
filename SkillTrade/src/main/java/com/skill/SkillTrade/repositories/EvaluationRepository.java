package com.skill.SkillTrade.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skill.SkillTrade.entities.Evaluation;
import com.skill.SkillTrade.entities.SkillService;
import com.skill.SkillTrade.entities.Utilisateur;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long>{
    List<Evaluation> findByService(SkillService service);
    List<Evaluation> findByClient(Utilisateur client);
}
