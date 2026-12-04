package controllers;

import app.App;
import java.io.IOException;
import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import models.UserSession;
import models.UserSession.HostBankInfo;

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

    private String selectedMethod = null;
    private boolean stepTwoShown = false;

    private static final String UNSELECTED_STYLE =
        "-fx-background-color: white; -fx-text-fill: #1B431E; -fx-font-weight: bold; " +
        "-fx-font-size: 12px; -fx-border-color: #245228; -fx-border-width: 1.5; " +
        "-fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 7 16 7 16; -fx-cursor: hand;";

    private static final String SELECTED_STYLE =
        "-fx-background-color: #245228; -fx-text-fill: white; -fx-font-weight: bold; " +
        "-fx-font-size: 12px; -fx-border-color: #245228; -fx-border-width: 1.5; " +
        "-fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 7 16 7 16; -fx-cursor: hand;";

    @FXML
    public void initialize() {
        String villaName = UserSession.getSelectedVillaName() != null
            ? UserSession.getSelectedVillaName()
            : "Dhyana Villa";
        long nights = UserSession.getBookingNights() > 0 ? UserSession.getBookingNights() : 1;
        long total = UserSession.getBookingTotalAmount() > 0 ? UserSession.getBookingTotalAmount() : 250000;

        bookingSummaryLabel.setText(villaName + " • " + nights + " malam");
        totalAmountLabel.setText("Rp " + String.format("%,d,00", total).replace(',', '.'));
    }

    @FXML
    private void handleSelectTunai() {
        selectedMethod = "TUNAI";
        stepTwoShown = false;
        tunaiBtn.setStyle(SELECTED_STYLE);
        nonTunaiBtn.setStyle(UNSELECTED_STYLE);
        hideDetailsBox();
        lanjutBtn.setText("Lanjut");
    }

    @FXML
    private void handleSelectNonTunai() {
        selectedMethod = "NONTUNAI";
        stepTwoShown = false;
        nonTunaiBtn.setStyle(SELECTED_STYLE);
        tunaiBtn.setStyle(UNSELECTED_STYLE);
        hideDetailsBox();
        lanjutBtn.setText("Lanjut");
    }

    private void hideDetailsBox() {
        paymentDetailBox.setVisible(false);
        paymentDetailBox.setManaged(false);
        senderNameField.setVisible(false);
        senderNameField.setManaged(false);
    }

    @FXML
    private void handleLanjut() {
        if (selectedMethod == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Metode Belum Dipilih");
            alert.setHeaderText(null);
            alert.setContentText("Silakan pilih metode pembayaran Tunai atau Non-tunai terlebih dahulu.");
            alert.showAndWait();
            return;
        }

        if (!stepTwoShown) {
            stepTwoShown = true;
            paymentDetailBox.setVisible(true);
            paymentDetailBox.setManaged(true);

            if ("TUNAI".equals(selectedMethod)) {
                detailTitleLabel.setText("Instruksi Pembayaran Tunai");
                detailBodyLabel.setText(
                    "Silakan lakukan pembayaran langsung di meja resepsionis saat check-in.\n" +
                    "Status awal pesanan adalah BELUM DIBAYAR hingga Host mengonfirmasi pembayaran Anda."
                );
                senderNameField.setVisible(false);
                senderNameField.setManaged(false);
                lanjutBtn.setText("Buat Pesanan");
            } else {
                HostBankInfo hostBank = UserSession.getBankInfoByHomestayId(UserSession.getSelectedVillaId());
                String bankText = (hostBank != null && hostBank.bankName != null && !hostBank.bankName.isEmpty())
                    ? hostBank.bankName + " - " + hostBank.bankAccount + " (a.n. " + hostBank.holderName + ")"
                    : "Belum diatur oleh Host (hubungi Host saat check-in)";

                detailTitleLabel.setText("Instruksi Pembayaran Non-Tunai (Transfer)");
                detailBodyLabel.setText(
                    "Rekening Tujuan Host:\n" +
                    bankText + "\n" +
                    "Setelah transfer, pesanan tercatat sebagai BELUM DIBAYAR hingga diverifikasi Host."
                );
                senderNameField.setVisible(true);
                senderNameField.setManaged(true);
                lanjutBtn.setText("Ajukan Konfirmasi Transfer");
            }
            return;
        }

        if (!UserSession.isHomestayAvailable(UserSession.getSelectedVillaId())) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Kamar Tidak Tersedia");
            alert.setHeaderText(null);
            alert.setContentText("Maaf, homestay ini baru saja dipesan oleh tamu lain.");
            alert.showAndWait();
            try {
                App.setRoot("LandingPage");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        LocalDate checkIn = UserSession.getBookingCheckIn() != null
            ? UserSession.getBookingCheckIn()
            : LocalDate.now().plusDays(1);
        LocalDate checkOut = UserSession.getBookingCheckOut() != null
            ? UserSession.getBookingCheckOut()
            : checkIn.plusDays(1);
        long nights = UserSession.getBookingNights() > 0 ? UserSession.getBookingNights() : 1;
        long totalAmount = UserSession.getBookingTotalAmount() > 0 ? UserSession.getBookingTotalAmount() : 250000;
        String senderName = "NONTUNAI".equals(selectedMethod) ? senderNameField.getText() : "";

        boolean saved = UserSession.createReservationWithPayment(
            UserSession.getSelectedVillaId(),
            checkIn,
            checkOut,
            nights,
            totalAmount,
            selectedMethod,
            senderName
        );

        if (!saved) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Gagal Memproses");
            alert.setHeaderText(null);
            alert.setContentText("Maaf, homestay ini sudah tidak tersedia atau terjadi kendala koneksi database.");
            alert.showAndWait();
            try {
                App.setRoot("LandingPage");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
        successAlert.setTitle("Pesanan Berhasil Dibuat");
        successAlert.setHeaderText(null);
        successAlert.setContentText(
            "Pesanan Anda telah dicatat dengan status BELUM DIBAYAR.\n" +
            "Host akan mengonfirmasi pembayaran Anda pada menu Kelola Reservasi."
        );
        successAlert.showAndWait();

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
        if (!UserSession.isLoggedIn()) return;
        try {
            App.setRoot("TamuProfilPage");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}