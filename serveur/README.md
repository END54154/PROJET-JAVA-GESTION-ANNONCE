# Serveur Java - Gestion d'annonces

Ce module correspond à l'étape 2 (serveur) du projet. Il expose un serveur TCP en Java SE (ServerSocket) qui dialogue en objets sérialisés avec le client JavaFX et stocke les données dans une base SQLite.

## Structure rapide
- `src/main/java/com/annonce/model` : entités métiers sérialisables (Annonce, Utilisateur, TypeAnnonce, etc.).
- `src/main/java/com/annonce/db` : utilitaire de connexion JDBC (`DBConnection`).
- `src/main/java/com/annonce/dao` : DAO d'accès aux données (`AnnonceDAO`).
- `src/main/java/com/annonce/server` : point d'entrée `ServerApp` et threads clients.
- `src/main/java/com/annonce/server/protocol` : protocole Request/Response et types de commandes.
- `src/main/resources/schema.sql` : script de création des tables SQLite.

## Dépendances
- Java 17+ recommandé.
- Pilote JDBC SQLite (ex. `org.xerial:sqlite-jdbc`). Ajouter le JAR au classpath lors de l'exécution.

## Lancer le serveur
```bash
cd server
javac -cp ".;lib/sqlite-jdbc.jar" -d out $(Get-ChildItem -Recurse -Filter *.java)
java -cp ".;out;lib/sqlite-jdbc.jar" com.annonce.server.ServerApp
```
- Le serveur écoute par défaut sur le port `5000`.
- Le fichier de base `data/annonces.db` est créé automatiquement si absent (chemin relatif au répertoire `server`).
- Le schéma est appliqué au démarrage si les tables n'existent pas.

## Protocole (objet sérialisé)
- `Request` : `{ CommandType type, Object payload }`
- `Response` : `{ boolean success, Object data, String error }`
- Commandes gérées :
  - `PING` : pour tester la connexion.
  - `LIST_ANNONCES`
  - `CREATE_ANNONCE` (payload : `Annonce`)
  - `UPDATE_ANNONCE` (payload : `Annonce` avec `idAnnonce` renseigné)
  - `DELETE_ANNONCE` (payload : `Long id`)
  - `LIST_CATEGORIES`
  - `LIST_TYPES`

## Points d'intégration client
- Le client JavaFX ouvre un `Socket` vers le port `5000`, instancie `ObjectOutputStream` puis `ObjectInputStream`.
- Le client envoie un `Request`, lit un `Response`. Le champ `data` contient des listes ou objets métier.
- En cas d'erreur serveur, `success=false` et `error` décrit le problème pour l'affichage côté UI.

## À compléter/étendre
- Authentification réelle et gestion des rôles (un champ `role` est prévu dans `Utilisateur`).
- DAO supplémentaires (`UtilisateurDAO`, `NotificationDAO`, etc.).
- Validation métier renforcée (limites de taille d'image, dates cohérentes, etc.).

