package com.annonce.dao;

import com.annonce.db.DBConnection;
import com.annonce.model.Categorie;
import com.annonce.model.TypeAnnonce;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReferenceDAO {

    public List<Categorie> listCategories() throws SQLException {
        String sql = "SELECT id_categorie, libelle FROM categorie ORDER BY libelle";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            List<Categorie> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new Categorie(rs.getLong("id_categorie"), rs.getString("libelle")));
            }
            return list;
        }
    }

    public List<TypeAnnonce> listTypes() throws SQLException {
        String sql = "SELECT id_type, libelle FROM type_annonce ORDER BY libelle";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            List<TypeAnnonce> list = new ArrayList<>();
            while (rs.next()) {
                list.add(new TypeAnnonce(rs.getLong("id_type"), rs.getString("libelle")));
            }
            return list;
        }
    }
}
