package com.skill.SkillTrade.controllers;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skill.SkillTrade.dto.LoginRequest;
import com.skill.SkillTrade.dto.RegisterRequest;
import com.skill.SkillTrade.services.UtilisateurService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	private final UtilisateurService utilisateurService;
	public AuthController(UtilisateurService utilisateurService) {
		this.utilisateurService = utilisateurService;
	}
	
	@PostMapping("/register")
	public String register(RegisterRequest req) {
		return utilisateurService.register(req);
		
	}
	
	@PostMapping("/login")
	public String login(LoginRequest req) {
		return utilisateurService.login(req);
	}

}
