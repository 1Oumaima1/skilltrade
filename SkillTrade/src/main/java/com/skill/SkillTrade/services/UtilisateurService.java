package com.skill.SkillTrade.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.skill.SkillTrade.dto.RegisterRequest;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;

@Service
public class UtilisateurService implements UserDetailsService {

	private static final Logger log = LoggerFactory.getLogger(UtilisateurService.class);

	private final UtilisateurRepository utilisateurRepository;
	private final PasswordEncoder passwordEncoder;

	public UtilisateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
		this.utilisateurRepository = utilisateurRepository;
		this.passwordEncoder = passwordEncoder;
	}
	
	public String register(RegisterRequest req) {
		if (utilisateurRepository.findByEmail(req.getEmail()) != null) {
			log.warn("Tentative d'inscription avec email déjà utilisé: {}", req.getEmail());
			return "Email deja utilise";
		}

		Utilisateur utilisateur = new Utilisateur();
		utilisateur.setNomComplet(req.getNomComplet());
		utilisateur.setEmail(req.getEmail());
		utilisateur.setPassword(passwordEncoder.encode(req.getPassword()));
		utilisateur.setVille(req.getVille());
		utilisateur.setRole(req.getRole());
		utilisateur.setCreatedAt(java.time.LocalDateTime.now());

		utilisateurRepository.save(utilisateur);
		log.info("Nouvel utilisateur inscrit: {}", req.getEmail());
		return "Compte créé avec succès";
	}

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		Utilisateur utilisateur = utilisateurRepository.findByEmail(email);
		if (utilisateur == null) {
			log.warn("Tentative de connexion avec email inexistant: {}", email);
			throw new UsernameNotFoundException("Utilisateur non trouvé: " + email);
		}
		log.info("Utilisateur chargé pour authentification: {}", email);
		return utilisateur;
	}
}
