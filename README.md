# Singgah — Aplikasi Pemesanan Homestay Bali

**Singgah** adalah aplikasi desktop berbasis **JavaFX** dan **MySQL** untuk pencarian, pemesanan, serta pengelolaan homestay di seluruh kabupaten/kota di Provinsi Bali. Aplikasi ini mendukung tiga peran pengguna (**Guest**, **Host**, dan **Admin**) dengan alur reservasi, pembayaran tunai/non-tunai, serta verifikasi listing homestay.

---

## Fitur Utama

* **Guest (Tamu):**
  * Mencari dan memfilter homestay berdasarkan kabupaten/kota di Bali, tanggal menginap, dan kapasitas tamu.
  * Melakukan pemesanan homestay dan memilih metode pembayaran (`TUNAI` atau `NONTUNAI` via transfer bank Host).
  * Melihat riwayat serta status reservasi (`Menunggu Pembayaran`, `Terkonfirmasi`, `Check-in / Berjalan`, `Selesai`, `Dibatalkan`).
* **Host (Pemilik Homestay):**
  * Mengajukan listing homestay baru lengkap dengan foto, fasilitas, dan tarif per malam.
  * Mengelola data rekening bank untuk penerimaan pembayaran non-tunai.
  * Memantau dan mengelola reservasi yang masuk pada homestay miliknya.
* **Admin:**
  * Memverifikasi pengajuan homestay baru dari Host (`APPROVED` atau `REJECTED`).
  * Memantau ringkasan data operasional platform pada dashboard admin.

---

## Prasyarat Sistem

* **Java Development Kit (JDK):** Versi 17 atau lebih baru (disarankan JDK 21 / 25).
* **JavaFX SDK** & **MySQL Connector/J** (sudah terkonfigurasi pada proyek).
* **MySQL / MariaDB Server** (melalui XAMPP, Laragon, atau instalasi MySQL lokal).

---

## Cara Instalasi & Menjalankan Aplikasi

1. **Jalankan Server MySQL:**
   Nyalakan service **MySQL / MariaDB** pada XAMPP/Laragon (`localhost`, port default `3306`).
2. **Import Database (`singgah.sql`):**
   * Buka **phpMyAdmin** (`http://localhost/phpmyadmin`) atau ekstensi Database di VS Code.
   * Jalankan/Import file **`singgah.sql`** yang berada di folder utama proyek. Script ini akan otomatis membuat database `singgah`, seluruh tabel relasional, serta data awal.
3. **Sesuaikan Konfigurasi Koneksi (Opsional):**
   Secara default aplikasi terhubung ke:
   * **URL:** `jdbc:mysql://localhost:3306/singgah`
   * **User:** `root`
   * **Password:** *(kosong)*
   *(Jika konfigurasi MySQL lokal berbeda, sesuaikan pada kelas `DatabaseHelper.java`).*
4. **Jalankan Aplikasi:**
   Buka file `src/app/App.java` di IDE (VS Code / IntelliJ / NetBeans) lalu klik **Run**.

---

## Akun Demo (Data Awal)

| Peran (Role) | Username | Password | Keterangan |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `admin123` | Verifikasi pengajuan homestay |
| **Host** | `ginaartha` | `12345678` | Pemilik *Dhyana Villa*, *Inten Villa*, *Gina Villa* |
| **Host** | `sutariyani` | `12345678` | Pemilik *Canggu Breeze Homestay*, *Kintamani Mist Cabin* |
| **Host** | `ayuningtresna` | `12345678` | Pemilik *Lovina Sunrise House*, *Sanur Garden Stay* |
| **Host** | `natashaR` | `12345678` | Pemilik *Medewi Surf Cottage*, *Amed Coral Bungalow*, *Nusa Cliff Homestay* (`PENDING`) |
| **Guest** | `dhyanamuni` | `12345678` | Akun tamu untuk simulasi booking |
| **Guest** | `intendwi` | `12345678` | Akun tamu untuk simulasi booking |