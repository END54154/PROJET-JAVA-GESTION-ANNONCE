package com.annonce.client;

import com.annonce.model.Utilisateur;
import com.annonce.server.protocol.CommandType;
import com.annonce.server.protocol.Request;
import com.annonce.server.protocol.Response;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.function.Consumer;

public class LoginController {

    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginButton;
    @FXML
    private Button visitorButton;
    @FXML
    private Hyperlink registerLink;
    @FXML
    private Label errorLabel;

    private NetworkClient networkClient;
    private Consumer<Utilisateur> onSuccess;

    public void init(NetworkClient networkClient, Consumer<Utilisateur> onSuccess) {
        this.networkClient = networkClient;
        this.onSuccess = onSuccess;
    }

    @FXML
    public void onLogin(ActionEvent event) {
        String email = emailField.getText();
        String pwd = passwordField.getText();
        if (email == null || email.isBlank() || pwd == null || pwd.isBlank()) {
            setError("Email et mot de passe requis");
            return;
        }
        Utilisateur u = new Utilisateur();
        u.setEmail(email.trim());
        u.setMotDePasse(pwd);
        Request req = new Request(CommandType.LOGIN, u);
        try {
            Response res = networkClient.send(req);
            if (res.isSuccess() && res.getData() instanceof Utilisateur user) {
                clearError();
                onSuccess.accept(user);
            } else {
                setError(res.getError() != null ? res.getError() : "Identifiants invalides");
            }
        } catch (IOException | ClassNotFoundException e) {
            setError("Connexion serveur impossible");
        }
    }

    @FXML
    private void onVisitor(ActionEvent event) {
        clearError();
        try {
            onSuccess.accept(null); // visiteur : pas d'utilisateur authentifié
        } catch (Exception e) {
            setError("Navigation impossible");
        }
    }

    @FXML
    private void onRegister(ActionEvent event) {
        // Simple message pour l'instant
        setError("Inscription non disponible dans cette version");
    }

    private void setError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
    }
}
