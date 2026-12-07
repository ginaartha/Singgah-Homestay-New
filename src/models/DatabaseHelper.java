package models;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javafx.scene.image.Image;
import models.UserSession.*;

public class DatabaseHelper {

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
            var stream = DatabaseHelper.class.getResourceAsStream(target);
            if (stream != null) return new Image(stream);
            var fallback = DatabaseHelper.class.getResourceAsStream("/images/DhyanaVilla.png");
            return fallback != null ? new Image(fallback) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static int getOrCreateKabupatenId(Connection conn, String namaKabupaten) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT id_kabupaten FROM kabupaten WHERE LOWER(nama_kabupaten) = LOWER(?)")) {
            ps.setString(1, namaKabupaten.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id_kabupaten");
            }
        }
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO kabupaten (nama_kabupaten) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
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
            rs.getInt("id_homestay"), rs.getInt("id_pemilik"), rs.getString("host_name"),
            rs.getString("nama_homestay"), regency + ", Bali", regency,
            rs.getString("alamat_lengkap"), rs.getInt("kapasitas_tamu"), rs.getString("fasilitas"),
            price, priceText, rs.getString("image_path"), rs.getBytes("image_data"),
            rs.getString("status_verifikasi")
        );
    }

    private static List<VillaData> queryVillas(String sql, Integer paramInt) {
        List<VillaData> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (paramInt != null) stmt.setInt(1, paramInt);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(mapVillaRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean isHomestayAvailable(int idHomestay) {
        String sql = "SELECT COUNT(*) FROM reservasi WHERE id_homestay = ? AND status_reservasi IN ('Menunggu Pembayaran', 'Terkonfirmasi')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idHomestay);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) == 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void validasiPemesanan(int idHomestay, LocalDate checkIn, LocalDate checkOut)
            throws HomestayTidakTersediaException, TanggalReservasiTidakValidException {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new TanggalReservasiTidakValidException(
                "Tanggal check-out harus minimal 1 malam setelah tanggal check-in."
            );
        }
        if (!isHomestayAvailable(idHomestay)) {
            throw new HomestayTidakTersediaException(
                "Maaf, homestay ini baru saja dipesan oleh tamu lain."
            );
        }
    }

    public static List<VillaData> getApprovedVillas() {
        return queryVillas(
            "SELECT h.*, k.nama_kabupaten, u.nama_lengkap AS host_name FROM homestay h " +
            "JOIN kabupaten k ON h.id_kabupaten = k.id_kabupaten JOIN users u ON h.id_pemilik = u.id_user " +
            "WHERE h.status_verifikasi = 'APPROVED' AND NOT EXISTS (" +
            "SELECT 1 FROM reservasi r WHERE r.id_homestay = h.id_homestay AND r.status_reservasi IN ('Menunggu Pembayaran', 'Terkonfirmasi')" +
            ") ORDER BY h.id_homestay ASC", null);
    }

    public static List<VillaData> getApprovedVillasByHost(int idPemilik) {
        return queryVillas(
            "SELECT h.*, k.nama_kabupaten, u.nama_lengkap AS host_name FROM homestay h " +
            "JOIN kabupaten k ON h.id_kabupaten = k.id_kabupaten JOIN users u ON h.id_pemilik = u.id_user " +
            "WHERE h.id_pemilik = ? AND h.status_verifikasi = 'APPROVED' ORDER BY h.id_homestay DESC", idPemilik);
    }

    public static List<VillaData> getPendingVillas() {
        return queryVillas(
            "SELECT h.*, k.nama_kabupaten, u.nama_lengkap AS host_name FROM homestay h " +
            "JOIN kabupaten k ON h.id_kabupaten = k.id_kabupaten JOIN users u ON h.id_pemilik = u.id_user " +
            "WHERE h.status_verifikasi = 'PENDING' ORDER BY h.id_homestay ASC", null);
    }

    public static int getPendingCountByHost(int idPemilik) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM homestay WHERE id_pemilik = ? AND status_verifikasi = 'PENDING'")) {
            stmt.setInt(1, idPemilik);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static void saveVilla(Integer idHomestay, int idPemilik, String name, String regency, String address,
                                 int maxGuests, String facilities, int pricePerNight, String imageName, byte[] imageData) {
        boolean isInsert = (idHomestay == null);
        String sql = isInsert
            ? "INSERT INTO homestay (id_pemilik, id_kabupaten, nama_homestay, alamat_lengkap, kapasitas_tamu, fasilitas, harga_per_malam, image_path, image_data, status_verifikasi) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')"
            : "UPDATE homestay SET id_kabupaten=?, nama_homestay=?, alamat_lengkap=?, kapasitas_tamu=?, fasilitas=?, harga_per_malam=?, image_path=?, image_data=? WHERE id_homestay=?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            int kabId = getOrCreateKabupatenId(conn, regency);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                int idx = 1;
                if (isInsert) stmt.setInt(idx++, idPemilik);
                stmt.setInt(idx++, kabId);
                stmt.setString(idx++, name);
                stmt.setString(idx++, address);
                stmt.setInt(idx++, maxGuests);
                stmt.setString(idx++, facilities);
                stmt.setInt(idx++, pricePerNight);
                stmt.setString(idx++, imageName != null ? imageName : "");
                if (imageData != null && imageData.length > 0) stmt.setBytes(idx++, imageData);
                else stmt.setNull(idx++, Types.LONGVARBINARY);
                if (!isInsert) stmt.setInt(idx, idHomestay);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean verifyHomestay(int idHomestay, int idAdmin, String newStatus) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE homestay SET status_verifikasi = ?, id_admin = ? WHERE id_homestay = ?")) {
            stmt.setString(1, newStatus.toUpperCase());
            stmt.setInt(2, idAdmin);
            stmt.setInt(3, idHomestay);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static HostBankInfo getBankInfoByHomestayId(int idHomestay) {
        String sql = "SELECT r.id_rekening, r.nama_bank, r.nomor_rekening, r.nama_rekening FROM homestay h JOIN rekening r ON h.id_pemilik = r.id_pemilik WHERE h.id_homestay = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idHomestay);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return new HostBankInfo(rs.getInt("id_rekening"), rs.getString("nama_bank"), rs.getString("nomor_rekening"), rs.getString("nama_rekening"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static int getSingleInt(String sql, String param) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (param != null) stmt.setString(1, param);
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
        String sql = "SELECT k.nama_kabupaten, COUNT(h.id_homestay) AS jumlah FROM kabupaten k " +
                     "LEFT JOIN homestay h ON k.id_kabupaten = h.id_kabupaten AND h.status_verifikasi = 'APPROVED' " +
                     "GROUP BY k.id_kabupaten, k.nama_kabupaten ORDER BY jumlah DESC, k.nama_kabupaten ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) stats.put(rs.getString("nama_kabupaten"), rs.getInt("jumlah"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    public static boolean createReservationWithPayment(int idUser, int idHomestay, LocalDate checkIn, LocalDate checkOut,
                                                       long nights, long totalBayar, String metode, String senderName) {
        if (!isHomestayAvailable(idHomestay)) return false;
        String orderCode = "SGH-" + (100000 + (int) (Math.random() * 900000));
        HostBankInfo bankInfo = getBankInfoByHomestayId(idHomestay);
        String sqlRes = "INSERT INTO reservasi (kode_pesanan, id_tamu, id_homestay, tanggal_checkin, tanggal_checkout, durasi_malam, total_bayar, status_reservasi) VALUES (?, ?, ?, ?, ?, ?, ?, 'Menunggu Pembayaran')";
        String sqlPay = "INSERT INTO pembayaran (id_reservasi, id_rekening, tanggal_bayar, total_bayar, metode, nama_pengirim, status_pembayaran) VALUES (?, ?, NULL, ?, ?, ?, 'BELUM DIBAYAR')";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psRes = conn.prepareStatement(sqlRes, Statement.RETURN_GENERATED_KEYS)) {
                psRes.setString(1, orderCode);
                psRes.setInt(2, idUser);
                psRes.setInt(3, idHomestay);
                psRes.setDate(4, Date.valueOf(checkIn));
                psRes.setDate(5, Date.valueOf(checkOut));
                psRes.setInt(6, (int) nights);
                psRes.setLong(7, totalBayar);
                psRes.executeUpdate();

                int resId = 0;
                try (ResultSet rsKeys = psRes.getGeneratedKeys()) {
                    if (rsKeys.next()) resId = rsKeys.getInt(1);
                }
                try (PreparedStatement psPay = conn.prepareStatement(sqlPay)) {
                    psPay.setInt(1, resId);
                    if ("NONTUNAI".equalsIgnoreCase(metode) && bankInfo != null) psPay.setInt(2, bankInfo.idRekening);
                    else psPay.setNull(2, Types.INTEGER);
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

    public static List<ReservationRecord> queryReservations(String whereClause, int idParam) {
        List<ReservationRecord> list = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.of("id", "ID"));
        String sql = "SELECT r.*, p.id_pembayaran, p.metode, p.status_pembayaran, p.nama_pengirim, " +
                     "h.nama_homestay, h.alamat_lengkap, h.fasilitas, h.image_path, h.image_data, " +
                     "u.username AS guest_username, u.nama_lengkap AS guest_fullname " +
                     "FROM reservasi r JOIN pembayaran p ON r.id_reservasi = p.id_reservasi " +
                     "JOIN homestay h ON r.id_homestay = h.id_homestay JOIN users u ON r.id_tamu = u.id_user " +
                     whereClause + " ORDER BY r.id_reservasi DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idParam);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int nights = rs.getInt("durasi_malam");
                    String metode = rs.getString("metode");
                    String note = ("NONTUNAI".equalsIgnoreCase(metode) ? "Non-Tunai (Transfer)" : "Tunai di Lokasi") + " • " + nights + " malam";
                    list.add(new ReservationRecord(
                        rs.getInt("id_reservasi"), rs.getInt("id_pembayaran"), rs.getString("kode_pesanan"),
                        rs.getString("status_reservasi"), rs.getString("status_pembayaran"), metode,
                        rs.getString("nama_pengirim"), rs.getString("nama_homestay"), rs.getString("alamat_lengkap"),
                        rs.getString("fasilitas"), rs.getDate("tanggal_checkin").toLocalDate().format(fmt),
                        rs.getDate("tanggal_checkout").toLocalDate().format(fmt), nights + " malam",
                        "Rp " + String.format("%,d", rs.getLong("total_bayar")).replace(',', '.'),
                        note, rs.getString("image_path"), rs.getBytes("image_data"),
                        rs.getString("guest_username"), rs.getString("guest_fullname")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean updatePaymentStatus(int idReservasi, int idPembayaran, String newPaymentStatus) {
        boolean isPaid = "SUDAH DIBAYAR".equalsIgnoreCase(newPaymentStatus);
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psPay = conn.prepareStatement("UPDATE pembayaran SET status_pembayaran = ?, tanggal_bayar = ? WHERE id_pembayaran = ?");
                 PreparedStatement psRes = conn.prepareStatement("UPDATE reservasi SET status_reservasi = ? WHERE id_reservasi = ?")) {
                psPay.setString(1, isPaid ? "SUDAH DIBAYAR" : "BELUM DIBAYAR");
                if (isPaid) psPay.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                else psPay.setNull(2, Types.TIMESTAMP);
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
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE reservasi SET status_reservasi = ? WHERE id_reservasi = ?")) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, idReservasi);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isUsernameOrEmailTaken(String username, String email) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT id_user FROM users WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?)")) {
            stmt.setString(1, username.trim());
            stmt.setString(2, email.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Gagal terhubung ke database: " + e.getMessage());
        }
    }

    public static boolean registerAccount(String username, String fullName, String email, String password, String phone,
                                          String role, String bankName, String bankAccount) {
        if (isUsernameOrEmailTaken(username, email)) return false;
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO users (username, nama_lengkap, email, password, no_telepon, role) VALUES (?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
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
                    try (PreparedStatement psRek = conn.prepareStatement("INSERT INTO rekening (id_pemilik, nama_bank, nomor_rekening, nama_rekening) VALUES (?, ?, ?, ?)")) {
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

    public static Account authenticate(String identifier, String inputPassword, String requiredRole) {
        String sql = "SELECT u.*, r.id_rekening, r.nama_bank, r.nomor_rekening, r.nama_rekening FROM users u " +
                     "LEFT JOIN rekening r ON u.id_user = r.id_pemilik " +
                     "WHERE (LOWER(u.username) = LOWER(?) OR LOWER(u.email) = LOWER(?)) AND u.password = ? AND UPPER(u.role) = UPPER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String id = identifier.trim();
            stmt.setString(1, id);
            stmt.setString(2, id);
            stmt.setString(3, inputPassword);
            stmt.setString(4, requiredRole);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                        rs.getInt("id_user"), rs.getString("username"), rs.getString("nama_lengkap"),
                        rs.getString("email"), rs.getString("password"), rs.getString("no_telepon"),
                        rs.getString("role"), rs.getInt("id_rekening"), rs.getString("nama_bank"),
                        rs.getString("nomor_rekening"), rs.getString("nama_rekening")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean updateProfile(Account user, String fullName, String email, String phone, String bankName, String bankAccount) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement("UPDATE users SET nama_lengkap=?, email=?, no_telepon=? WHERE id_user=?")) {
                stmt.setString(1, fullName.trim());
                stmt.setString(2, email.trim());
                stmt.setString(3, phone.trim());
                stmt.setInt(4, user.idUser);
                stmt.executeUpdate();

                if ("HOST".equalsIgnoreCase(user.role) && bankName != null && bankAccount != null) {
                    if (user.idRekening > 0) {
                        try (PreparedStatement psRek = conn.prepareStatement("UPDATE rekening SET nama_bank=?, nomor_rekening=?, nama_rekening=? WHERE id_pemilik=?")) {
                            psRek.setString(1, bankName.trim());
                            psRek.setString(2, bankAccount.trim());
                            psRek.setString(3, fullName.trim());
                            psRek.setInt(4, user.idUser);
                            psRek.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement psRek = conn.prepareStatement("INSERT INTO rekening (id_pemilik, nama_bank, nomor_rekening, nama_rekening) VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                            psRek.setInt(1, user.idUser);
                            psRek.setString(2, bankName.trim());
                            psRek.setString(3, bankAccount.trim());
                            psRek.setString(4, fullName.trim());
                            psRek.executeUpdate();
                            try (ResultSet rs = psRek.getGeneratedKeys()) {
                                if (rs.next()) user.idRekening = rs.getInt(1);
                            }
                        }
                    }
                    user.bankName = bankName.trim();
                    user.bankAccount = bankAccount.trim();
                }
                conn.commit();
                user.fullName = fullName.trim();
                user.email = email.trim();
                user.phone = phone.trim();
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
}