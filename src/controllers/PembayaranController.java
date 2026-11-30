package controllers;

import app.App;
import java.io.IOException;
import java.time.LocalDate;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import models.UserSession;

public class PembayaranController {

    @FXML private Label bookingSummaryLabel;
    @FXML private Label totalAmountLabel;
    @FXML private Button tunaiBtn;
    @FXML private Button nonTunaiBtn;

    @FXML private VBox paymentDetailBox;
    @FXML private Label detailTitleLabel;
    @FXML private Label detailBodyLabel;
    @FXML private TextField senderNameField;
    @FXML private Button lanjutBtn;

    private String selectedMethod = null; // "TUNAI" atau "NONTUNAI"
    private boolean stepTwoShown = false;

    private static final String SELECTED_STYLE =
        "-fx-background-color: #245228; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-border-color: #245228; -fx-border-width: 1.5; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 7 16 7 16; -fx-cursor: hand;";
    private static final String UNSELECTED_STYLE =
        "-fx-background-color: white; -fx-text-fill: #1B431E; -fx-font-weight: bold; -fx-font-size: 12px; -fx-border-color: #245228; -fx-border-width: 1.5; -fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 7 16 7 16; -fx-cursor: hand;";

    @FXML
    public void initialize() {
        if (!UserSession.isLoggedIn()) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Masuk Diperlukan");
                alert.setHeaderText(null);
                alert.setContentText("Silakan masuk ke akun Anda terlebih dahulu untuk melakukan pembayaran.");
                alert.showAndWait();
                try {
                    App.setRoot("SignInPage");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            return;
        }

        String villaName = UserSession.getSelectedVillaName() != null ? UserSession.getSelectedVillaName() : "Dhyana Villa";
        long nights = UserSession.getBookingNights() > 0 ? UserSession.getBookingNights() : 1;
        long total = UserSession.getBookingTotalAmount() > 0 ? UserSession.getBookingTotalAmount() : 250000;

        bookingSummaryLabel.setText(villaName + "  •  " + nights + " malam");
        totalAmountLabel.setText("Rp " + String.format("%,d,00", total).replace(',', '.'));
    }

    @FXML
    private void handleSelectTunai() {
        selectedMethod = "TUNAI";
        tunaiBtn.setStyle(SELECTED_STYLE);
        nonTunaiBtn.setStyle(UNSELECTED_STYLE);

        stepTwoShown = false;
        paymentDetailBox.setVisible(false);
        paymentDetailBox.setManaged(false);
        lanjutBtn.setText("Lanjut");
    }

    @FXML
    private void handleSelectNonTunai() {
        selectedMethod = "NONTUNAI";
        nonTunaiBtn.setStyle(SELECTED_STYLE);
        tunaiBtn.setStyle(UNSELECTED_STYLE);

        stepTwoShown = false;
        paymentDetailBox.setVisible(false);
        paymentDetailBox.setManaged(false);
        lanjutBtn.setText("Lanjut");
    }

    @FXML
    private void handleLanjut() {
        if (selectedMethod == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Metode Belum Dipilih");
            alert.setHeaderText(null);
            alert.setContentText("Silakan pilih metode pembayaran (Tunai atau Non-tunai) terlebih dahulu.");
            alert.showAndWait();
            return;
        }

        if (!stepTwoShown) {
            stepTwoShown = true;
            paymentDetailBox.setVisible(true);
            paymentDetailBox.setManaged(true);

            if ("TUNAI".equals(selectedMethod)) {
                detailTitleLabel.setText("Pembayaran Tunai di Lokasi");
                detailBodyLabel.setText("Silakan lakukan pembayaran tunai langsung kepada Host saat check-in. Status pembayaran akan diperbarui oleh Host setelah uang diterima.");
                senderNameField.setVisible(false);
                senderNameField.setManaged(false);
                lanjutBtn.setText("Buat Pesanan");
            } else {
                UserSession.HostBankInfo bank = UserSession.getBankInfoByHomestayId(UserSession.getSelectedVillaId());
                String bankText = (bank != null)
                    ? "Bank " + bank.bankName + "  •  " + bank.bankAccount + "\na.n. " + bank.holderName
                    : "Rekening Host belum tersedia";

                detailTitleLabel.setText("Transfer ke Rekening Pemilik Villa");
                detailBodyLabel.setText(
                    bankText + "\n" +
                    "Harap transfer sesuai nominal total di atas. Status akan berubah menjadi 'Sudah Dibayar' setelah diverifikasi oleh Host."
                );
                senderNameField.setVisible(true);
                senderNameField.setManaged(true);
                lanjutBtn.setText("Ajukan Konfirmasi Transfer");
            }
            return;
        }

        LocalDate checkIn = UserSession.getBookingCheckIn() != null ? UserSession.getBookingCheckIn() : LocalDate.now().plusDays(1);
        LocalDate checkOut = UserSession.getBookingCheckOut() != null ? UserSession.getBookingCheckOut() : checkIn.plusDays(1);
        long nights = UserSession.getBookingNights() > 0 ? UserSession.getBookingNights() : 1;
        long total = UserSession.getBookingTotalAmount() > 0 ? UserSession.getBookingTotalAmount() : 250000;
        String sender = (senderNameField != null) ? senderNameField.getText().trim() : "";

        boolean saved = UserSession.createReservationWithPayment(
            UserSession.getSelectedVillaId(), checkIn, checkOut, nights, total, selectedMethod, sender
        );

        if (!saved) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Gagal Menyimpan");
            alert.setHeaderText(null);
            alert.setContentText("Terjadi kesalahan saat menyimpan reservasi ke database.");
            alert.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Reservasi Dibuat");
        alert.setHeaderText(null);
        alert.setContentText("Pesanan berhasil dibuat dengan status 'BELUM DIBAYAR'. Host akan memverifikasi pembayaran Anda secara manual.");
        alert.showAndWait();

        try {
            App.setRoot("ReservasiSaya");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        try {
            App.setRoot("DetailVilla");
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
        try {
            App.setRoot("ReservasiSaya");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleProfileClick() {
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