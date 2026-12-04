package controllers;

import app.App;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import models.UserSession;
import models.UserSession.ReservationRecord;

public class KelolaReservasiController {

    @FXML private Label totalPaidReservationsLabel;
    @FXML private FlowPane bookedRoomsSummaryPane;
    @FXML private VBox reservationsContainer;

    @FXML
    public void initialize() {
        refreshReservationsView();
    }

    private void refreshReservationsView() {
        List<ReservationRecord> allList = UserSession.getReservationsForCurrentHost();

        int paidCount = 0;
        Map<String, Integer> activeBookedRooms = new LinkedHashMap<>();

        for (ReservationRecord r : allList) {
            if (r.isPaid) {
                paidCount++;
            }
            if (!"Selesai".equalsIgnoreCase(r.status)) {
                activeBookedRooms.put(r.villaName, activeBookedRooms.getOrDefault(r.villaName, 0) + 1);
            }
        }

        if (totalPaidReservationsLabel != null) {
            totalPaidReservationsLabel.setText(String.valueOf(paidCount));
        }

        if (bookedRoomsSummaryPane != null) {
            bookedRoomsSummaryPane.getChildren().clear();
            if (activeBookedRooms.isEmpty()) {
                Label emptyChip = new Label("Belum ada kamar yang sedang direservasi.");
                emptyChip.setStyle("-fx-text-fill: rgba(255,255,255,0.8); -fx-font-size: 12px;");
                bookedRoomsSummaryPane.getChildren().add(emptyChip);
            } else {
                for (Map.Entry<String, Integer> entry : activeBookedRooms.entrySet()) {
                    Label chip = new Label(entry.getKey() + " • Sedang Dipesan");
                    chip.setStyle("-fx-background-color: white; -fx-text-fill: #163819; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 20; -fx-padding: 6 14 6 14;");
                    bookedRoomsSummaryPane.getChildren().add(chip);
                }
            }
        }

        if (reservationsContainer != null) {
            reservationsContainer.getChildren().clear();
            if (allList.isEmpty()) {
                VBox emptyCard = new VBox(8);
                emptyCard.setAlignment(Pos.CENTER);
                emptyCard.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-padding: 40;");

                Label emptyTitle = new Label("Belum ada reservasi masuk");
                emptyTitle.setStyle("-fx-text-fill: #163819; -fx-font-size: 18px; -fx-font-weight: bold;");

                Label emptyDesc = new Label("Reservasi dari tamu untuk properti Anda akan muncul di halaman ini.");
                emptyDesc.setStyle("-fx-text-fill: #666666; -fx-font-size: 13px;");

                emptyCard.getChildren().addAll(emptyTitle, emptyDesc);
                reservationsContainer.getChildren().add(emptyCard);
            } else {
                for (ReservationRecord record : allList) {
                    reservationsContainer.getChildren().add(createReservationCard(record));
                }
            }
        }
    }

    private VBox createReservationCard(ReservationRecord record) {
        VBox card = new VBox(14);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16;");
        card.setPadding(new Insets(20, 24, 20, 24));

        boolean isCompleted = "Selesai".equalsIgnoreCase(record.status);

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label codeLabel = new Label("Kode Pesanan: " + record.orderCode);
        codeLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 12px; -fx-font-weight: bold;");

        String metodeLabel = "NONTUNAI".equalsIgnoreCase(record.paymentMethod) ? "Non-Tunai (Transfer)" : "Tunai";
        Label methodBadge = new Label("Metode: " + metodeLabel);
        methodBadge.setStyle("-fx-background-color: #EEF2EE; -fx-text-fill: #1B431E; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 12; -fx-padding: 4 10 4 10;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label payStatusBadge = new Label(record.isPaid ? "Status Bayar: Sudah Dibayar" : "Status Bayar: Belum Dibayar");
        payStatusBadge.setStyle(record.isPaid
            ? "-fx-background-color: #E3F1E4; -fx-text-fill: #1B431E; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 12; -fx-padding: 4 12 4 12;"
            : "-fx-background-color: #FCE9E2; -fx-text-fill: #B84A27; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 12; -fx-padding: 4 12 4 12;");

        Label resStatusBadge = new Label("Reservasi: " + record.status);
        if (isCompleted) {
            resStatusBadge.setStyle("-fx-background-color: #E8EDE8; -fx-text-fill: #444444; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 12; -fx-padding: 4 12 4 12;");
        } else {
            resStatusBadge.setStyle("-fx-background-color: #FFF4DF; -fx-text-fill: #A66A00; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 12; -fx-padding: 4 12 4 12;");
        }

        topRow.getChildren().addAll(codeLabel, methodBadge, spacer, payStatusBadge, resStatusBadge);

        HBox bodyRow = new HBox(20);
        bodyRow.setAlignment(Pos.CENTER_LEFT);

        StackPane imageHolder = new StackPane();
        imageHolder.setMinSize(185, 130);
        imageHolder.setMaxSize(185, 130);
        imageHolder.setStyle("-fx-background-color: #E8EDE8; -fx-background-radius: 12;");

        Image img = UserSession.resolveVillaImage(record.imagePath, record.imageData);
        if (img != null) {
            ImageView imageView = new ImageView(img);
            imageView.setFitWidth(185);
            imageView.setFitHeight(130);
            imageView.setPreserveRatio(false);
            Rectangle clip = new Rectangle(185, 130);
            clip.setArcWidth(24);
            clip.setArcHeight(24);
            imageView.setClip(clip);
            imageHolder.getChildren().add(imageView);
        }

        VBox detailsBox = new VBox(5);
        HBox.setHgrow(detailsBox, Priority.ALWAYS);

        Label villaLabel = new Label("Kamar Direservasi: " + record.villaName);
        villaLabel.setStyle("-fx-text-fill: #163819; -fx-font-size: 18px; -fx-font-weight: bold;");

        String guestDisplay = record.guestFullName.isEmpty()
            ? (record.guestUsername.isEmpty() ? "Tamu Singgah" : record.guestUsername)
            : record.guestFullName + " (@" + record.guestUsername + ")";
        Label guestLabel = new Label("Pemesan: " + guestDisplay);
        guestLabel.setStyle("-fx-text-fill: #245228; -fx-font-size: 13px; -fx-font-weight: bold;");

        Label scheduleLabel = new Label("Jadwal Menginap: " + record.checkInText + "  →  " + record.checkOutText + " (" + record.durationText + ")");
        scheduleLabel.setStyle("-fx-text-fill: #222222; -fx-font-size: 12px; -fx-font-weight: bold;");

        Label addressLabel = new Label("Lokasi: " + record.location);
        addressLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 12px;");

        detailsBox.getChildren().addAll(villaLabel, guestLabel, scheduleLabel, addressLabel);

        if (record.senderName != null && !record.senderName.isEmpty()) {
            Label senderLabel = new Label("Rekening Pengirim: " + record.senderName);
            senderLabel.setStyle("-fx-text-fill: #1B431E; -fx-font-size: 12px; -fx-font-weight: bold;");
            detailsBox.getChildren().add(senderLabel);
        }

        VBox rightBox = new VBox(8);
        rightBox.setAlignment(Pos.CENTER_RIGHT);

        Label totalTitle = new Label("Total Pembayaran");
        totalTitle.setStyle("-fx-text-fill: #666666; -fx-font-size: 11px;");

        Label totalLabel = new Label(record.totalPriceText);
        totalLabel.setStyle("-fx-text-fill: #B84A27; -fx-font-size: 18px; -fx-font-weight: bold;");

        rightBox.getChildren().addAll(totalTitle, totalLabel);

        if (!record.isPaid && !isCompleted) {
            Button markPaidBtn = new Button("Tandai Sudah Dibayar");
            markPaidBtn.setStyle("-fx-background-color: #245228; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 18; -fx-padding: 7 16 7 16; -fx-cursor: hand;");
            markPaidBtn.setOnAction(e -> {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Konfirmasi Pembayaran");
                confirm.setHeaderText(null);
                confirm.setContentText("Ubah status pembayaran pesanan " + record.orderCode + " menjadi SUDAH DIBAYAR dan konfirmasi reservasi?");
                confirm.showAndWait().ifPresent(res -> {
                    if (res == ButtonType.OK) {
                        UserSession.updatePaymentStatus(record.idReservasi, record.idPembayaran, "SUDAH DIBAYAR");
                        refreshReservationsView();
                    }
                });
            });
            rightBox.getChildren().add(markPaidBtn);
        } else if (!isCompleted) {
            Button completeStayBtn = new Button("Selesaikan & Aktifkan Kamar");
            completeStayBtn.setStyle("-fx-background-color: #E8A838; -fx-text-fill: #163819; -fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 18; -fx-padding: 7 16 7 16; -fx-cursor: hand;");
            completeStayBtn.setOnAction(e -> {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Selesaikan Masa Inap");
                confirm.setHeaderText(null);
                confirm.setContentText("Tandai tamu pada pesanan " + record.orderCode + " sudah selesai menginap dan kembalikan " + record.villaName + " ke halaman Beranda tamu?");
                confirm.showAndWait().ifPresent(res -> {
                    if (res == ButtonType.OK) {
                        UserSession.updateReservationProgress(record.idReservasi, "Selesai");
                        refreshReservationsView();
                    }
                });
            });
            rightBox.getChildren().add(completeStayBtn);
        } else {
            Label activeAgainLabel = new Label("✓ Kamar kembali aktif di Beranda");
            activeAgainLabel.setStyle("-fx-text-fill: #245228; -fx-font-size: 11px; -fx-font-weight: bold;");
            rightBox.getChildren().add(activeAgainLabel);
        }

        bodyRow.getChildren().addAll(imageHolder, detailsBox, rightBox);
        card.getChildren().addAll(topRow, bodyRow);

        return card;
    }

    @FXML
    private void handleGoToKelolaHomestay() {
        try {
            App.setRoot("HostDashboard");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleProfileClick() {
        try {
            App.setRoot("HostProfilPage");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}