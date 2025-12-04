package com.annonce.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Utilisateur implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long idUtilisateur;
    private String nom;
    private String email;
    private String motDePasse;
    private LocalDate dateInscription;
    private Role role = Role.USER;

    public enum Role {
        USER,
        ADMIN
    }

    public Utilisateur() {
    }

    public Utilisateur(Long idUtilisateur, String nom, String email, String motDePasse,
                       LocalDate dateInscription, Role role) {
        this.idUtilisateur = idUtilisateur;
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.dateInscription = dateInscription;
        this.role = role == null ? Role.USER : role;
    }

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(Long idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isAdmin() {
        return Role.ADMIN.equals(role);
    }

    @Override
    public String toString() {
        return "Utilisateur{" +
                "idUtilisateur=" + idUtilisateur +
                ", nom='" + nom + '\'' +
                ", email='" + email + '\'' +
                ", dateInscription=" + dateInscription +
                ", role=" + role +
                '}';
    }
}
