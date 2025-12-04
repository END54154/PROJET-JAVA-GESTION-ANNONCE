package com.annonce.client;

import com.annonce.model.Annonce;
import com.annonce.model.Categorie;
import com.annonce.model.TypeAnnonce;
import com.annonce.model.Utilisateur;
import com.annonce.server.protocol.CommandType;
import com.annonce.server.protocol.Request;
import com.annonce.server.protocol.Response;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class AnnonceFormController {

    @FXML
    private TextField titreField;
    @FXML
    private TextArea texteArea;
    @FXML
    private TextField prixField;
    @FXML
    private DatePicker dateFinPicker;
    @FXML
    private ComboBox<Categorie> categorieCombo;
    @FXML
    private ComboBox<TypeAnnonce> typeCombo;
    @FXML
    private Label errorLabel;
    @FXML
    private Button saveButton;
    @FXML
    private Button cancelButton;

    private NetworkClient networkClient;
    private Utilisateur currentUser;
    private Annonce editingAnnonce;
    private ObservableList<Categorie> categories;
    private ObservableList<TypeAnnonce> types;
    private MainController.AnnonceFormResult result = MainController.AnnonceFormResult.CANCELLED;

    public void init(NetworkClient networkClient, Utilisateur currentUser, List<Categorie> categories,
                     List<TypeAnnonce> types, Annonce editingAnnonce) {
        this.networkClient = networkClient;
        this.currentUser = currentUser;
        this.editingAnnonce = editingAnnonce;
        this.categories = FXCollections.observableArrayList(categories != null ? categories : List.of());
        this.types = FXCollections.observableArrayList(types != null ? types : List.of());
        categorieCombo.setItems(this.categories);
        typeCombo.setItems(this.types);
        if (editingAnnonce != null) {
            fillForm(editingAnnonce);
        } else {
            dateFinPicker.setValue(LocalDate.now().plusDays(7));
        }
    }

    private void fillForm(Annonce annonce) {
        titreField.setText(annonce.getTitre());
        texteArea.setText(annonce.getTexte());
        prixField.setText(String.valueOf(annonce.getPrix()));
        dateFinPicker.setValue(annonce.getDateFin());
        if (annonce.getCategorie() != null) {
            categorieCombo.getSelectionModel().select(
                    categories.stream().filter(c -> c.getIdCategorie().equals(annonce.getCategorie().getIdCategorie())).findFirst().orElse(null)
            );
        }
        if (annonce.getTypeAnnonce() != null) {
            typeCombo.getSelectionModel().select(
                    types.stream().filter(t -> t.getIdType().equals(annonce.getTypeAnnonce().getIdType())).findFirst().orElse(null)
            );
        }
    }

    @FXML
    public void onSave() {
        try {
            Annonce annonce = editingAnnonce != null ? editingAnnonce : new Annonce();
            annonce.setTitre(requiredText(titreField.getText(), "Titre obligatoire"));
            annonce.setTexte(texteArea.getText());
            annonce.setPrix(parsePrix(prixField.getText()));
            annonce.setDateFin(dateFinPicker.getValue());
            if (annonce.getDatePublication() == null) {
                annonce.setDatePublication(LocalDate.now());
            }
            annonce.setCategorie(categorieCombo.getSelectionModel().getSelectedItem());
            annonce.setTypeAnnonce(typeCombo.getSelectionModel().getSelectedItem());
            if (annonce.getCategorie() == null || annonce.getTypeAnnonce() == null) {
                throw new IllegalArgumentException("Catégorie et type sont obligatoires");
            }
            annonce.setAuteur(annonce.getAuteur() != null ? annonce.getAuteur() : currentUser);

            CommandType cmd = editingAnnonce == null ? CommandType.CREATE_ANNONCE : CommandType.UPDATE_ANNONCE;
            Response res = networkClient.send(new Request(cmd, annonce, currentUser));
            if (res.isSuccess()) {
                result = MainController.AnnonceFormResult.SAVED;
                close();
            } else {
                setError(res.getError());
            }
        } catch (Exception e) {
            setError(e.getMessage());
        }
    }

    @FXML
    public void onCancel() {
        result = MainController.AnnonceFormResult.CANCELLED;
        close();
    }

    public MainController.AnnonceFormResult getResult() {
        return result;
    }

    private void setError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void close() {
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }

    private String requiredText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private double parsePrix(String value) {
        if (value == null || value.isBlank()) {
            return 0.0;
        }
        try {
            double prix = Double.parseDouble(value);
            if (prix < 0) {
                throw new IllegalArgumentException("Le prix doit être positif");
            }
            return prix;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Prix invalide");
        }
    }
}
