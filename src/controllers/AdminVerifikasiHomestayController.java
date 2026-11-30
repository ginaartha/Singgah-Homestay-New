package controllers;

import app.App;
import java.io.IOException;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import models.UserSession;

public class AdminVerifikasiHomestayController {

    @FXML private Label subtitleLabel;
    @FXML private VBox pendingListContainer;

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
        loadPendingHomestays();
    }

    private void loadPendingHomestays() {
        pendingListContainer.getChildren().clear();
        List<UserSession.VillaData> pendingList = UserSession.getPendingVillas();
        subtitleLabel.setText("Menunggu verifikasi: " + pendingList.size() + " pengajuan homestay dari Host");

        if (pendingList.isEmpty()) {
            VBox emptyBox = new VBox(6.0);
            emptyBox.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 16; -fx-padding: 28;");
            Label title = new Label("Semua homestay sudah diverifikasi");
            title.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold;");
            Label desc = new Label("Belum ada pengajuan homestay baru dari Host yang menunggu persetujuan.");
            desc.setStyle("-fx-text-fill: rgba(255,255,255,0.82); -fx-font-size: 13px;");
            emptyBox.getChildren().addAll(title, desc);
            pendingListContainer.getChildren().add(emptyBox);
            return;
        }

        for (UserSession.VillaData villa : pendingList) {
            pendingListContainer.getChildren().add(createPendingCard(villa));
        }
    }

    private HBox createPendingCard(UserSession.VillaData villa) {
        HBox card = new HBox(20.0);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18.0, 24.0, 18.0, 24.0));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 12, 0.1, 0, 3);");

        StackPane imgWrap = new StackPane();
        imgWrap.setMinSize(175.0, 125.0);
        imgWrap.setMaxSize(175.0, 125.0);
        imgWrap.setStyle("-fx-background-color: #4A6F4D; -fx-background-radius: 12;");
        Image img = UserSession.resolveVillaImage(villa.imagePath, villa.imageData);
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(175.0);
            iv.setFitHeight(125.0);
            iv.setPreserveRatio(false);
            imgWrap.getChildren().add(iv);
        }

        VBox info = new VBox(5.0);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label hostBadge = new Label("Diajukan oleh Host: " + villa.hostName + "  •  " + villa.area);
        hostBadge.setStyle("-fx-text-fill: #8A5300; -fx-background-color: #FFF4DF; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 10 4 10; -fx-background-radius: 12;");

        Label nameLbl = new Label(villa.name);
        nameLbl.setStyle("-fx-text-fill: #1A1A1A; -fx-font-size: 19px; -fx-font-weight: bold;");

        Label addrLbl = new Label("Alamat: " + villa.fullAddress);
        addrLbl.setStyle("-fx-text-fill: #555555; -fx-font-size: 12px;");
        addrLbl.setWrapText(true);

        Label facLbl = new Label("Fasilitas: " + villa.facilities);
        facLbl.setStyle("-fx-text-fill: #666666; -fx-font-size: 12px;");

        Label priceLbl = new Label(villa.priceText);
        priceLbl.setStyle("-fx-text-fill: #B84A27; -fx-font-size: 15px; -fx-font-weight: bold;");

        info.getChildren().addAll(hostBadge, nameLbl, addrLbl, facLbl, priceLbl);

        VBox actions = new VBox(10.0);
        actions.setAlignment(Pos.CENTER_RIGHT);

        Button approveBtn = new Button("Terima (Approve)");
        approveBtn.setPrefWidth(145.0);
        approveBtn.setStyle("-fx-background-color: #245228; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 20; -fx-padding: 9 16 9 16; -fx-cursor: hand;");
        approveBtn.setOnAction(e -> {
            if (UserSession.verifyHomestay(villa.id, "APPROVED")) {
                showAlert(Alert.AlertType.INFORMATION, "Homestay Disetujui",
                    villa.name + " telah disetujui dan sekarang tampil di listing Host serta halaman Tamu.");
                loadPendingHomestays();
            }
        });

        Button rejectBtn = new Button("Tolak");
        rejectBtn.setPrefWidth(145.0);
        rejectBtn.setStyle("-fx-background-color: #B84A27; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 20; -fx-padding: 8 16 8 16; -fx-cursor: hand;");
        rejectBtn.setOnAction(e -> {
            if (UserSession.verifyHomestay(villa.id, "REJECTED")) {
                showAlert(Alert.AlertType.INFORMATION, "Homestay Ditolak",
                    "Pengajuan " + villa.name + " telah ditolak.");
                loadPendingHomestays();
            }
        });

        actions.getChildren().addAll(approveBtn, rejectBtn);
        card.getChildren().addAll(imgWrap, info, actions);
        return card;
    }

    @FXML
    private void handleRefresh() {
        loadPendingHomestays();
    }

    @FXML
    private void handleGoToDashboard() {
        try {
            App.setRoot("AdminDashboard");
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

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}