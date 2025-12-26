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
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Utilisateur user;

    @ManyToOne
    private Category preferredCategory;

    private String preferredLocation;
    private Double preferredMinPrice;
    private Double preferredMaxPrice;
    private Integer searchCount = 0;

    @ManyToOne
    private SkillService interactedService;

    private String interactionType; // "SAVE", "VIEW", "BOOK", etc.

    private LocalDateTime createdAt;
    private LocalDateTime lastSearchedAt;

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Utilisateur getUser() {
        return user;
    }

    public void setUser(Utilisateur user) {
        this.user = user;
    }

    public Category getPreferredCategory() {
        return preferredCategory;
    }

    public void setPreferredCategory(Category preferredCategory) {
        this.preferredCategory = preferredCategory;
    }

    public String getPreferredLocation() {
        return preferredLocation;
    }

    public void setPreferredLocation(String preferredLocation) {
        this.preferredLocation = preferredLocation;
    }

    public Double getPreferredMinPrice() {
        return preferredMinPrice;
    }

    public void setPreferredMinPrice(Double preferredMinPrice) {
        this.preferredMinPrice = preferredMinPrice;
    }

    public Double getPreferredMaxPrice() {
        return preferredMaxPrice;
    }

    public void setPreferredMaxPrice(Double preferredMaxPrice) {
        this.preferredMaxPrice = preferredMaxPrice;
    }

    public Integer getSearchCount() {
        return searchCount;
    }

    public void setSearchCount(Integer searchCount) {
        this.searchCount = searchCount;
    }

    public SkillService getInteractedService() {
        return interactedService;
    }

    public void setInteractedService(SkillService interactedService) {
        this.interactedService = interactedService;
    }

    public String getInteractionType() {
        return interactionType;
    }

    public void setInteractionType(String interactionType) {
        this.interactionType = interactionType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastSearchedAt() {
        return lastSearchedAt;
    }

    public void setLastSearchedAt(LocalDateTime lastSearchedAt) {
        this.lastSearchedAt = lastSearchedAt;
    }
}
