package com.annonce.db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DBConnection {
    private static final String DB_FILE = "data/annonces.db";
    private static final String JDBC_URL = "jdbc:sqlite:" + DB_FILE;

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        ensureDataDirectory();
        return DriverManager.getConnection(JDBC_URL);
    }

    public static void ensureSchema() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS type_annonce (
                        id_type INTEGER PRIMARY KEY AUTOINCREMENT,
                        libelle TEXT NOT NULL UNIQUE
                    )
                    """);
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS categorie (
                        id_categorie INTEGER PRIMARY KEY AUTOINCREMENT,
                        libelle TEXT NOT NULL UNIQUE
                    )
                    """);
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS utilisateur (
                        id_utilisateur INTEGER PRIMARY KEY AUTOINCREMENT,
                        nom TEXT NOT NULL,
                        email TEXT NOT NULL UNIQUE,
                        mot_de_passe TEXT NOT NULL,
                        date_inscription TEXT,
                        role TEXT NOT NULL
                    )
                    """);
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS annonce (
                        id_annonce INTEGER PRIMARY KEY AUTOINCREMENT,
                        titre TEXT NOT NULL,
                        texte TEXT,
                        date_publication TEXT,
                        date_fin TEXT,
                        prix REAL,
                        type_id INTEGER,
                        categorie_id INTEGER,
                        auteur_id INTEGER,
                        image_path TEXT,
                        image_size INTEGER,
                        image_mime TEXT,
                        FOREIGN KEY (type_id) REFERENCES type_annonce(id_type),
                        FOREIGN KEY (categorie_id) REFERENCES categorie(id_categorie),
                        FOREIGN KEY (auteur_id) REFERENCES utilisateur(id_utilisateur)
                    )
                    """);
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS notification (
                        id_notification INTEGER PRIMARY KEY AUTOINCREMENT,
                        contenu TEXT,
                        date_envoi TEXT,
                        statut TEXT,
                        destinataire_id INTEGER,
                        FOREIGN KEY (destinataire_id) REFERENCES utilisateur(id_utilisateur)
                    )
                    """);
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS message (
                        id_message INTEGER PRIMARY KEY AUTOINCREMENT,
                        contenu TEXT,
                        date_envoi TEXT,
                        lu INTEGER DEFAULT 0,
                        expediteur_id INTEGER,
                        destinataire_id INTEGER,
                        FOREIGN KEY (expediteur_id) REFERENCES utilisateur(id_utilisateur),
                        FOREIGN KEY (destinataire_id) REFERENCES utilisateur(id_utilisateur)
                    )
                    """);
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS report (
                        id_report INTEGER PRIMARY KEY AUTOINCREMENT,
                        motif TEXT,
                        date_report TEXT,
                        status TEXT,
                        annonce_id INTEGER,
                        auteur_id INTEGER,
                        FOREIGN KEY (annonce_id) REFERENCES annonce(id_annonce),
                        FOREIGN KEY (auteur_id) REFERENCES utilisateur(id_utilisateur)
                    )
                    """);
        }
    }

    public static void seedReferenceData() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            if (isTableEmpty(stmt, "type_annonce")) {
                stmt.executeUpdate("INSERT INTO type_annonce(libelle) VALUES ('Professionnel'), ('Grand public'), ('Mixte')");
            }
            if (isTableEmpty(stmt, "categorie")) {
                stmt.executeUpdate("""
                        INSERT INTO categorie(libelle) VALUES
                        ('Immobilier'), ('Multimedia'), ('Emploi'), ('Formation'),
                        ('Stage'), ('Automobile'), ('Services'), ('Divers')
                        """);
            }
        }
    }

    private static boolean isTableEmpty(Statement stmt, String table) throws SQLException {
        try (ResultSet rs = stmt.executeQuery("SELECT COUNT(1) FROM " + table)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static void ensureDataDirectory() {
        Path dataDir = Path.of("data");
        if (!Files.exists(dataDir)) {
            try {
                Files.createDirectories(dataDir);
            } catch (Exception e) {
                throw new IllegalStateException("Impossible de créer le répertoire data", e);
            }
        }
    }
}
