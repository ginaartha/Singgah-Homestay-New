package controllers;

import app.App;
import java.io.IOException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import models.UserSession;

public class LandingPageController {

    @FXML private Button homeButton;
    @FXML private Button searchRoomButton;
    @FXML private Button myReservationsButton;

    @FXML private HBox authButtonsBox;
    @FXML private Button registerButton;
    @FXML private Button loginButton;
    @FXML private Button profileButton;

    @FXML private ComboBox<String> locationComboBox;
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<String> guestComboBox;
    @FXML private Button checkAvailabilityButton;

    @FXML private FlowPane featuredVillasContainer;

    @FXML
    public void initialize() {
        updateNavbarState();
        loadFeaturedVillas();
    }

    private void updateNavbarState() {
        boolean loggedIn = UserSession.isLoggedIn();
        if (authButtonsBox != null) {
            authButtonsBox.setVisible(!loggedIn);
            authButtonsBox.setManaged(!loggedIn);
        }
        if (profileButton != null) {
            profileButton.setVisible(loggedIn);
            profileButton.setManaged(loggedIn);
        }
    }

    private void loadFeaturedVillas() {
        if (featuredVillasContainer == null) return;
        featuredVillasContainer.getChildren().clear();

        List<UserSession.VillaData> approvedVillas = UserSession.getApprovedVillas();
        if (approvedVillas.isEmpty()) {
            Label emptyLbl = new Label("Belum ada homestay terverifikasi saat ini.");
            emptyLbl.setStyle("-fx-text-fill: white; -fx-font-size: 15px;");
            featuredVillasContainer.getChildren().add(emptyLbl);
            return;
        }

        for (UserSession.VillaData villa : approvedVillas) {
            featuredVillasContainer.getChildren().add(createVillaCard(villa));
        }
    }

    private Image loadVillaImage(String path) {
        String target = (path != null && !path.isEmpty()) ? path : "/images/DhyanaVilla.png";
        try {
            if (target.startsWith("file:") || target.startsWith("http:") || target.startsWith("https:")) {
                return new Image(target);
            }
            var stream = getClass().getResourceAsStream(target);
            return stream != null ? new Image(stream) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private VBox createVillaCard(UserSession.VillaData villa) {
        VBox card = new VBox();
        card.setPrefWidth(300.0);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 12, 0.1, 0, 3);");

        StackPane imageWrapper = new StackPane();
        imageWrapper.setMinHeight(170.0);
        imageWrapper.setPrefHeight(170.0);
        imageWrapper.setStyle("-fx-background-color: #4A6F4D; -fx-background-radius: 16 16 0 0;");

        Image loaded = loadVillaImage(villa.imagePath);
        if (loaded != null) {
            ImageView imageView = new ImageView(loaded);
            imageView.setFitHeight(170.0);
            imageView.setFitWidth(300.0);
            imageView.setPickOnBounds(true);
            imageView.setPreserveRatio(false);
            imageWrapper.getChildren().add(imageView);
        }

        VBox body = new VBox(6.0);
        body.setPadding(new Insets(14.0, 18.0, 20.0, 18.0));

        Label areaLabel = new Label(villa.area);
        areaLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 11px;");

        Label nameLabel = new Label(villa.name);
        nameLabel.setStyle("-fx-text-fill: #1A1A1A; -fx-font-size: 18px; -fx-font-weight: bold;");

        Label facLabel = new Label(villa.facilities);
        facLabel.setStyle("-fx-text-fill: #777777; -fx-font-size: 11px;");

        HBox bottomRow = new HBox(8.0);
        bottomRow.setAlignment(Pos.CENTER_LEFT);
        bottomRow.setPadding(new Insets(8.0, 0, 0, 0));

        Label priceLabel = new Label(villa.priceText);
        priceLabel.setStyle("-fx-text-fill: #B84A27; -fx-font-size: 14px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button bookingBtn = new Button("Booking");
        bookingBtn.setStyle("-fx-background-color: #245228; -fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 6 16 6 16; -fx-cursor: hand;");
        bookingBtn.setOnAction(e -> {
            UserSession.setSelectedVilla(villa.id, villa.name, villa.fullAddress, villa.facilities, villa.pricePerNight, villa.imagePath);
            navigate("DetailVilla");
        });

        bottomRow.getChildren().addAll(priceLabel, spacer, bookingBtn);
        body.getChildren().addAll(areaLabel, nameLabel, facLabel, bottomRow);
        card.getChildren().addAll(imageWrapper, body);
        return card;
    }

    @FXML
    private void handleHome() {
        navigate("LandingPage");
    }

    @FXML
    private void handleSearchRoom() {
        UserSession.setSearchFilter(null, null, null);
        navigate("HasilPencarian");
    }

    @FXML
    private void handleMyReservations() {
        if (!UserSession.isLoggedIn()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Akses Terbatas");
            alert.setHeaderText(null);
            alert.setContentText("Silakan masuk terlebih dahulu untuk melihat Reservasi Saya.");
            alert.showAndWait();
            handleLogin();
            return;
        }
        navigate("ReservasiSaya");
    }

    @FXML
    private void handleRegister() {
        navigate("SignUpPage");
    }

    @FXML
    private void handleLogin() {
        navigate("SignInPage");
    }

    @FXML
    private void handleProfileClick() {
        if (!UserSession.isLoggedIn()) {
            handleLogin();
            return;
        }
        if ("HOST".equalsIgnoreCase(UserSession.getRole())) {
            navigate("HostProfilPage");
        } else if ("ADMIN".equalsIgnoreCase(UserSession.getRole())) {
            navigate("AdminProfilPage");
        } else {
            navigate("TamuProfilPage");
        }
    }

    @FXML
    private void handleCheckAvailability() {
        String loc = (locationComboBox != null) ? locationComboBox.getValue() : null;
        String date = (datePicker != null && datePicker.getValue() != null) ? datePicker.getValue().toString() : null;
        String guests = (guestComboBox != null) ? guestComboBox.getValue() : null;

        UserSession.setSearchFilter(loc, date, guests);
        navigate("HasilPencarian");
    }

    private void navigate(String fxml) {
        try {
            App.setRoot(fxml);
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Gagal membuka halaman");
            alert.setHeaderText(fxml);
            alert.setContentText(String.valueOf(e.getMessage()));
            alert.showAndWait();
        }
    }
}