package com.annonce.dao;

import com.annonce.db.DBConnection;
import com.annonce.model.Annonce;
import com.annonce.model.Categorie;
import com.annonce.model.Image;
import com.annonce.model.TypeAnnonce;
import com.annonce.model.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AnnonceDAO {

    public List<Annonce> findAll() throws SQLException {
        String sql = baseSelect();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            return mapResultSet(rs);
        }
    }

    public Optional<Annonce> findById(long id) throws SQLException {
        String sql = baseSelect() + " WHERE a.id_annonce = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                List<Annonce> list = mapResultSet(rs);
                if (list.isEmpty()) {
                    return Optional.empty();
                }
                return Optional.of(list.get(0));
            }
        }
    }

    public List<Annonce> findByCategorie(long categorieId) throws SQLException {
        String sql = baseSelect() + " WHERE a.categorie_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, categorieId);
            try (ResultSet rs = pst.executeQuery()) {
                return mapResultSet(rs);
            }
        }
    }

    public long insert(Annonce annonce) throws SQLException {
        validateAnnonce(annonce);
        String sql = """
                INSERT INTO annonce(titre, texte, date_publication, date_fin, prix, type_id, categorie_id, auteur_id, image_path, image_size, image_mime)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindAnnonce(pst, annonce);
            pst.executeUpdate();
            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    annonce.setIdAnnonce(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean update(Annonce annonce) throws SQLException {
        if (annonce.getIdAnnonce() == null) {
            throw new IllegalArgumentException("idAnnonce manquant pour la mise à jour");
        }
        validateAnnonce(annonce);
        String sql = """
                UPDATE annonce
                SET titre = ?, texte = ?, date_publication = ?, date_fin = ?, prix = ?, type_id = ?, categorie_id = ?, auteur_id = ?, image_path = ?, image_size = ?, image_mime = ?
                WHERE id_annonce = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            bindAnnonce(pst, annonce);
            pst.setLong(12, annonce.getIdAnnonce());
            return pst.executeUpdate() > 0;
        }
    }

    public boolean delete(long idAnnonce) throws SQLException {
        String sql = "DELETE FROM annonce WHERE id_annonce = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setLong(1, idAnnonce);
            return pst.executeUpdate() > 0;
        }
    }

    private void bindAnnonce(PreparedStatement pst, Annonce annonce) throws SQLException {
        pst.setString(1, annonce.getTitre());
        pst.setString(2, annonce.getTexte());
        pst.setString(3, toDateString(annonce.getDatePublication()));
        pst.setString(4, toDateString(annonce.getDateFin()));
        pst.setDouble(5, annonce.getPrix());
        pst.setObject(6, annonce.getTypeAnnonce() != null ? annonce.getTypeAnnonce().getIdType() : null);
        pst.setObject(7, annonce.getCategorie() != null ? annonce.getCategorie().getIdCategorie() : null);
        pst.setObject(8, annonce.getAuteur() != null ? annonce.getAuteur().getIdUtilisateur() : null);
        if (annonce.getImage() != null) {
            pst.setString(9, annonce.getImage().getChemin());
            pst.setLong(10, annonce.getImage().getTailleOctets());
            pst.setString(11, annonce.getImage().getMimeType());
        } else {
            pst.setObject(9, null);
            pst.setObject(10, null);
            pst.setObject(11, null);
        }
    }

    private List<Annonce> mapResultSet(ResultSet rs) throws SQLException {
        List<Annonce> annonces = new ArrayList<>();
        while (rs.next()) {
            TypeAnnonce type = null;
            Long typeId = rs.getLong("type_id");
            if (!rs.wasNull()) {
                type = new TypeAnnonce(typeId, rs.getString("type_libelle"));
            }

            Categorie cat = null;
            Long catId = rs.getLong("categorie_id");
            if (!rs.wasNull()) {
                cat = new Categorie(catId, rs.getString("categorie_libelle"));
            }

            Utilisateur auteur = null;
            Long auteurId = rs.getLong("auteur_id");
            if (!rs.wasNull()) {
                auteur = new Utilisateur(
                        auteurId,
                        rs.getString("auteur_nom"),
                        rs.getString("auteur_email"),
                        rs.getString("auteur_mdp"),
                        parseDate(rs.getString("auteur_date_inscription")),
                        parseRole(rs.getString("auteur_role"))
                );
            }

            Image image = null;
            String imagePath = rs.getString("image_path");
            if (imagePath != null) {
                image = new Image(
                        imagePath,
                        rs.getLong("image_size"),
                        rs.getString("image_mime")
                );
            }

            Annonce a = new Annonce(
                    rs.getLong("id_annonce"),
                    rs.getString("titre"),
                    rs.getString("texte"),
                    parseDate(rs.getString("date_publication")),
                    parseDate(rs.getString("date_fin")),
                    rs.getDouble("prix"),
                    type,
                    cat,
                    auteur,
                    image
            );
            annonces.add(a);
        }
        return annonces;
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

    private String toDateString(LocalDate date) {
        return date == null ? null : date.toString();
    }

    private void validateAnnonce(Annonce annonce) {
        if (annonce == null) {
            throw new IllegalArgumentException("Annonce manquante");
        }
        if (annonce.getTitre() == null || annonce.getTitre().isBlank()) {
            throw new IllegalArgumentException("Le titre de l'annonce est obligatoire");
        }
        if (annonce.getPrix() < 0) {
            throw new IllegalArgumentException("Le prix ne peut pas être négatif");
        }
        if (annonce.getDatePublication() != null && annonce.getDateFin() != null
                && annonce.getDateFin().isBefore(annonce.getDatePublication())) {
            throw new IllegalArgumentException("La date de fin doit être postérieure à la publication");
        }
    }

    private String baseSelect() {
        return """
                SELECT a.id_annonce, a.titre, a.texte, a.date_publication, a.date_fin, a.prix,
                       a.type_id, t.libelle AS type_libelle,
                       a.categorie_id, c.libelle AS categorie_libelle,
                       a.auteur_id, u.nom AS auteur_nom, u.email AS auteur_email, u.mot_de_passe AS auteur_mdp,
                       u.date_inscription AS auteur_date_inscription, u.role AS auteur_role,
                       a.image_path, a.image_size, a.image_mime
                FROM annonce a
                LEFT JOIN type_annonce t ON a.type_id = t.id_type
                LEFT JOIN categorie c ON a.categorie_id = c.id_categorie
                LEFT JOIN utilisateur u ON a.auteur_id = u.id_utilisateur
                """;
    }
}
