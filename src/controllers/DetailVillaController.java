package controllers;

import app.App;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import models.DatabaseHelper;
import models.HomestayTidakTersediaException;
import models.TanggalReservasiTidakValidException;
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

        if (UserSession.getSelectedVillaName() != null) {
            villaNameLabel.setText(UserSession.getSelectedVillaName());
            villaAddressLabel.setText(UserSession.getSelectedVillaAddress());
            villaFacilitiesLabel.setText(UserSession.getSelectedVillaFacilities());
            pricePerNight = UserSession.getSelectedVillaPrice();
        }

        Image img = UserSession.resolveVillaImage(
            UserSession.getSelectedVillaImage(),
            UserSession.getSelectedVillaImageData()
        );
        if (img != null) {
            if (mainPhotoView != null) mainPhotoView.setImage(img);
            if (subPhoto1View != null) subPhoto1View.setImage(img);
            if (subPhoto2View != null) subPhoto2View.setImage(img);
            if (subPhoto3View != null) subPhoto3View.setImage(img);
        }

        LocalDate defaultIn = LocalDate.now().plusDays(1);
        if (UserSession.getSearchDate() != null && !UserSession.getSearchDate().isEmpty()) {
            try {
                LocalDate parsed = LocalDate.parse(UserSession.getSearchDate());
                if (!parsed.isBefore(LocalDate.now())) {
                    defaultIn = parsed;
                }
            } catch (Exception ignored) { }
        }
        checkInPicker.setValue(defaultIn);
        checkOutPicker.setValue(defaultIn.plusDays(1));

        checkInPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        checkOutPicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate minOut = checkInPicker.getValue() != null
                    ? checkInPicker.getValue().plusDays(1)
                    : LocalDate.now().plusDays(1);
                setDisable(empty || date.isBefore(minOut));
            }
        });

        checkInPicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && (checkOutPicker.getValue() == null || !checkOutPicker.getValue().isAfter(newVal))) {
                checkOutPicker.setValue(newVal.plusDays(1));
            }
            updatePriceDisplay();
        });

        checkOutPicker.valueProperty().addListener((obs, oldVal, newVal) -> updatePriceDisplay());

        updatePriceDisplay();
    }

    private void updatePriceDisplay() {
        String formattedUnit = String.format("%,d,00", pricePerNight).replace(',', '.');
        if (villaPriceLabel != null) {
            villaPriceLabel.setText("Rp" + formattedUnit);
        }
    }

    @FXML
    private void handlePilihKamar() {
        if (!UserSession.isLoggedIn()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Masuk Diperlukan");
            alert.setHeaderText(null);
            alert.setContentText("Silakan masuk ke akun Anda terlebih dahulu sebelum melakukan pemesanan.");
            alert.showAndWait();
            try {
                App.setRoot("SignInPage");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        LocalDate inDate = checkInPicker.getValue();
        LocalDate outDate = checkOutPicker.getValue();

        try {
            DatabaseHelper.validasiPemesanan(UserSession.getSelectedVillaId(), inDate, outDate);
        } catch (TanggalReservasiTidakValidException e) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Tanggal Tidak Valid");
            alert.setHeaderText(null);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            return;
        } catch (HomestayTidakTersediaException e) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Kamar Tidak Tersedia");
            alert.setHeaderText(null);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            try {
                App.setRoot("LandingPage");
            } catch (IOException ioEx) {
                ioEx.printStackTrace();
            }
            return;
        }

        long nights = ChronoUnit.DAYS.between(inDate, outDate);
        long total = nights * pricePerNight;
        String guests = UserSession.getSearchGuests() != null ? UserSession.getSearchGuests() : "2 tamu";

        UserSession.setActiveBooking(inDate, outDate, guests, nights, total);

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
        if (!UserSession.isLoggedIn()) return;
        try {
            if ("HOST".equalsIgnoreCase(UserSession.getRole())) {
                App.setRoot("HostProfilPage");
            } else if ("ADMIN".equalsIgnoreCase(UserSession.getRole())) {
                App.setRoot("AdminProfilPage");
            } else {
                App.setRoot("TamuProfilPage");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}