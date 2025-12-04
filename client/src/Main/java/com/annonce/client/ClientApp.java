package com.annonce.client;

import com.annonce.model.Utilisateur;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ClientApp extends Application {

    private NetworkClient networkClient;

    @Override
    public void start(Stage stage) throws Exception {
        this.networkClient = new NetworkClient("localhost", 5000);
        networkClient.connect();
        showLogin(stage);
    }

    private void showLogin(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Parent root = loader.load();
        LoginController controller = loader.getController();
        controller.init(networkClient, user -> showMain(stage, user));
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Gestion d'annonces - Connexion");
        stage.setResizable(false);
        stage.show();
    }

    private void showMain(Stage stage, Utilisateur user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent root = loader.load();
            MainController controller = loader.getController();
            controller.init(networkClient, user);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Gestion d'annonces");
            stage.setResizable(true);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger l'écran principal", e);
        }
    }

    @Override
    public void stop() {
        if (networkClient != null) {
            networkClient.close();
        }
    }
}
