package com.annonce.dao;

import com.annonce.db.DBConnection;
import com.annonce.model.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Optional;

public class UtilisateurDAO {

    public Optional<Utilisateur> login(String email, String password) throws SQLException {
        String sql = """
                SELECT id_utilisateur, nom, email, mot_de_passe, date_inscription, role
                FROM utilisateur
                WHERE email = ? AND mot_de_passe = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, email);
            pst.setString(2, password);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
                return Optional.empty();
            }
        }
    }

    public long register(Utilisateur u) throws SQLException {
        validateUser(u);
        String sql = """
                INSERT INTO utilisateur(nom, email, mot_de_passe, date_inscription, role)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, u.getNom());
            pst.setString(2, u.getEmail());
            pst.setString(3, u.getMotDePasse());
            pst.setString(4, u.getDateInscription() != null ? u.getDateInscription().toString() : null);
            pst.setString(5, u.getRole().name());
            pst.executeUpdate();
            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    u.setIdUtilisateur(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public Optional<Utilisateur> findById(long id) throws SQLException {
        String sql = "SELECT id_utilisateur, nom, email, mot_de_passe, date_inscription, role FROM utilisateur WHERE id_utilisateur = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
                return Optional.empty();
            }
        }
    }

    private Utilisateur mapUser(ResultSet rs) throws SQLException {
        return new Utilisateur(
                rs.getLong("id_utilisateur"),
                rs.getString("nom"),
                rs.getString("email"),
                rs.getString("mot_de_passe"),
                parseDate(rs.getString("date_inscription")),
                parseRole(rs.getString("role"))
        );
    }

    private Utilisateur.Role parseRole(String value) {
        if (value == null) {
            return Utilisateur.Role.USER;
        }
        try {
            return Utilisateur.Role.valueOf(value);
        } catch (IllegalArgumentException e) {
            return Utilisateur.Role.USER;
        }
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value);
    }

    private void validateUser(Utilisateur u) {
        if (u == null) {
            throw new IllegalArgumentException("Utilisateur manquant");
        }
        if (u.getNom() == null || u.getNom().isBlank()) {
            throw new IllegalArgumentException("Nom obligatoire");
        }
        if (u.getEmail() == null || u.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email obligatoire");
        }
        if (u.getMotDePasse() == null || u.getMotDePasse().isBlank()) {
            throw new IllegalArgumentException("Mot de passe obligatoire");
        }
        if (u.getRole() == null) {
            u.setRole(Utilisateur.Role.USER);
        }
    }
}
