package com.skill.SkillTrade.dto;

public class DashboardStatsDTO {
    private int demandesEnAttente;
    private int demandesAcceptees;
    private int demandesRefusees;
    private double revenuMois;
    private double objectifMois;
    private double pourcentageObjectif;
    private int servicesActifs;
    private int servicesEnCours;
    private int nouveauxAvis;
    private double noteMoyenne;
    private int noteMoyenneEntiere;
    private double noteMoyenneDecimale;
    private double tauxAcceptation;
    private double tempsReponseMoyen;
    private int messagesNonLus;
    private int nouvellesDemandesAujourdhui;

    public DashboardStatsDTO() {
    }



    public int getDemandesEnAttente() {
        return demandesEnAttente;
    }

    public void setDemandesEnAttente(int demandesEnAttente) {
        this.demandesEnAttente = demandesEnAttente;
    }

    public int getDemandesAcceptees() {
        return demandesAcceptees;
    }

    public void setDemandesAcceptees(int demandesAcceptees) {
        this.demandesAcceptees = demandesAcceptees;
    }

    public int getDemandesRefusees() {
        return demandesRefusees;
    }

    public void setDemandesRefusees(int demandesRefusees) {
        this.demandesRefusees = demandesRefusees;
    }

    public double getRevenuMois() {
        return revenuMois;
    }

    public void setRevenuMois(double revenuMois) {
        this.revenuMois = revenuMois;
    }

    public double getObjectifMois() {
        return objectifMois;
    }

    public void setObjectifMois(double objectifMois) {
        this.objectifMois = objectifMois;
    }

    public double getPourcentageObjectif() {
        return pourcentageObjectif;
    }

    public void setPourcentageObjectif(double pourcentageObjectif) {
        this.pourcentageObjectif = pourcentageObjectif;
    }

    public int getServicesActifs() {
        return servicesActifs;
    }

    public void setServicesActifs(int servicesActifs) {
        this.servicesActifs = servicesActifs;
    }

    public int getServicesEnCours() {
        return servicesEnCours;
    }

    public void setServicesEnCours(int servicesEnCours) {
        this.servicesEnCours = servicesEnCours;
    }

    public int getNouveauxAvis() {
        return nouveauxAvis;
    }

    public void setNouveauxAvis(int nouveauxAvis) {
        this.nouveauxAvis = nouveauxAvis;
    }

    public double getNoteMoyenne() {
        return noteMoyenne;
    }

    public void setNoteMoyenne(double noteMoyenne) {
        this.noteMoyenne = noteMoyenne;
    }

    public int getNoteMoyenneEntiere() {
        return noteMoyenneEntiere;
    }

    public void setNoteMoyenneEntiere(int noteMoyenneEntiere) {
        this.noteMoyenneEntiere = noteMoyenneEntiere;
    }

    public double getNoteMoyenneDecimale() {
        return noteMoyenneDecimale;
    }

    public void setNoteMoyenneDecimale(double noteMoyenneDecimale) {
        this.noteMoyenneDecimale = noteMoyenneDecimale;
    }

    public double getTauxAcceptation() {
        return tauxAcceptation;
    }

    public void setTauxAcceptation(double tauxAcceptation) {
        this.tauxAcceptation = tauxAcceptation;
    }

    public double getTempsReponseMoyen() {
        return tempsReponseMoyen;
    }

    public void setTempsReponseMoyen(double tempsReponseMoyen) {
        this.tempsReponseMoyen = tempsReponseMoyen;
    }

    public int getMessagesNonLus() {
        return messagesNonLus;
    }

    public void setMessagesNonLus(int messagesNonLus) {
        this.messagesNonLus = messagesNonLus;
    }

    public int getNouvellesDemandesAujourdhui() {
        return nouvellesDemandesAujourdhui;
    }

    public void setNouvellesDemandesAujourdhui(int nouvellesDemandesAujourdhui) {
        this.nouvellesDemandesAujourdhui = nouvellesDemandesAujourdhui;
    }
}
