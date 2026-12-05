package models;

public class Tamu extends Pengguna {
    public Tamu(int idUser, String username, String namaLengkap, String email, String noTelepon) {
        super(idUser, username, namaLengkap, email, noTelepon);
    }

    @Override
    public String getHalamanUtama() {
        return "LandingPage";
    }

    @Override
    public String getDeskripsiHakAkses() {
        return "Tamu: Dapat mencari homestay, memesan kamar, dan melihat riwayat reservasi.";
    }
}