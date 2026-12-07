CREATE DATABASE IF NOT EXISTS `singgah` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `singgah`;

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

CREATE TABLE `homestay` (
  `id_homestay` int(11) NOT NULL,
  `id_pemilik` int(11) NOT NULL,
  `id_kabupaten` int(11) NOT NULL,
  `id_admin` int(11) DEFAULT NULL,
  `nama_homestay` varchar(100) NOT NULL,
  `alamat_lengkap` text NOT NULL,
  `kapasitas_tamu` int(11) NOT NULL,
  `fasilitas` text NOT NULL,
  `harga_per_malam` int(11) NOT NULL,
  `image_path` varchar(255) DEFAULT '',
  `image_data` longblob DEFAULT NULL,
  `status_verifikasi` enum('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `created_at` timestamp NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `homestay` (`id_homestay`, `id_pemilik`, `id_kabupaten`, `id_admin`, `nama_homestay`, `alamat_lengkap`, `kapasitas_tamu`, `fasilitas`, `harga_per_malam`, `image_path`, `image_data`, `status_verifikasi`, `created_at`) VALUES
(1, 2, 8, 1, 'Dhyana Villa', 'Jl. Menuju Hatimu, No. 01, Kec. Klungkung, Kab. Klungkung, Bali', 2, '2 tamu • Kamar mandi dalam • Wi-Fi', 250000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 08:47:24'),
(2, 2, 9, 1, 'Inten Villa', 'Jl. Tanah Lot No. 12, Kec. Kediri, Kab. Tabanan, Bali', 3, '3 tamu • Kamar mandi dalam • Wi-Fi', 250000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 08:47:24'),
(3, 2, 5, 1, 'Gina Villa', 'Jl. Raya Ubud No. 88, Kec. Ubud, Kab. Gianyar, Bali', 4, '4 tamu • Kamar mandi dalam • Wi-Fi', 250000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 08:47:24');

CREATE TABLE `kabupaten` (
  `id_kabupaten` int(11) NOT NULL,
  `nama_kabupaten` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `kabupaten` (`id_kabupaten`, `nama_kabupaten`) VALUES
(1, 'Badung'),
(2, 'Bangli'),
(3, 'Buleleng'),
(4, 'Denpasar'),
(5, 'Gianyar'),
(6, 'Jembrana'),
(7, 'Karangasem'),
(8, 'Klungkung'),
(9, 'Tabanan');

CREATE TABLE `pembayaran` (
  `id_pembayaran` int(11) NOT NULL,
  `id_reservasi` int(11) NOT NULL,
  `id_rekening` int(11) DEFAULT NULL,
  `tanggal_bayar` datetime DEFAULT NULL,
  `total_bayar` bigint(20) NOT NULL,
  `metode` enum('TUNAI','NONTUNAI') NOT NULL,
  `nama_pengirim` varchar(100) DEFAULT '',
  `status_pembayaran` enum('BELUM DIBAYAR','SUDAH DIBAYAR') NOT NULL DEFAULT 'BELUM DIBAYAR'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `rekening` (
  `id_rekening` int(11) NOT NULL,
  `id_pemilik` int(11) NOT NULL,
  `nama_bank` varchar(50) NOT NULL,
  `nomor_rekening` varchar(50) NOT NULL,
  `nama_rekening` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `rekening` (`id_rekening`, `id_pemilik`, `nama_bank`, `nomor_rekening`, `nama_rekening`) VALUES
(1, 2, 'BNI', '12345678', 'Regina Arthariani');

CREATE TABLE `reservasi` (
  `id_reservasi` int(11) NOT NULL,
  `kode_pesanan` varchar(20) NOT NULL,
  `id_tamu` int(11) NOT NULL,
  `id_homestay` int(11) NOT NULL,
  `tanggal_checkin` date NOT NULL,
  `tanggal_checkout` date NOT NULL,
  `durasi_malam` int(11) NOT NULL,
  `total_bayar` bigint(20) NOT NULL,
  `status_reservasi` enum('Menunggu Pembayaran','Terkonfirmasi','Check-in / Berjalan','Selesai','Dibatalkan') NOT NULL DEFAULT 'Menunggu Pembayaran',
  `created_at` timestamp NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `users` (
  `id_user` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `nama_lengkap` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `no_telepon` varchar(25) NOT NULL,
  `role` enum('GUEST','HOST','ADMIN') NOT NULL DEFAULT 'GUEST',
  `created_at` timestamp NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `users` (`id_user`, `username`, `password`, `nama_lengkap`, `email`, `no_telepon`, `role`, `created_at`) VALUES
(1, 'admin', 'admin123', 'Administrator Singgah', 'admin@singgah.id', '081234567890', 'ADMIN', '2026-11-30 08:47:23'),
(2, 'ginaartha', 'g12345678', 'Regina Arthariani', 'gin@gmail.com', '12345678', 'HOST', '2026-11-30 08:47:23'),
(3, 'dhyanamuni', 'dhyana123', 'Gusti Ayu Putu Dhyana', 'dhyana@gmail.com', '12345678', 'GUEST', '2026-11-30 08:47:23'),
(4, 'intendwi', 'inten123', 'Inten Dwi Apsari', 'inten@gmail.com', '12345678', 'GUEST', '2026-11-30 08:47:23');

ALTER TABLE `homestay`
  ADD PRIMARY KEY (`id_homestay`),
  ADD KEY `id_pemilik` (`id_pemilik`),
  ADD KEY `id_kabupaten` (`id_kabupaten`),
  ADD KEY `id_admin` (`id_admin`);

ALTER TABLE `kabupaten`
  ADD PRIMARY KEY (`id_kabupaten`),
  ADD UNIQUE KEY `nama_kabupaten` (`nama_kabupaten`);

ALTER TABLE `pembayaran`
  ADD PRIMARY KEY (`id_pembayaran`),
  ADD UNIQUE KEY `id_reservasi` (`id_reservasi`),
  ADD KEY `id_rekening` (`id_rekening`);

ALTER TABLE `rekening`
  ADD PRIMARY KEY (`id_rekening`),
  ADD UNIQUE KEY `id_pemilik` (`id_pemilik`);

ALTER TABLE `reservasi`
  ADD PRIMARY KEY (`id_reservasi`),
  ADD UNIQUE KEY `kode_pesanan` (`kode_pesanan`),
  ADD KEY `id_tamu` (`id_tamu`),
  ADD KEY `id_homestay` (`id_homestay`);

ALTER TABLE `users`
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`);