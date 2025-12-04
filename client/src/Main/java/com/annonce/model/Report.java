package com.annonce.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Report implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long idReport;
    private String motif;
    private LocalDateTime dateReport;
    private String status;
    private Annonce annonce;

    public Report() {
    }

    public Report(Long idReport, String motif, LocalDateTime dateReport, String status, Annonce annonce) {
        this.idReport = idReport;
        this.motif = motif;
        this.dateReport = dateReport;
        this.status = status;
        this.annonce = annonce;
    }

    public Long getIdReport() {
        return idReport;
    }

    public void setIdReport(Long idReport) {
        this.idReport = idReport;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public LocalDateTime getDateReport() {
        return dateReport;
    }

    public void setDateReport(LocalDateTime dateReport) {
        this.dateReport = dateReport;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Annonce getAnnonce() {
        return annonce;
    }

    public void setAnnonce(Annonce annonce) {
        this.annonce = annonce;
    }
}
