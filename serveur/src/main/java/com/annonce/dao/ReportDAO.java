package com.annonce.dao;

import com.annonce.db.DBConnection;
import com.annonce.model.Annonce;
import com.annonce.model.Report;
import com.annonce.model.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public long insert(Report report) throws SQLException {
        if (report == null || report.getAnnonce() == null || report.getAnnonce().getIdAnnonce() == null) {
            throw new IllegalArgumentException("Report/Annonce manquant");
        }
        String sql = """
                INSERT INTO report(motif, date_report, status, annonce_id, auteur_id)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, report.getMotif());
            pst.setString(2, report.getDateReport() != null ? report.getDateReport().toString() : LocalDateTime.now().toString());
            pst.setString(3, report.getStatus());
            pst.setLong(4, report.getAnnonce().getIdAnnonce());
            pst.setObject(5, report.getAnnonce().getAuteur() != null ? report.getAnnonce().getAuteur().getIdUtilisateur() : null);
            pst.executeUpdate();
        }
        return 1L;
    }

    public List<Report> findAll() throws SQLException {
        String sql = """
                SELECT r.id_report, r.motif, r.date_report, r.status,
                       a.id_annonce, a.titre,
                       u.id_utilisateur, u.nom, u.email, u.role
                FROM report r
                LEFT JOIN annonce a ON r.annonce_id = a.id_annonce
                LEFT JOIN utilisateur u ON r.auteur_id = u.id_utilisateur
                ORDER BY r.date_report DESC
                """;
        List<Report> reports = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Annonce annonce = null;
                Long annonceId = rs.getLong("id_annonce");
                if (!rs.wasNull()) {
                    annonce = new Annonce();
                    annonce.setIdAnnonce(annonceId);
                    annonce.setTitre(rs.getString("titre"));
                }
                Utilisateur auteur = null;
                Long auteurId = rs.getLong("id_utilisateur");
                if (!rs.wasNull()) {
                    auteur = new Utilisateur();
                    auteur.setIdUtilisateur(auteurId);
                    auteur.setNom(rs.getString("nom"));
                    auteur.setEmail(rs.getString("email"));
                    auteur.setRole(Utilisateur.Role.valueOf(rs.getString("role")));
                }
                Report r = new Report(
                        rs.getLong("id_report"),
                        rs.getString("motif"),
                        parseDateTime(rs.getString("date_report")),
                        rs.getString("status"),
                        annonce
                );
                r.setAnnonce(annonce);
                r.setStatus(rs.getString("status"));
                reports.add(r);
            }
        }
        return reports;
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(value);
    }
}
