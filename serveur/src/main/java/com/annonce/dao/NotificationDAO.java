package com.annonce.dao;

import com.annonce.db.DBConnection;
import com.annonce.model.Notification;
import com.annonce.model.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public void send(Notification notification, Utilisateur destinataire) throws SQLException {
        if (notification == null || destinataire == null || destinataire.getIdUtilisateur() == null) {
            throw new IllegalArgumentException("Notification ou destinataire manquant");
        }
        String sql = """
                INSERT INTO notification(contenu, date_envoi, statut, destinataire_id)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, notification.getContenu());
            pst.setString(2, notification.getDateEnvoi() != null ? notification.getDateEnvoi().toString() : LocalDateTime.now().toString());
            pst.setString(3, notification.getStatut() != null ? notification.getStatut() : "NOUVELLE");
            pst.setLong(4, destinataire.getIdUtilisateur());
            pst.executeUpdate();
        }
    }

    public List<Notification> listForUser(long userId) throws SQLException {
        String sql = """
                SELECT id_notification, contenu, date_envoi, statut
                FROM notification
                WHERE destinataire_id = ?
                ORDER BY date_envoi DESC
                """;
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, userId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Notification n = new Notification();
                    n.setIdNotification(rs.getLong("id_notification"));
                    n.setContenu(rs.getString("contenu"));
                    n.setDateEnvoi(parseDateTime(rs.getString("date_envoi")));
                    n.setStatut(rs.getString("statut"));
                    list.add(n);
                }
            }
        }
        return list;
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(value);
    }
}
