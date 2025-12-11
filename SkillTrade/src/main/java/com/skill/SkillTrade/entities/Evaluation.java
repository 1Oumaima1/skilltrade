package com.skill.SkillTrade.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Evaluation {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    
private Long id;
private int etoile;
private String commentaire;
@ManyToOne

private Service service;

@ManyToOne

private Utilisateur utilisateur;

public Long getId() {
	return id;
}

public void setId(Long id) {
	this.id = id;
}

public int getEtoile() {
	return etoile;
}

public void setEtoile(int etoile) {
	this.etoile = etoile;
}

public String getCommentaire() {
	return commentaire;
}

public void setCommentaire(String commentaire) {
	this.commentaire = commentaire;
}

public Service getService() {
	return service;
}

public void setService(Service service) {
	this.service = service;
}

public Utilisateur getUtilisateur() {
	return utilisateur;
}

public void setUtilisateur(Utilisateur utilisateur) {
	this.utilisateur = utilisateur;
}


}
