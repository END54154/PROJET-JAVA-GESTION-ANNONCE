package com.annonce.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Annonce implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long idAnnonce;
    private String titre;
    private String texte;
    private LocalDate datePublication;
    private LocalDate dateFin;
    private double prix;
    private TypeAnnonce typeAnnonce;
    private Categorie categorie;
    private Utilisateur auteur;
    private Image image;

    public Annonce() {
    }

    public Annonce(Long idAnnonce, String titre, String texte, LocalDate datePublication, LocalDate dateFin,
                   double prix, TypeAnnonce typeAnnonce, Categorie categorie, Utilisateur auteur, Image image) {
        this.idAnnonce = idAnnonce;
        this.titre = titre;
        this.texte = texte;
        this.datePublication = datePublication;
        this.dateFin = dateFin;
        this.prix = prix;
        this.typeAnnonce = typeAnnonce;
        this.categorie = categorie;
        this.auteur = auteur;
        this.image = image;
    }

    public Long getIdAnnonce() {
        return idAnnonce;
    }

    public void setIdAnnonce(Long idAnnonce) {
        this.idAnnonce = idAnnonce;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getTexte() {
        return texte;
    }

    public void setTexte(String texte) {
        this.texte = texte;
    }

    public LocalDate getDatePublication() {
        return datePublication;
    }

    public void setDatePublication(LocalDate datePublication) {
        this.datePublication = datePublication;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public TypeAnnonce getTypeAnnonce() {
        return typeAnnonce;
    }

    public void setTypeAnnonce(TypeAnnonce typeAnnonce) {
        this.typeAnnonce = typeAnnonce;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public void setAuteur(Utilisateur auteur) {
        this.auteur = auteur;
    }

    public Image getImage() {
        return image;
    }

    public void setImage(Image image) {
        this.image = image;
    }

    @Override
    public String toString() {
        return "Annonce{" +
                "idAnnonce=" + idAnnonce +
                ", titre='" + titre + '\'' +
                ", datePublication=" + datePublication +
                ", dateFin=" + dateFin +
                ", prix=" + prix +
                ", typeAnnonce=" + typeAnnonce +
                ", categorie=" + categorie +
                ", auteur=" + (auteur != null ? auteur.getIdUtilisateur() : null) +
                '}';
    }
}
