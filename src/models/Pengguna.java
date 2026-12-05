package models;

public abstract class Pengguna {
    private int idUser;
    private String username;
    private String namaLengkap;
    private String email;
    private String noTelepon;

    public Pengguna(int idUser, String username, String namaLengkap, String email, String noTelepon) {
        this.idUser = idUser;
        setUsername(username);
        setNamaLengkap(namaLengkap);
        setEmail(email);
        setNoTelepon(noTelepon);
    }

    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        this.username = username.trim();
    }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap tidak boleh kosong.");
        }
        this.namaLengkap = namaLengkap.trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Format email tidak valid.");
        }
        this.email = email.trim();
    }

    public String getNoTelepon() { return noTelepon; }
    public void setNoTelepon(String noTelepon) {
        this.noTelepon = (noTelepon != null) ? noTelepon.trim() : "";
    }

    public abstract String getHalamanUtama();
    public abstract String getDeskripsiHakAkses();
}