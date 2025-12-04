package com.annonce.model;

import java.io.Serializable;

public class TypeAnnonce implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long idType;
    private String libelle;

    public TypeAnnonce() {
    }

    public TypeAnnonce(Long idType, String libelle) {
        this.idType = idType;
        this.libelle = libelle;
    }

    public Long getIdType() {
        return idType;
    }

    public void setIdType(Long idType) {
        this.idType = idType;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public String toString() {
        return "TypeAnnonce{" +
                "idType=" + idType +
                ", libelle='" + libelle + '\'' +
                '}';
    }
}
