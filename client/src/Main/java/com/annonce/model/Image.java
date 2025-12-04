package com.annonce.model;

import java.io.Serializable;

public class Image implements Serializable {
    private static final long serialVersionUID = 1L;

    private String chemin;
    private long tailleOctets;
    private String mimeType;

    public Image() {
    }

    public Image(String chemin, long tailleOctets, String mimeType) {
        this.chemin = chemin;
        this.tailleOctets = tailleOctets;
        this.mimeType = mimeType;
    }

    public String getChemin() {
        return chemin;
    }

    public void setChemin(String chemin) {
        this.chemin = chemin;
    }

    public long getTailleOctets() {
        return tailleOctets;
    }

    public void setTailleOctets(long tailleOctets) {
        this.tailleOctets = tailleOctets;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    @Override
    public String toString() {
        return "Image{" +
                "chemin='" + chemin + '\'' +
                ", tailleOctets=" + tailleOctets +
                ", mimeType='" + mimeType + '\'' +
                '}';
    }
}
