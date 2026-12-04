package models;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.scene.image.Image;

public class UserSession {

    public static class Account {
        public int idUser;
        public String username;
        public String fullName;
        public String email;
        public String password;
        public String phone;
        public String role;
        public int idRekening;
        public String bankName;
        public String bankAccount;
        public String bankHolderName;

        public Account(int idUser, String username, String fullName, String email, String password,
                       String phone, String role, int idRekening, String bankName, String bankAccount, String bankHolderName) {
            this.idUser = idUser;
            this.username = username;
            this.fullName = fullName;
            this.email = email;
            this.password = password;
            this.phone = phone;
            this.role = role;
            this.idRekening = idRekening;
            this.bankName = bankName != null ? bankName : "";
            this.bankAccount = bankAccount != null ? bankAccount : "";
            this.bankHolderName = bankHolderName != null ? bankHolderName : fullName;
        }
    }

    private static Account currentUser = null;
    private static boolean loggedIn = false;

    private static String searchLocation;
    private static String searchDate;
    private static String searchGuests;

    private static int selectedVillaId;
    private static String selectedVillaName;
    private static String selectedVillaAddress;
    private static String selectedVillaFacilities;
    private static int selectedVillaPrice;
    private static String selectedVillaImage;
    private static byte[] selectedVillaImageData;

    private static LocalDate bookingCheckIn;
    private static LocalDate bookingCheckOut;
    private static String bookingGuests;
    private static long bookingNights;
    private static long bookingTotalAmount;

    public static class VillaData {
        public int id;
        public int idPemilik;
        public String hostName;
        public String name;
        public String area;
        public String regency;
        public String fullAddress;
        public int maxGuests;
        public String facilities;
        public int pricePerNight;
        public String priceText;
        public String imagePath;
        public byte[] imageData;
        public String statusVerifikasi;

        public VillaData(int id, int idPemilik, String hostName, String name, String area, String regency,
                         String fullAddress, int maxGuests, String facilities, int pricePerNight,
                         String priceText, String imagePath, byte[] imageData, String statusVerifikasi) {
            this.id = id;
            this.idPemilik = idPemilik;
            this.hostName = hostName;
            this.name = name;
            this.area = area;
            this.regency = regency;
            this.fullAddress = fullAddress;
            this.maxGuests = maxGuests;
            this.facilities = facilities;
            this.pricePerNight = pricePerNight;
            this.priceText = priceText;
            this.imagePath = imagePath;
            this.imageData = imageData;
            this.statusVerifikasi = statusVerifikasi;
        }
    }

    public static class HostBankInfo {
        public int idRekening;
        public String bankName;
        public String bankAccount;
        public String holderName;

        public HostBankInfo(int idRekening, String bankName, String bankAccount, String holderName) {
            this.idRekening = idRekening;
            this.bankName = bankName;
            this.bankAccount = bankAccount;
            this.holderName = holderName;
        }
    }

    public static class ReservationRecord {
        public int idReservasi;
        public int idPembayaran;
        public String orderCode;
        public String status;
        public String paymentStatus;
        public String paymentMethod;
        public String senderName;
        public String villaName;
        public String location;
        public String roomSummary;
        public String checkInText;
        public String checkOutText;
        public String durationText;
        public String totalPriceText;
        public String paymentNote;
        public String imagePath;
        public byte[] imageData;
        public String guestUsername;
        public String guestFullName;
        public boolean isPaid;

        public ReservationRecord(int idReservasi, int idPembayaran, String orderCode, String status,
                                 String paymentStatus, String paymentMethod, String senderName,
                                 String villaName, String location, String roomSummary,
                                 String checkInText, String checkOutText, String durationText,
                                 String totalPriceText, String paymentNote, String imagePath,
                                 byte[] imageData, String guestUsername, String guestFullName) {
            this.idReservasi = idReservasi;
            this.idPembayaran = idPembayaran;
            this.orderCode = orderCode;
            this.status = status;
            this.paymentStatus = paymentStatus != null ? paymentStatus : "BELUM DIBAYAR";
            this.paymentMethod = paymentMethod != null ? paymentMethod : "TUNAI";
            this.senderName = senderName != null ? senderName : "";
            this.villaName = villaName;
            this.location = location;
            this.roomSummary = roomSummary;
            this.checkInText = checkInText;
            this.checkOutText = checkOutText;
            this.durationText = durationText;
            this.totalPriceText = totalPriceText;
            this.paymentNote = paymentNote;
            this.imagePath = imagePath;
            this.imageData = imageData;
            this.guestUsername = guestUsername != null ? guestUsername : "";
            this.guestFullName = guestFullName != null ? guestFullName : "";
            this.isPaid = "SUDAH DIBAYAR".equalsIgnoreCase(this.paymentStatus);
        }
    }

    public static byte[] readFileBytes(File file) {
        if (file == null || !file.exists()) return null;
        try {
            return Files.readAllBytes(file.toPath());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Image resolveVillaImage(String path, byte[] imageData) {
        try {
            if (imageData != null && imageData.length > 0) {
                return new Image(new ByteArrayInputStream(imageData));
            }
            String target = (path != null && !path.isEmpty() && path.startsWith("/"))
                ? path
                : "/images/DhyanaVilla.png";
            var stream = UserSession.class.getResourceAsStream(target);
            if (stream != null) {
                return new Image(stream);
            }
            var fallback = UserSession.class.getResourceAsStream("/images/DhyanaVilla.png");
            return fallback != null ? new Image(fallback) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static int getOrCreateKabupatenId(Connection conn, String namaKabupaten) throws SQLException {
        String selectSql = "SELECT id_kabupaten FROM kabupaten WHERE LOWER(nama_kabupaten) = LOWER(?)";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, namaKabupaten.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_kabupaten");
                }
            }
        }
        String insertSql = "INSERT INTO kabupaten (nama_kabupaten) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, namaKabupaten.trim());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 1;
    }

    private static VillaData mapVillaRow(ResultSet rs) throws SQLException {
        int price = rs.getInt("harga_per_malam");
        String regency = rs.getString("nama_kabupaten");
        String priceText = "Rp " + String.format("%,d,00", price).replace(',', '.') + "/malam";
        return new VillaData(
            rs.getInt("id_homestay"),
            rs.getInt("id_pemilik"),
            rs.getString("host_name"),
            rs.getString("nama_homestay"),
            regency + ", Bali",
            regency,
            rs.getString("alamat_lengkap"),
            rs.getInt("kapasitas_tamu"),
            rs.getString("fasilitas"),
            price,
            priceText,
            rs.getString("image_path"),
            rs.getBytes("image_data"),
            rs.getString("status_verifikasi")
        );
    }

    public static boolean isHomestayAvailable(int idHomestay) {
        String sql = "SELECT COUNT(*) FROM reservasi " +
                     "WHERE id_homestay = ? AND status_reservasi IN ('Menunggu Pembayaran', 'Terkonfirmasi')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idHomestay);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static List<VillaData> getApprovedVillas() {
        List<VillaData> list = new ArrayList<>();
        String sql = "SELECT h.*, k.nama_kabupaten, u.nama_lengkap AS host_name " +
                     "FROM homestay h " +
                     "JOIN kabupaten k ON h.id_kabupaten = k.id_kabupaten " +
                     "JOIN users u ON h.id_pemilik = u.id_user " +
                     "WHERE h.status_verifikasi = 'APPROVED' " +
                     "AND NOT EXISTS (" +
                     "    SELECT 1 FROM reservasi r " +
                     "    WHERE r.id_homestay = h.id_homestay " +
                     "    AND r.status_reservasi IN ('Menunggu Pembayaran', 'Terkonfirmasi')" +
                     ") " +
                     "ORDER BY h.id_homestay ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapVillaRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<VillaData> getApprovedVillasByCurrentHost() {
        List<VillaData> list = new ArrayList<>();
        if (currentUser == null) return list;
        String sql = "SELECT h.*, k.nama_kabupaten, u.nama_lengkap AS host_name " +
                     "FROM homestay h " +
                     "JOIN kabupaten k ON h.id_kabupaten = k.id_kabupaten " +
                     "JOIN users u ON h.id_pemilik = u.id_user " +
                     "WHERE h.id_pemilik = ? AND h.status_verifikasi = 'APPROVED' " +
                     "ORDER BY h.id_homestay DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, currentUser.idUser);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapVillaRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static int getPendingCountByCurrentHost() {
        if (currentUser == null) return 0;
        String sql = "SELECT COUNT(*) FROM homestay WHERE id_pemilik = ? AND status_verifikasi = 'PENDING'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, currentUser.idUser);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static List<VillaData> getPendingVillas() {
        List<VillaData> list = new ArrayList<>();
        String sql = "SELECT h.*, k.nama_kabupaten, u.nama_lengkap AS host_name " +
                     "FROM homestay h " +
                     "JOIN kabupaten k ON h.id_kabupaten = k.id_kabupaten " +
                     "JOIN users u ON h.id_pemilik = u.id_user " +
                     "WHERE h.status_verifikasi = 'PENDING' " +
                     "ORDER BY h.id_homestay ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapVillaRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void addVilla(String name, String regency, String address, int maxGuests,
                                String facilities, int pricePerNight, String imageName, byte[] imageData) {
        if (currentUser == null) return;
        String sql = "INSERT INTO homestay (id_pemilik, id_kabupaten, nama_homestay, alamat_lengkap, kapasitas_tamu, fasilitas, harga_per_malam, image_path, image_data, status_verifikasi) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";
        try (Connection conn = DatabaseConnection.getConnection()) {
            int kabId = getOrCreateKabupatenId(conn, regency);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, currentUser.idUser);
                stmt.setInt(2, kabId);
                stmt.setString(3, name);
                stmt.setString(4, address);
                stmt.setInt(5, maxGuests);
                stmt.setString(6, facilities);
                stmt.setInt(7, pricePerNight);
                stmt.setString(8, imageName != null ? imageName : "");
                if (imageData != null && imageData.length > 0) {
                    stmt.setBytes(9, imageData);
                } else {
                    stmt.setNull(9, Types.LONGVARBINARY);
                }
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateVillaById(int idHomestay, String name, String regency, String address,
                                       int maxGuests, String facilities, int pricePerNight,
                                       String imageName, byte[] imageData) {
        String sql = "UPDATE homestay SET id_kabupaten=?, nama_homestay=?, alamat_lengkap=?, kapasitas_tamu=?, fasilitas=?, harga_per_malam=?, image_path=?, image_data=? WHERE id_homestay=?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            int kabId = getOrCreateKabupatenId(conn, regency);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, kabId);
                stmt.setString(2, name);
                stmt.setString(3, address);
                stmt.setInt(4, maxGuests);
                stmt.setString(5, facilities);
                stmt.setInt(6, pricePerNight);
                stmt.setString(7, imageName != null ? imageName : "");
                if (imageData != null && imageData.length > 0) {
                    stmt.setBytes(8, imageData);
                } else {
                    stmt.setNull(8, Types.LONGVARBINARY);
                }
                stmt.setInt(9, idHomestay);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean verifyHomestay(int idHomestay, String newStatus) {
        if (currentUser == null) return false;
        String sql = "UPDATE homestay SET status_verifikasi = ?, id_admin = ? WHERE id_homestay = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus.toUpperCase());
            stmt.setInt(2, currentUser.idUser);
            stmt.setInt(3, idHomestay);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static HostBankInfo getBankInfoByHomestayId(int idHomestay) {
        String sql = "SELECT r.id_rekening, r.nama_bank, r.nomor_rekening, r.nama_rekening " +
                     "FROM homestay h " +
                     "JOIN rekening r ON h.id_pemilik = r.id_pemilik " +
                     "WHERE h.id_homestay = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idHomestay);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new HostBankInfo(
                        rs.getInt("id_rekening"),
                        rs.getString("nama_bank"),
                        rs.getString("nomor_rekening"),
                        rs.getString("nama_rekening")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static int getTotalUsersCount() {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static int getHomestayCountByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM homestay WHERE status_verifikasi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static Map<String, Integer> getHomestayCountPerKabupaten() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        String sql = "SELECT k.nama_kabupaten, COUNT(h.id_homestay) AS jumlah " +
                     "FROM kabupaten k " +
                     "LEFT JOIN homestay h ON k.id_kabupaten = h.id_kabupaten AND h.status_verifikasi = 'APPROVED' " +
                     "GROUP BY k.id_kabupaten, k.nama_kabupaten " +
                     "ORDER BY jumlah DESC, k.nama_kabupaten ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                stats.put(rs.getString("nama_kabupaten"), rs.getInt("jumlah"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    public static boolean createReservationWithPayment(int idHomestay, LocalDate checkIn, LocalDate checkOut,
                                                       long nights, long totalBayar, String metode, String senderName) {
        if (currentUser == null) return false;
        if (!isHomestayAvailable(idHomestay)) {
            return false;
        }
        String orderCode = "SGH-" + (100000 + (int) (Math.random() * 900000));
        HostBankInfo bankInfo = getBankInfoByHomestayId(idHomestay);

        String sqlRes = "INSERT INTO reservasi (kode_pesanan, id_tamu, id_homestay, tanggal_checkin, tanggal_checkout, durasi_malam, total_bayar, status_reservasi) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, 'Menunggu Pembayaran')";
        String sqlPay = "INSERT INTO pembayaran (id_reservasi, id_rekening, tanggal_bayar, total_bayar, metode, nama_pengirim, status_pembayaran) " +
                        "VALUES (?, ?, NULL, ?, ?, ?, 'BELUM DIBAYAR')";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psRes = conn.prepareStatement(sqlRes, Statement.RETURN_GENERATED_KEYS)) {
                psRes.setString(1, orderCode);
                psRes.setInt(2, currentUser.idUser);
                psRes.setInt(3, idHomestay);
                psRes.setDate(4, Date.valueOf(checkIn));
                psRes.setDate(5, Date.valueOf(checkOut));
                psRes.setInt(6, (int) nights);
                psRes.setLong(7, totalBayar);
                psRes.executeUpdate();

                int generatedResId = 0;
                try (ResultSet rsKeys = psRes.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        generatedResId = rsKeys.getInt(1);
                    }
                }

                try (PreparedStatement psPay = conn.prepareStatement(sqlPay)) {
                    psPay.setInt(1, generatedResId);
                    if ("NONTUNAI".equalsIgnoreCase(metode) && bankInfo != null) {
                        psPay.setInt(2, bankInfo.idRekening);
                    } else {
                        psPay.setNull(2, Types.INTEGER);
                    }
                    psPay.setLong(3, totalBayar);
                    psPay.setString(4, metode.toUpperCase());
                    psPay.setString(5, senderName != null ? senderName.trim() : "");
                    psPay.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static ReservationRecord mapReservationRow(ResultSet rs) throws SQLException {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.of("id", "ID"));
        LocalDate inDate = rs.getDate("tanggal_checkin").toLocalDate();
        LocalDate outDate = rs.getDate("tanggal_checkout").toLocalDate();
        int nights = rs.getInt("durasi_malam");
        long total = rs.getLong("total_bayar");
        String metode = rs.getString("metode");
        String statusBayar = rs.getString("status_pembayaran");
        String metodeText = "NONTUNAI".equalsIgnoreCase(metode) ? "Non-Tunai (Transfer)" : "Tunai di Lokasi";
        String paymentNote = metodeText + " • " + nights + " malam";

        return new ReservationRecord(
            rs.getInt("id_reservasi"),
            rs.getInt("id_pembayaran"),
            rs.getString("kode_pesanan"),
            rs.getString("status_reservasi"),
            statusBayar,
            metode,
            rs.getString("nama_pengirim"),
            rs.getString("nama_homestay"),
            rs.getString("alamat_lengkap"),
            rs.getString("fasilitas"),
            inDate.format(fmt),
            outDate.format(fmt),
            nights + " malam",
            "Rp " + String.format("%,d", total).replace(',', '.'),
            paymentNote,
            rs.getString("image_path"),
            rs.getBytes("image_data"),
            rs.getString("guest_username"),
            rs.getString("guest_fullname")
        );
    }

    public static List<ReservationRecord> getCurrentGuestReservations() {
        List<ReservationRecord> list = new ArrayList<>();
        if (currentUser == null) return list;
        String sql = "SELECT r.*, p.id_pembayaran, p.metode, p.status_pembayaran, p.nama_pengirim, " +
                     "h.nama_homestay, h.alamat_lengkap, h.fasilitas, h.image_path, h.image_data, " +
                     "u.username AS guest_username, u.nama_lengkap AS guest_fullname " +
                     "FROM reservasi r " +
                     "JOIN pembayaran p ON r.id_reservasi = p.id_reservasi " +
                     "JOIN homestay h ON r.id_homestay = h.id_homestay " +
                     "JOIN users u ON r.id_tamu = u.id_user " +
                     "WHERE r.id_tamu = ? " +
                     "ORDER BY r.id_reservasi DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, currentUser.idUser);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapReservationRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<ReservationRecord> getReservationsForCurrentHost() {
        List<ReservationRecord> list = new ArrayList<>();
        if (currentUser == null) return list;
        String sql = "SELECT r.*, p.id_pembayaran, p.metode, p.status_pembayaran, p.nama_pengirim, " +
                     "h.nama_homestay, h.alamat_lengkap, h.fasilitas, h.image_path, h.image_data, " +
                     "u.username AS guest_username, u.nama_lengkap AS guest_fullname " +
                     "FROM reservasi r " +
                     "JOIN pembayaran p ON r.id_reservasi = p.id_reservasi " +
                     "JOIN homestay h ON r.id_homestay = h.id_homestay " +
                     "JOIN users u ON r.id_tamu = u.id_user " +
                     "WHERE h.id_pemilik = ? " +
                     "ORDER BY r.id_reservasi DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, currentUser.idUser);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapReservationRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean updatePaymentStatus(int idReservasi, int idPembayaran, String newPaymentStatus) {
        boolean isPaid = "SUDAH DIBAYAR".equalsIgnoreCase(newPaymentStatus);
        String sqlPay = "UPDATE pembayaran SET status_pembayaran = ?, tanggal_bayar = ? WHERE id_pembayaran = ?";
        String sqlRes = "UPDATE reservasi SET status_reservasi = ? WHERE id_reservasi = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psPay = conn.prepareStatement(sqlPay);
                 PreparedStatement psRes = conn.prepareStatement(sqlRes)) {
                psPay.setString(1, isPaid ? "SUDAH DIBAYAR" : "BELUM DIBAYAR");
                if (isPaid) {
                    psPay.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                } else {
                    psPay.setNull(2, Types.TIMESTAMP);
                }
                psPay.setInt(3, idPembayaran);
                psPay.executeUpdate();

                psRes.setString(1, isPaid ? "Terkonfirmasi" : "Menunggu Pembayaran");
                psRes.setInt(2, idReservasi);
                psRes.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateReservationProgress(int idReservasi, String newStatus) {
        String sql = "UPDATE reservasi SET status_reservasi = ? WHERE id_reservasi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, idReservasi);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isUsernameOrEmailTaken(String username, String email) {
        String sql = "SELECT id_user FROM users WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            stmt.setString(2, email.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return true;
        }
    }

    public static boolean registerUser(String username, String fullName, String email, String password, String phone) {
        return registerAccount(username, fullName, email, password, phone, "GUEST", "", "");
    }

    public static boolean registerAccount(String username, String fullName, String email, String password, String phone,
                                          String role, String bankName, String bankAccount) {
        if (isUsernameOrEmailTaken(username, email)) {
            return false;
        }
        String sqlUser = "INSERT INTO users (username, nama_lengkap, email, password, no_telepon, role) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlRek = "INSERT INTO rekening (id_pemilik, nama_bank, nomor_rekening, nama_rekening) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, username.trim());
                stmt.setString(2, fullName.trim());
                stmt.setString(3, email.trim());
                stmt.setString(4, password);
                stmt.setString(5, phone.trim());
                stmt.setString(6, role.toUpperCase());
                stmt.executeUpdate();

                int newUserId = 0;
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) newUserId = rs.getInt(1);
                }

                if ("HOST".equalsIgnoreCase(role) && newUserId > 0) {
                    try (PreparedStatement psRek = conn.prepareStatement(sqlRek)) {
                        psRek.setInt(1, newUserId);
                        psRek.setString(2, bankName.trim());
                        psRek.setString(3, bankAccount.trim());
                        psRek.setString(4, fullName.trim());
                        psRek.executeUpdate();
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean authenticateWithRole(String identifier, String inputPassword, String requiredRole) {
        if (identifier == null || inputPassword == null) return false;
        String sql = "SELECT u.*, r.id_rekening, r.nama_bank, r.nomor_rekening, r.nama_rekening " +
                     "FROM users u " +
                     "LEFT JOIN rekening r ON u.id_user = r.id_pemilik " +
                     "WHERE (LOWER(u.username) = LOWER(?) OR LOWER(u.email) = LOWER(?)) " +
                     "AND u.password = ? AND UPPER(u.role) = UPPER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String id = identifier.trim();
            stmt.setString(1, id);
            stmt.setString(2, id);
            stmt.setString(3, inputPassword);
            stmt.setString(4, requiredRole);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    currentUser = new Account(
                        rs.getInt("id_user"),
                        rs.getString("username"),
                        rs.getString("nama_lengkap"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("no_telepon"),
                        rs.getString("role"),
                        rs.getInt("id_rekening"),
                        rs.getString("nama_bank"),
                        rs.getString("nomor_rekening"),
                        rs.getString("nama_rekening")
                    );
                    loggedIn = true;
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean updateCurrentUserProfile(String fullName, String email, String phone,
                                                   String bankName, String bankAccount) {
        if (currentUser == null) return false;
        String sqlUser = "UPDATE users SET nama_lengkap=?, email=?, no_telepon=? WHERE id_user=?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sqlUser)) {
                stmt.setString(1, fullName.trim());
                stmt.setString(2, email.trim());
                stmt.setString(3, phone.trim());
                stmt.setInt(4, currentUser.idUser);
                stmt.executeUpdate();

                if ("HOST".equalsIgnoreCase(currentUser.role) && bankName != null && bankAccount != null) {
                    if (currentUser.idRekening > 0) {
                        String sqlUpdRek = "UPDATE rekening SET nama_bank=?, nomor_rekening=?, nama_rekening=? WHERE id_pemilik=?";
                        try (PreparedStatement psRek = conn.prepareStatement(sqlUpdRek)) {
                            psRek.setString(1, bankName.trim());
                            psRek.setString(2, bankAccount.trim());
                            psRek.setString(3, fullName.trim());
                            psRek.setInt(4, currentUser.idUser);
                            psRek.executeUpdate();
                        }
                    } else {
                        String sqlInsRek = "INSERT INTO rekening (id_pemilik, nama_bank, nomor_rekening, nama_rekening) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement psRek = conn.prepareStatement(sqlInsRek, Statement.RETURN_GENERATED_KEYS)) {
                            psRek.setInt(1, currentUser.idUser);
                            psRek.setString(2, bankName.trim());
                            psRek.setString(3, bankAccount.trim());
                            psRek.setString(4, fullName.trim());
                            psRek.executeUpdate();
                            try (ResultSet rs = psRek.getGeneratedKeys()) {
                                if (rs.next()) currentUser.idRekening = rs.getInt(1);
                            }
                        }
                    }
                    currentUser.bankName = bankName.trim();
                    currentUser.bankAccount = bankAccount.trim();
                }

                conn.commit();
                currentUser.fullName = fullName.trim();
                currentUser.email = email.trim();
                currentUser.phone = phone.trim();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isLoggedIn() { return loggedIn && currentUser != null; }
    public static int getUserId() { return currentUser != null ? currentUser.idUser : 0; }
    public static String getUsername() { return currentUser != null ? currentUser.username : null; }
    public static String getFullName() { return currentUser != null ? currentUser.fullName : null; }
    public static String getEmail() { return currentUser != null ? currentUser.email : null; }
    public static String getPhone() { return currentUser != null ? currentUser.phone : null; }
    public static String getRole() { return currentUser != null ? currentUser.role : "GUEST"; }
    public static String getHostBankName() { return (currentUser != null && currentUser.bankName != null) ? currentUser.bankName : ""; }
    public static String getHostBankAccount() { return (currentUser != null && currentUser.bankAccount != null) ? currentUser.bankAccount : ""; }
    public static boolean hasHostBankDetails() { return !getHostBankName().trim().isEmpty() && !getHostBankAccount().trim().isEmpty(); }

    public static void logout() {
        currentUser = null;
        loggedIn = false;
    }

    public static void setSearchFilter(String location, String date, String guests) {
        UserSession.searchLocation = location;
        UserSession.searchDate = date;
        UserSession.searchGuests = guests;
    }
    public static String getSearchLocation() { return searchLocation; }
    public static String getSearchDate() { return searchDate; }
    public static String getSearchGuests() { return searchGuests; }

    public static void setSelectedVilla(int id, String name, String address, String facilities, int price, String imagePath, byte[] imageData) {
        UserSession.selectedVillaId = id;
        UserSession.selectedVillaName = name;
        UserSession.selectedVillaAddress = address;
        UserSession.selectedVillaFacilities = facilities;
        UserSession.selectedVillaPrice = price;
        UserSession.selectedVillaImage = imagePath;
        UserSession.selectedVillaImageData = imageData;
    }
    public static int getSelectedVillaId() { return selectedVillaId; }
    public static String getSelectedVillaName() { return selectedVillaName; }
    public static String getSelectedVillaAddress() { return selectedVillaAddress; }
    public static String getSelectedVillaFacilities() { return selectedVillaFacilities; }
    public static int getSelectedVillaPrice() { return selectedVillaPrice; }
    public static String getSelectedVillaImage() { return selectedVillaImage; }
    public static byte[] getSelectedVillaImageData() { return selectedVillaImageData; }

    public static void setActiveBooking(LocalDate checkIn, LocalDate checkOut, String guests, long nights, long totalAmount) {
        UserSession.bookingCheckIn = checkIn;
        UserSession.bookingCheckOut = checkOut;
        UserSession.bookingGuests = guests;
        UserSession.bookingNights = nights;
        UserSession.bookingTotalAmount = totalAmount;
    }
    public static LocalDate getBookingCheckIn() { return bookingCheckIn; }
    public static LocalDate getBookingCheckOut() { return bookingCheckOut; }
    public static String getBookingGuests() { return bookingGuests; }
    public static long getBookingNights() { return bookingNights; }
    public static long getBookingTotalAmount() { return bookingTotalAmount; }
}