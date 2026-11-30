package controllers;

import app.App;
import java.io.IOException;
import java.util.Map;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import models.UserSession;

public class AdminDashboardController {

    @FXML private Label totalUsersLabel;
    @FXML private Label activeHomestayLabel;
    @FXML private Label pendingHomestayLabel;
    @FXML private VBox kabupatenStatsContainer;

    @FXML
    public void initialize() {
        if (!UserSession.isLoggedIn() || !"ADMIN".equalsIgnoreCase(UserSession.getRole())) {
            Platform.runLater(() -> {
                try {
                    App.setRoot("AdminSignInPage");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            return;
        }
        refreshDashboardData();
    }

    private void refreshDashboardData() {
        int totalUsers = UserSession.getTotalUsersCount();
        int activeCount = UserSession.getHomestayCountByStatus("APPROVED");
        int pendingCount = UserSession.getHomestayCountByStatus("PENDING");

        totalUsersLabel.setText(String.format("%,d", totalUsers).replace(',', '.'));
        activeHomestayLabel.setText(String.format("%,d", activeCount).replace(',', '.'));
        pendingHomestayLabel.setText(String.format("%,d", pendingCount).replace(',', '.'));

        kabupatenStatsContainer.getChildren().clear();
        Map<String, Integer> perKab = UserSession.getHomestayCountPerKabupaten();
        for (Map.Entry<String, Integer> entry : perKab.entrySet()) {
            HBox row = new HBox();
            row.setAlignment(Pos.CENTER_LEFT);

            Label nameLbl = new Label(entry.getKey());
            nameLbl.setStyle("-fx-text-fill: #333333; -fx-font-size: 15px;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label countLbl = new Label(String.valueOf(entry.getValue()));
            countLbl.setStyle("-fx-text-fill: #111111; -fx-font-size: 16px; -fx-font-weight: bold;");

            row.getChildren().addAll(nameLbl, spacer, countLbl);
            kabupatenStatsContainer.getChildren().add(row);
        }
    }

    @FXML
    private void handleDashboardNav() {
        refreshDashboardData();
    }

    @FXML
    private void handleGoToVerifikasi() {
        try {
            App.setRoot("AdminVerifikasiHomestay");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleProfileClick() {
        try {
            App.setRoot("AdminProfilPage");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}