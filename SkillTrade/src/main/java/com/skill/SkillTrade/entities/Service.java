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
public class Service {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    private String titre;

	    
	    private String description;

	    private String categorie;
	    private String ville;
	    private Double prix;

	@ManyToOne
	    private Utilisateur prestataire;

	    private Double moyenneEtoiles = 0.0;

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public String getTitre() {
			return titre;
		}

		public void setTitre(String titre) {
			this.titre = titre;
		}

		public String getDescription() {
			return description;
		}

		public void setDescription(String description) {
			this.description = description;
		}

		public String getCategorie() {
			return categorie;
		}

		public void setCategorie(String categorie) {
			this.categorie = categorie;
		}

		public String getVille() {
			return ville;
		}

		public void setVille(String ville) {
			this.ville = ville;
		}

		public Double getPrix() {
			return prix;
		}

		public void setPrix(Double prix) {
			this.prix = prix;
		}

		public Utilisateur getPrestataire() {
			return prestataire;
		}

		public void setPrestataire(Utilisateur prestataire) {
			this.prestataire = prestataire;
		}

		public Double getMoyenneEtoiles() {
			return moyenneEtoiles;
		}

		public void setMoyenneEtoiles(Double moyenneEtoiles) {
			this.moyenneEtoiles = moyenneEtoiles;
		}
	    
	    

	  
}
