package controllers;

import app.App;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import models.UserSession;

public class DetailVillaController {

    @FXML private HBox authButtonsBox;
    @FXML private Button profileButton;

    @FXML private ImageView mainPhotoView;
    @FXML private ImageView subPhoto1View;
    @FXML private ImageView subPhoto2View;
    @FXML private ImageView subPhoto3View;

    @FXML private Label villaNameLabel;
    @FXML private Label villaAddressLabel;
    @FXML private Label villaFacilitiesLabel;
    @FXML private Label villaPriceLabel;

    @FXML private DatePicker checkInPicker;
    @FXML private DatePicker checkOutPicker;
    @FXML private Label totalPriceLabel;

    private int pricePerNight = 250000;

    @FXML
    public void initialize() {
        boolean isLoggedIn = UserSession.isLoggedIn();
        if (authButtonsBox != null && profileButton != null) {
            authButtonsBox.setVisible(!isLoggedIn);
            authButtonsBox.setManaged(!isLoggedIn);

            profileButton.setVisible(isLoggedIn);
            profileButton.setManaged(isLoggedIn);
        }

        if (villaAddressLabel != null) {
            villaAddressLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.92); -fx-font-size: 15px; -fx-font-weight: bold; -fx-line-spacing: 4px;");
        }
        if (villaFacilitiesLabel != null) {
            villaFacilitiesLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.92); -fx-font-size: 15px; -fx-font-weight: bold; -fx-line-spacing: 4px;");
        }

        if (UserSession.getSelectedVillaName() != null) {
            if (villaNameLabel != null) villaNameLabel.setText(UserSession.getSelectedVillaName());
            if (villaAddressLabel != null) villaAddressLabel.setText(UserSession.getSelectedVillaAddress());
            if (villaFacilitiesLabel != null) villaFacilitiesLabel.setText(UserSession.getSelectedVillaFacilities());
            pricePerNight = UserSession.getSelectedVillaPrice();
            if (villaPriceLabel != null) {
                villaPriceLabel.setText("Rp" + String.format("%,d,00", pricePerNight).replace(',', '.'));
            }
        }

        applyVillaPhotos(UserSession.getSelectedVillaImage());

        if (checkInPicker != null && checkOutPicker != null) {
            checkInPicker.setValue(LocalDate.now().plusDays(1));
            checkOutPicker.setValue(LocalDate.now().plusDays(3));

            checkInPicker.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalPrice());
            checkOutPicker.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalPrice());
        }
        updateTotalPrice();
    }

    private void applyVillaPhotos(String imagePath) {
        Image img = loadImage(imagePath);
        if (img == null) {
            img = loadImage("/../images/DhyanaVilla.png");
        }
        if (img == null) {
            img = loadImage("../images/DhyanaVilla.png");
        }
        if (img == null) {
            return;
        }

        bindPhoto(mainPhotoView, img);
        bindPhoto(subPhoto1View, img);
        bindPhoto(subPhoto2View, img);
        bindPhoto(subPhoto3View, img);
    }

    private void bindPhoto(ImageView view, Image img) {
        if (view == null) {
            return;
        }
        view.setImage(img);
        view.setPreserveRatio(false);
        view.setSmooth(true);
        if (view.getParent() instanceof Region parent) {
            view.fitWidthProperty().bind(parent.widthProperty());
            view.fitHeightProperty().bind(parent.heightProperty());
        }
    }

    private Image loadImage(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        try {
            if (path.startsWith("file:") || path.startsWith("http:") || path.startsWith("https:")) {
                return new Image(path, false);
            }
            String normalized = path.startsWith("/") ? path : "/" + path;
            var url = getClass().getResource(normalized);
            if (url != null) {
                return new Image(url.toExternalForm(), false);
            }
            var stream = getClass().getResourceAsStream(normalized);
            return stream != null ? new Image(stream) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private void updateTotalPrice() {
        if (totalPriceLabel == null) {
            return;
        }
        LocalDate in = (checkInPicker != null) ? checkInPicker.getValue() : null;
        LocalDate out = (checkOutPicker != null) ? checkOutPicker.getValue() : null;
        if (in != null && out != null && out.isAfter(in)) {
            long nights = ChronoUnit.DAYS.between(in, out);
            long total = nights * pricePerNight;
            totalPriceLabel.setText("Rp " + String.format("%,d,00", total).replace(',', '.') + " (" + nights + " malam)");
        } else {
            totalPriceLabel.setText("Rp " + String.format("%,d,00", pricePerNight).replace(',', '.') + " (1 malam)");
        }
    }

    @FXML
    private void handlePilihKamar() {
        LocalDate checkIn = (checkInPicker != null) ? checkInPicker.getValue() : null;
        LocalDate checkOut = (checkOutPicker != null) ? checkOutPicker.getValue() : null;

        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Tanggal Tidak Valid");
            alert.setHeaderText(null);
            alert.setContentText("Tanggal Check-out harus setelah tanggal Check-in.");
            alert.showAndWait();
            return;
        }

        if (!UserSession.isLoggedIn()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Masuk Diperlukan");
            alert.setHeaderText(null);
            alert.setContentText("Silakan masuk ke akun Anda terlebih dahulu untuk melanjutkan pemesanan.");
            alert.showAndWait();
            try {
                App.setRoot("SignInPage");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        long total = nights * pricePerNight;
        String roomInfo = UserSession.getSelectedVillaFacilities() != null
            ? UserSession.getSelectedVillaFacilities()
            : "1 kamar";

        UserSession.setActiveBooking(checkIn, checkOut, roomInfo, nights, total);

        try {
            App.setRoot("Pembayaran");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleHome() {
        try {
            App.setRoot("LandingPage");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSearchRoom() {
        UserSession.setSearchFilter(null, null, null);
        try {
            App.setRoot("HasilPencarian");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleMyReservations() {
        if (!UserSession.isLoggedIn()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Masuk Diperlukan");
            alert.setHeaderText(null);
            alert.setContentText("Silakan masuk ke akun Anda terlebih dahulu untuk melihat Reservasi Saya.");
            alert.showAndWait();
            try {
                App.setRoot("SignInPage");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        try {
            App.setRoot("ReservasiSaya");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister() {
        try {
            App.setRoot("SignUpPage");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogin() {
        try {
            App.setRoot("SignInPage");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleProfileClick() {
        if (!UserSession.isLoggedIn()) {
            return;
        }
        try {
            String role = UserSession.getRole();
            if ("HOST".equalsIgnoreCase(role)) {
                App.setRoot("HostProfilPage");
            } else {
                App.setRoot("TamuProfilPage");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}