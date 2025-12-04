package com.annonce.client;

import com.annonce.model.Annonce;
import com.annonce.model.Categorie;
import com.annonce.model.TypeAnnonce;
import com.annonce.model.Utilisateur;
import com.annonce.model.Report;
import com.annonce.server.protocol.CommandType;
import com.annonce.server.protocol.Request;
import com.annonce.server.protocol.Response;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class MainController {

    @FXML
    private TableView<Annonce> annonceTable;
    @FXML
    private TableColumn<Annonce, String> colTitre;
    @FXML
    private TableColumn<Annonce, String> colCategorie;
    @FXML
    private TableColumn<Annonce, String> colType;
    @FXML
    private TableColumn<Annonce, Double> colPrix;
    @FXML
    private TableColumn<Annonce, String> colDatePub;
    @FXML
    private Button addButton;
    @FXML
    private Button editButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button refreshButton;
    @FXML
    private Button reportButton;
    @FXML
    private Button reportsAdminButton;

    private final ObservableList<Annonce> annonces = FXCollections.observableArrayList();
    private NetworkClient networkClient;
    private Utilisateur currentUser;
    private List<Categorie> categories;
    private List<TypeAnnonce> types;

    public void init(NetworkClient networkClient, Utilisateur currentUser) {
        this.networkClient = networkClient;
        this.currentUser = currentUser;
        setupTable();
        configureActionsByRole();
        loadReferences();
        loadAnnonces();
    }

    private void setupTable() {
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colDatePub.setCellValueFactory(new PropertyValueFactory<>("datePublication"));
        colCategorie.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getCategorie() != null ? cell.getValue().getCategorie().getLibelle() : ""));
        colType.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getTypeAnnonce() != null ? cell.getValue().getTypeAnnonce().getLibelle() : ""));
        annonceTable.setItems(annonces);
        annonceTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                onEdit(null);
            }
        });
    }

    private void configureActionsByRole() {
        boolean isAdmin = currentUser != null && currentUser.isAdmin();
        addButton.setVisible(isAdmin);
        editButton.setVisible(isAdmin);
        deleteButton.setVisible(isAdmin);
        if (reportsAdminButton != null) {
            reportsAdminButton.setVisible(isAdmin);
        }
        if (reportButton != null) {
            reportButton.setVisible(!isAdmin);
        }
    }

    private void loadReferences() {
        try {
            Response catRes = networkClient.send(new Request(CommandType.LIST_CATEGORIES, null, currentUser));
            if (catRes.isSuccess() && catRes.getData() instanceof List<?> catList) {
                categories = catList.stream()
                        .filter(Categorie.class::isInstance)
                        .map(Categorie.class::cast)
                        .toList();
            }
            Response typesRes = networkClient.send(new Request(CommandType.LIST_TYPES, null, currentUser));
            if (typesRes.isSuccess() && typesRes.getData() instanceof List<?> typeList) {
                types = typeList.stream()
                        .filter(TypeAnnonce.class::isInstance)
                        .map(TypeAnnonce.class::cast)
                        .toList();
            }
        } catch (Exception e) {
            showError("Impossible de charger les références");
        }
    }

    @FXML
    public void onRefresh(ActionEvent event) {
        loadAnnonces();
    }

    private void loadAnnonces() {
        try {
            Response res = networkClient.send(new Request(CommandType.LIST_ANNONCES, null, currentUser));
            if (res.isSuccess() && res.getData() instanceof List<?> list) {
                annonces.setAll(list.stream().filter(Annonce.class::isInstance).map(Annonce.class::cast).toList());
            } else {
                showError(res.getError() != null ? res.getError() : "Impossible de charger les annonces");
            }
        } catch (Exception e) {
            showError("Erreur de communication avec le serveur");
        }
    }

    @FXML
    public void onAdd(ActionEvent event) {
        AnnonceFormResult result = openAnnonceForm(null);
        if (result == AnnonceFormResult.SAVED) {
            loadAnnonces();
        }
    }

    @FXML
    public void onEdit(ActionEvent event) {
        Annonce selected = annonceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélectionnez une annonce à modifier.");
            return;
        }
        AnnonceFormResult result = openAnnonceForm(selected);
        if (result == AnnonceFormResult.SAVED) {
            loadAnnonces();
        }
    }

    @FXML
    public void onDelete(ActionEvent event) {
        Annonce selected = annonceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélectionnez une annonce à supprimer.");
            return;
        }
        try {
            Response res = networkClient.send(new Request(CommandType.DELETE_ANNONCE, selected.getIdAnnonce(), currentUser));
            if (res.isSuccess()) {
                loadAnnonces();
            } else {
                showError(res.getError());
            }
        } catch (Exception e) {
            showError("Erreur lors de la suppression");
        }
    }

    @FXML
    public void onReport(ActionEvent event) {
        Annonce selected = annonceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Sélectionnez une annonce à reporter.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reporter une annonce");
        dialog.setHeaderText("Motif du signalement");
        dialog.setContentText("Motif :");
        dialog.showAndWait().ifPresent(motif -> {
            try {
                Report report = new Report();
                report.setAnnonce(selected);
                report.setMotif(motif);
                report.setStatus("NOUVEAU");
                report.setDateReport(java.time.LocalDateTime.now());
                Response res = networkClient.send(new Request(CommandType.REPORT_ANNONCE, report, currentUser));
                if (res.isSuccess()) {
                    showInfo("Signalement enregistré");
                } else {
                    showError(res.getError());
                }
            } catch (Exception e) {
                showError("Erreur lors du signalement");
            }
        });
    }

    @FXML
    public void onListReports(ActionEvent event) {
        try {
            Response res = networkClient.send(new Request(CommandType.LIST_REPORTS, null, currentUser));
            if (!res.isSuccess()) {
                showError(res.getError());
                return;
            }
            if (res.getData() instanceof List<?> list) {
                StringBuilder sb = new StringBuilder();
                list.stream().filter(Report.class::isInstance)
                        .map(Report.class::cast)
                        .forEach(r -> sb.append("- [")
                                .append(r.getStatus()).append("] ")
                                .append(r.getMotif()).append(" (annonce=")
                                .append(r.getAnnonce() != null ? r.getAnnonce().getTitre() : "n/a")
                                .append(")\n"));
                showInfo(sb.length() == 0 ? "Aucun signalement." : sb.toString());
            }
        } catch (Exception e) {
            showError("Erreur lors de la récupération des signalements");
        }
    }

    private AnnonceFormResult openAnnonceForm(Annonce annonce) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/annonce_form.fxml"));
            Parent root = loader.load();
            AnnonceFormController controller = loader.getController();
            controller.init(networkClient, currentUser, categories, types, annonce);
            Stage dialog = new Stage();
            dialog.setTitle(annonce == null ? "Nouvelle annonce" : "Modifier l'annonce");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(annonceTable.getScene().getWindow());
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            dialog.setScene(scene);
            dialog.showAndWait();
            return controller.getResult();
        } catch (IOException e) {
            showError("Impossible d'ouvrir le formulaire");
            return AnnonceFormResult.CANCELLED;
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public enum AnnonceFormResult {
        SAVED,
        CANCELLED
    }
}
