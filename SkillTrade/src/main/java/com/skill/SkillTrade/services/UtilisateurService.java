package com.skill.SkillTrade.services;

import org.springframework.stereotype.Service;

import com.skill.SkillTrade.dto.LoginRequest;
import com.skill.SkillTrade.dto.RegisterRequest;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
@Service
public class UtilisateurService {

	private final UtilisateurRepository utilisateurRepository;
	 
	 public UtilisateurService (UtilisateurRepository utilisateurRepository) {
		this.utilisateurRepository = utilisateurRepository;
		
	}
	
	public String register (RegisterRequest req) {
		if (utilisateurRepository.findByEmail(req.getEmail()) !=null) {
			return "Email deja utilise";
			}
		
		Utilisateur utilisateur = new Utilisateur();
		utilisateur.setNomComplet(req.getNomComplet());
		utilisateur.setEmail(req.getEmail());
		utilisateur.setPassword(req.getPassword());
		utilisateur.setVille(req.getVille());
		utilisateur.setRole(req.getRole());
		
		utilisateurRepository.save(utilisateur);
		return "COmpte cree avec succes";
	}
	
	
	//login
	public String login(LoginRequest req) {
		Utilisateur utilisateur = utilisateurRepository.findByEmail(req.getEmail());
		
		if (utilisateur == null) {
			return "Email incorrect";
			
		}
		if (!utilisateur.getPassword().equals(req.getPassword())) {
			return "Mot de passe incorrect";
			
		}
		return "COnnexion réussie ";
	}
}
