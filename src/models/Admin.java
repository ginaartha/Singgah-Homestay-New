package models;

public class Admin extends Pengguna {
    public Admin(int idUser, String username, String namaLengkap, String email, String noTelepon) {
        super(idUser, username, namaLengkap, email, noTelepon);
    }

    @Override
    public String getHalamanUtama() {
        return "AdminDashboard";
    }

    @Override
    public String getDeskripsiHakAkses() {
        return "Admin: Dapat memverifikasi pengajuan homestay baru dan memantau statistik platform.";
    }
}