package com.skill.SkillTrade.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String message;

    private String type; // BOOKING, MESSAGE, REVIEW, SYSTEM

    private Boolean isRead = false;

    @ManyToOne
    private Utilisateur recipient;

    private LocalDateTime createdAt;

    private String actionUrl; // URL to redirect when clicked

    // Explicit setters to ensure Lombok generates them correctly
    public void setTitle(String title) {
        this.title = title;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public void setRecipient(Utilisateur recipient) {
        this.recipient = recipient;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public String getMessage() {
		return message;
	}

	public String getType() {
		return type;
	}

	public Boolean getIsRead() {
		return isRead;
	}

	public Utilisateur getRecipient() {
		return recipient;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public String getActionUrl() {
		return actionUrl;
	}
    
    
}
