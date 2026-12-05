package models;

public class Host extends Pengguna {
    private String namaBank;
    private String nomorRekening;

    public Host(int idUser, String username, String namaLengkap, String email, String noTelepon,
                String namaBank, String nomorRekening) {
        super(idUser, username, namaLengkap, email, noTelepon);
        setNamaBank(namaBank);
        setNomorRekening(nomorRekening);
    }

    public String getNamaBank() { return namaBank; }
    public void setNamaBank(String namaBank) {
        this.namaBank = (namaBank != null) ? namaBank.trim() : "";
    }

    public String getNomorRekening() { return nomorRekening; }
    public void setNomorRekening(String nomorRekening) {
        if (nomorRekening != null && !nomorRekening.trim().isEmpty() && !nomorRekening.trim().matches("\\d+")) {
            throw new IllegalArgumentException("Nomor rekening harus berupa angka.");
        }
        this.nomorRekening = (nomorRekening != null) ? nomorRekening.trim() : "";
    }

    @Override
    public String getHalamanUtama() {
        return "HostDashboard";
    }

    @Override
    public String getDeskripsiHakAkses() {
        return "Host: Dapat mendaftarkan homestay, mengelola reservasi tamu, dan memverifikasi pembayaran.";
    }
}