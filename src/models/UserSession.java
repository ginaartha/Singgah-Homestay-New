package models;

import java.io.File;
import java.time.LocalDate;
import java.util.*;
import javafx.scene.image.Image;

public class UserSession {

    public static class Account {
        public int idUser, idRekening;
        public String username, fullName, email, password, phone, role, bankName, bankAccount, bankHolderName;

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

        public Pengguna toPengguna() {
            if ("HOST".equalsIgnoreCase(role)) {
                return new Host(idUser, username, fullName, email, phone, bankName, bankAccount);
            } else if ("ADMIN".equalsIgnoreCase(role)) {
                return new Admin(idUser, username, fullName, email, phone);
            }
            return new Tamu(idUser, username, fullName, email, phone);
        }
    }

    public static class VillaData {
        public int id, idPemilik, maxGuests, pricePerNight;
        public String hostName, name, area, regency, fullAddress, facilities, priceText, imagePath, statusVerifikasi;
        public byte[] imageData;

        public VillaData(int id, int idPemilik, String hostName, String name, String area, String regency,
                         String fullAddress, int maxGuests, String facilities, int pricePerNight,
                         String priceText, String imagePath, byte[] imageData, String statusVerifikasi) {
            this.id = id; this.idPemilik = idPemilik; this.hostName = hostName; this.name = name;
            this.area = area; this.regency = regency; this.fullAddress = fullAddress; this.maxGuests = maxGuests;
            this.facilities = facilities; this.pricePerNight = pricePerNight; this.priceText = priceText;
            this.imagePath = imagePath; this.imageData = imageData; this.statusVerifikasi = statusVerifikasi;
        }
    }

    public static class HostBankInfo {
        public int idRekening;
        public String bankName, bankAccount, holderName;

        public HostBankInfo(int idRekening, String bankName, String bankAccount, String holderName) {
            this.idRekening = idRekening; this.bankName = bankName;
            this.bankAccount = bankAccount; this.holderName = holderName;
        }
    }

    public static class ReservationRecord {
        public int idReservasi, idPembayaran;
        public String orderCode, status, paymentStatus, paymentMethod, senderName, villaName, location,
                      roomSummary, checkInText, checkOutText, durationText, totalPriceText, paymentNote,
                      imagePath, guestUsername, guestFullName;
        public byte[] imageData;
        public boolean isPaid;

        public ReservationRecord(int idReservasi, int idPembayaran, String orderCode, String status,
                                 String paymentStatus, String paymentMethod, String senderName,
                                 String villaName, String location, String roomSummary,
                                 String checkInText, String checkOutText, String durationText,
                                 String totalPriceText, String paymentNote, String imagePath,
                                 byte[] imageData, String guestUsername, String guestFullName) {
            this.idReservasi = idReservasi; this.idPembayaran = idPembayaran; this.orderCode = orderCode;
            this.status = status; this.paymentStatus = paymentStatus != null ? paymentStatus : "BELUM DIBAYAR";
            this.paymentMethod = paymentMethod != null ? paymentMethod : "TUNAI";
            this.senderName = senderName != null ? senderName : ""; this.villaName = villaName;
            this.location = location; this.roomSummary = roomSummary; this.checkInText = checkInText;
            this.checkOutText = checkOutText; this.durationText = durationText;
            this.totalPriceText = totalPriceText; this.paymentNote = paymentNote;
            this.imagePath = imagePath; this.imageData = imageData;
            this.guestUsername = guestUsername != null ? guestUsername : "";
            this.guestFullName = guestFullName != null ? guestFullName : "";
            this.isPaid = "SUDAH DIBAYAR".equalsIgnoreCase(this.paymentStatus);
        }
    }

    private static final Dao<VillaData, Integer> homestayDao = new HomestayDao();
    private static Account currentUser = null;
    private static Pengguna currentPengguna = null;
    private static boolean loggedIn = false;
    private static String searchLocation, searchDate, searchGuests;
    private static int selectedVillaId, selectedVillaPrice;
    private static String selectedVillaName, selectedVillaAddress, selectedVillaFacilities, selectedVillaImage;
    private static byte[] selectedVillaImageData;
    private static LocalDate bookingCheckIn, bookingCheckOut;
    private static String bookingGuests;
    private static long bookingNights, bookingTotalAmount;

    public static byte[] readFileBytes(File file) { return DatabaseHelper.readFileBytes(file); }
    public static Image resolveVillaImage(String path, byte[] imageData) { return DatabaseHelper.resolveVillaImage(path, imageData); }

    public static boolean isHomestayAvailable(int idHomestay) { return DatabaseHelper.isHomestayAvailable(idHomestay); }
    public static List<VillaData> getApprovedVillas() { return homestayDao.findAll(); }
    public static List<VillaData> getApprovedVillasByCurrentHost() { return currentUser == null ? new ArrayList<>() : DatabaseHelper.getApprovedVillasByHost(currentUser.idUser); }
    public static int getPendingCountByCurrentHost() { return currentUser == null ? 0 : DatabaseHelper.getPendingCountByHost(currentUser.idUser); }
    public static List<VillaData> getPendingVillas() { return DatabaseHelper.getPendingVillas(); }
    public static void addVilla(String name, String regency, String address, int maxGuests, String facilities, int pricePerNight, String imageName, byte[] imageData) {
        if (currentUser != null) {
            VillaData v = new VillaData(0, currentUser.idUser, currentUser.fullName, name, regency + ", Bali", regency, address, maxGuests, facilities, pricePerNight, "", imageName, imageData, "PENDING");
            homestayDao.save(v);
        }
    }
    public static void updateVillaById(int idHomestay, String name, String regency, String address, int maxGuests, String facilities, int pricePerNight, String imageName, byte[] imageData) {
        VillaData v = new VillaData(idHomestay, 0, "", name, regency + ", Bali", regency, address, maxGuests, facilities, pricePerNight, "", imageName, imageData, "APPROVED");
        homestayDao.update(v);
    }
    public static boolean verifyHomestay(int idHomestay, String newStatus) { return currentUser != null && DatabaseHelper.verifyHomestay(idHomestay, currentUser.idUser, newStatus); }
    public static HostBankInfo getBankInfoByHomestayId(int idHomestay) { return DatabaseHelper.getBankInfoByHomestayId(idHomestay); }

    public static int getTotalUsersCount() { return DatabaseHelper.getSingleInt("SELECT COUNT(*) FROM users", null); }
    public static int getHomestayCountByStatus(String status) { return DatabaseHelper.getSingleInt("SELECT COUNT(*) FROM homestay WHERE status_verifikasi = ?", status); }
    public static Map<String, Integer> getHomestayCountPerKabupaten() { return DatabaseHelper.getHomestayCountPerKabupaten(); }

    public static boolean createReservationWithPayment(int idHomestay, LocalDate checkIn, LocalDate checkOut, long nights, long totalBayar, String metode, String senderName) {
        return currentUser != null && DatabaseHelper.createReservationWithPayment(currentUser.idUser, idHomestay, checkIn, checkOut, nights, totalBayar, metode, senderName);
    }
    public static List<ReservationRecord> getCurrentGuestReservations() { return currentUser == null ? new ArrayList<>() : DatabaseHelper.queryReservations("WHERE r.id_tamu = ?", currentUser.idUser); }
    public static List<ReservationRecord> getReservationsForCurrentHost() { return currentUser == null ? new ArrayList<>() : DatabaseHelper.queryReservations("WHERE h.id_pemilik = ?", currentUser.idUser); }
    public static boolean updatePaymentStatus(int idReservasi, int idPembayaran, String newPaymentStatus) { return DatabaseHelper.updatePaymentStatus(idReservasi, idPembayaran, newPaymentStatus); }
    public static boolean updateReservationProgress(int idReservasi, String newStatus) { return DatabaseHelper.updateReservationProgress(idReservasi, newStatus); }

    public static boolean isUsernameOrEmailTaken(String username, String email) { return DatabaseHelper.isUsernameOrEmailTaken(username, email); }
    public static boolean registerUser(String username, String fullName, String email, String password, String phone) {
        return DatabaseHelper.registerAccount(username, fullName, email, password, phone, "GUEST", "", "");
    }
    public static boolean registerAccount(String username, String fullName, String email, String password, String phone, String role, String bankName, String bankAccount) {
        return DatabaseHelper.registerAccount(username, fullName, email, password, phone, role, bankName, bankAccount);
    }
    public static boolean authenticateWithRole(String identifier, String inputPassword, String requiredRole) {
        if (identifier == null || inputPassword == null) return false;
        Account acc = DatabaseHelper.authenticate(identifier, inputPassword, requiredRole);
        if (acc != null) {
            currentUser = acc;
            currentPengguna = acc.toPengguna();
            loggedIn = true;
            return true;
        }
        return false;
    }
    public static boolean updateCurrentUserProfile(String fullName, String email, String phone, String bankName, String bankAccount) {
        if (currentUser == null) return false;
        if (currentPengguna != null) {
            currentPengguna.setNamaLengkap(fullName);
            currentPengguna.setEmail(email);
            currentPengguna.setNoTelepon(phone);
        }
        return DatabaseHelper.updateProfile(currentUser, fullName, email, phone, bankName, bankAccount);
    }

    public static Pengguna getCurrentPengguna() { return currentPengguna; }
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
    public static void logout() { currentUser = null; currentPengguna = null; loggedIn = false; }

    public static void setSearchFilter(String location, String date, String guests) { searchLocation = location; searchDate = date; searchGuests = guests; }
    public static String getSearchLocation() { return searchLocation; }
    public static String getSearchDate() { return searchDate; }
    public static String getSearchGuests() { return searchGuests; }

    public static void setSelectedVilla(int id, String name, String address, String facilities, int price, String imagePath, byte[] imageData) {
        selectedVillaId = id; selectedVillaName = name; selectedVillaAddress = address;
        selectedVillaFacilities = facilities; selectedVillaPrice = price;
        selectedVillaImage = imagePath; selectedVillaImageData = imageData;
    }
    public static int getSelectedVillaId() { return selectedVillaId; }
    public static String getSelectedVillaName() { return selectedVillaName; }
    public static String getSelectedVillaAddress() { return selectedVillaAddress; }
    public static String getSelectedVillaFacilities() { return selectedVillaFacilities; }
    public static int getSelectedVillaPrice() { return selectedVillaPrice; }
    public static String getSelectedVillaImage() { return selectedVillaImage; }
    public static byte[] getSelectedVillaImageData() { return selectedVillaImageData; }

    public static void setActiveBooking(LocalDate checkIn, LocalDate checkOut, String guests, long nights, long totalAmount) {
        bookingCheckIn = checkIn; bookingCheckOut = checkOut; bookingGuests = guests;
        bookingNights = nights; bookingTotalAmount = totalAmount;
    }
    public static LocalDate getBookingCheckIn() { return bookingCheckIn; }
    public static LocalDate getBookingCheckOut() { return bookingCheckOut; }
    public static String getBookingGuests() { return bookingGuests; }
    public static long getBookingNights() { return bookingNights; }
    public static long getBookingTotalAmount() { return bookingTotalAmount; }
}