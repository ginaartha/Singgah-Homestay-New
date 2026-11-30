package controllers;

import app.App;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import models.UserSession;

public class DetailVillaController {

    @FXML private HBox authButtonsBox;
    @FXML private Button profileButton;

    @FXML private ImageView villaImageView;
    @FXML private Label villaNameLabel;
    @FXML private Label villaAddressLabel;
    @FXML private Label villaFacilitiesLabel;

    @FXML private DatePicker checkInPicker;
    @FXML private DatePicker checkOutPicker;
    @FXML private ComboBox<String> guestComboBox;

    @FXML private Label priceBreakdownLabel;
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

        if (UserSession.getSelectedVillaName() != null) {
            villaNameLabel.setText(UserSession.getSelectedVillaName());
            villaAddressLabel.setText(UserSession.getSelectedVillaAddress());
            villaFacilitiesLabel.setText(UserSession.getSelectedVillaFacilities());
            pricePerNight = UserSession.getSelectedVillaPrice();
        }

        if (villaImageView != null) {
            Image img = UserSession.resolveVillaImage(UserSession.getSelectedVillaImage(), UserSession.getSelectedVillaImageData());
            if (img != null) {
                villaImageView.setImage(img);
            }
        }

        guestComboBox.setItems(FXCollections.observableArrayList(
            "1 tamu", "2 tamu", "3 tamu", "4 tamu", "5 tamu"
        ));
        guestComboBox.setValue(
            UserSession.getSearchGuests() != null ? UserSession.getSearchGuests() : "2 tamu"
        );

        LocalDate defaultIn = LocalDate.now().plusDays(1);
        if (UserSession.getSearchDate() != null && !UserSession.getSearchDate().isEmpty()) {
            try {
                defaultIn = LocalDate.parse(UserSession.getSearchDate());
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
                LocalDate minOut = checkInPicker.getValue() != null ? checkInPicker.getValue().plusDays(1) : LocalDate.now().plusDays(1);
                setDisable(empty || date.isBefore(minOut));
            }
        });

        checkInPicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && (checkOutPicker.getValue() == null || !checkOutPicker.getValue().isAfter(newVal))) {
                checkOutPicker.setValue(newVal.plusDays(1));
            }
            recalculateTotal();
        });

        checkOutPicker.valueProperty().addListener((obs, oldVal, newVal) -> recalculateTotal());

        recalculateTotal();
    }

    private void recalculateTotal() {
        LocalDate inDate = checkInPicker.getValue();
        LocalDate outDate = checkOutPicker.getValue();

        long nights = 1;
        if (inDate != null && outDate != null && outDate.isAfter(inDate)) {
            nights = ChronoUnit.DAYS.between(inDate, outDate);
        }

        long total = nights * pricePerNight;
        String formattedUnit = String.format("%,d", pricePerNight).replace(',', '.');
        String formattedTotal = String.format("%,d,00", total).replace(',', '.');

        priceBreakdownLabel.setText("Rp " + formattedUnit + " x " + nights + " malam");
        totalPriceLabel.setText("Rp " + formattedTotal);
    }

    @FXML
    private void handleBookingNow() {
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

        if (inDate == null || outDate == null || !outDate.isAfter(inDate)) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Tanggal Tidak Valid");
            alert.setHeaderText(null);
            alert.setContentText("Tanggal check-out harus minimal 1 malam setelah tanggal check-in.");
            alert.showAndWait();
            return;
        }

        long nights = ChronoUnit.DAYS.between(inDate, outDate);
        long total = nights * pricePerNight;

        UserSession.setActiveBooking(inDate, outDate, guestComboBox.getValue(), nights, total);

        try {
            App.setRoot("Pembayaran");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        try {
            App.setRoot("HasilPencarian");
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
            if ("HOST".equalsIgnoreCase(UserSession.getRole())) {
                App.setRoot("HostProfilPage");
            } else {
                App.setRoot("TamuProfilPage");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}