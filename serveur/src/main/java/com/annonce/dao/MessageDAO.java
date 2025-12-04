package com.annonce.dao;

import com.annonce.db.DBConnection;
import com.annonce.model.Message;
import com.annonce.model.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessageDAO {

    public void send(Message message) throws SQLException {
        if (message == null || message.getExpediteur() == null || message.getDestinataire() == null) {
            throw new IllegalArgumentException("Message/expéditeur/destinataire manquant");
        }
        String sql = """
                INSERT INTO message(contenu, date_envoi, lu, expediteur_id, destinataire_id)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, message.getContenu());
            pst.setString(2, message.getDateEnvoi() != null ? message.getDateEnvoi().toString() : LocalDateTime.now().toString());
            pst.setInt(3, message.isLu() ? 1 : 0);
            pst.setLong(4, message.getExpediteur().getIdUtilisateur());
            pst.setLong(5, message.getDestinataire().getIdUtilisateur());
            pst.executeUpdate();
        }
    }

    public List<Message> listForUser(long userId) throws SQLException {
        String sql = """
                SELECT m.id_message, m.contenu, m.date_envoi, m.lu,
                       exp.id_utilisateur AS exp_id, exp.nom AS exp_nom, exp.email AS exp_email, exp.role AS exp_role,
                       dest.id_utilisateur AS dest_id, dest.nom AS dest_nom, dest.email AS dest_email, dest.role AS dest_role
                FROM message m
                LEFT JOIN utilisateur exp ON m.expediteur_id = exp.id_utilisateur
                LEFT JOIN utilisateur dest ON m.destinataire_id = dest.id_utilisateur
                WHERE m.destinataire_id = ?
                ORDER BY m.date_envoi DESC
                """;
        List<Message> messages = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, userId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Message m = new Message();
                    m.setIdMessage(rs.getLong("id_message"));
                    m.setContenu(rs.getString("contenu"));
                    m.setDateEnvoi(parseDateTime(rs.getString("date_envoi")));
                    m.setLu(rs.getInt("lu") == 1);

                    Utilisateur exp = null;
                    Long expId = rs.getLong("exp_id");
                    if (!rs.wasNull()) {
                        exp = new Utilisateur(expId, rs.getString("exp_nom"), rs.getString("exp_email"), null, null,
                                parseRole(rs.getString("exp_role")));
                    }
                    Utilisateur dest = null;
                    Long destId = rs.getLong("dest_id");
                    if (!rs.wasNull()) {
                        dest = new Utilisateur(destId, rs.getString("dest_nom"), rs.getString("dest_email"), null, null,
                                parseRole(rs.getString("dest_role")));
                    }
                    m.setExpediteur(exp);
                    m.setDestinataire(dest);
                    messages.add(m);
                }
            }
        }
        return messages;
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(value);
    }

    private Utilisateur.Role parseRole(String value) {
        if (value == null) return Utilisateur.Role.USER;
        try {
            return Utilisateur.Role.valueOf(value);
        } catch (IllegalArgumentException e) {
            return Utilisateur.Role.USER;
        }
    }
}
