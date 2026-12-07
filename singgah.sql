DROP DATABASE IF EXISTS `singgah`;
CREATE DATABASE IF NOT EXISTS `singgah` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `singgah`;
CREATE DATABASE IF NOT EXISTS `singgah` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `singgah`;

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

CREATE TABLE `kabupaten` (
  `id_kabupaten` int(11) NOT NULL,
  `nama_kabupaten` varchar(50) NOT NULL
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

CREATE TABLE `rekening` (
  `id_rekening` int(11) NOT NULL,
  `id_pemilik` int(11) NOT NULL,
  `nama_bank` varchar(50) NOT NULL,
  `nomor_rekening` varchar(50) NOT NULL,
  `nama_rekening` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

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

INSERT INTO `users` (`id_user`, `username`, `password`, `nama_lengkap`, `email`, `no_telepon`, `role`, `created_at`) VALUES
(1, 'admin', 'admin123', 'Administrator Singgah', 'admin@singgah.id', '081234567890', 'ADMIN', '2026-11-30 08:47:23'),
(2, 'ginaartha', '12345678', 'Regina Arthariani', 'gin@gmail.com', '081234567801', 'HOST', '2026-11-30 08:47:23'),
(3, 'dhyanamuni', '12345678', 'Gusti Ayu Putu Dhyana', 'dhyana@gmail.com', '081234567802', 'GUEST', '2026-11-30 08:47:23'),
(4, 'intendwi', '12345678', 'Inten Dwi Apsari', 'inten@gmail.com', '081234567803', 'GUEST', '2026-11-30 08:47:23'),
(5, 'sutariyani', '12345678', 'Ni Putu Sutariyani', 'tari@gmail.com', '081234567804', 'HOST', '2026-11-30 08:50:00'),
(6, 'ayuningtresna', '12345678', 'Ayuning Tresna Suci', 'putu.sari@gmail.com', '081234567805', 'HOST', '2026-11-30 08:51:00'),
(7, 'natashaR', '12345678', 'Natasha Romanoff', 'natasha@gmail.com', '081234567806', 'HOST', '2026-11-30 08:52:00'),
(8, 'jamesB', '12345678', 'James Barnes', 'james@gmail.com', '081234567807', 'GUEST', '2026-11-30 08:53:00'),
(9, 'clintB', '12345678', 'Clint Barton', 'clint@gmail.com', '081234567808', 'GUEST', '2026-11-30 08:54:00'),
(10, 'steveR', '12345678', 'Steve Rogers', 'steve@gmail.com', '081234567811', 'GUEST', '2026-11-30 08:57:00');

INSERT INTO `rekening` (`id_rekening`, `id_pemilik`, `nama_bank`, `nomor_rekening`, `nama_rekening`) VALUES
(1, 2, 'BNI', '1234567801', 'Regina Arthariani'),
(2, 5, 'BCA', '1234567802', 'Ni Putu Sutariyani'),
(3, 6, 'BRI', '1234567803', 'Ayuning Tresna Suci'),
(4, 7, 'Mandiri', '1234567804', 'Natasha Romanoff');

INSERT INTO `homestay` (`id_homestay`, `id_pemilik`, `id_kabupaten`, `id_admin`, `nama_homestay`, `alamat_lengkap`, `kapasitas_tamu`, `fasilitas`, `harga_per_malam`, `image_path`, `image_data`, `status_verifikasi`, `created_at`) VALUES
(1, 2, 8, 1, 'Dhyana Villa', 'Jl. Menuju Hatimu No. 01, Kec. Klungkung, Kab. Klungkung, Bali', 2, '2 tamu • Kamar mandi dalam • Wi-Fi', 250000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 08:47:24'),
(2, 2, 9, 1, 'Inten Villa', 'Jl. Tanah Lot No. 12, Kec. Kediri, Kab. Tabanan, Bali', 3, '3 tamu • Kamar mandi dalam • Wi-Fi', 250000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 08:47:24'),
(3, 2, 5, 1, 'Gina Villa', 'Jl. Raya Ubud No. 88, Kec. Ubud, Kab. Gianyar, Bali', 4, '4 tamu • Kamar mandi dalam • Wi-Fi', 250000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 08:47:24'),
(4, 5, 1, 1, 'Canggu Breeze Homestay', 'Jl. Pantai Batu Bolong No. 45, Kec. Kuta Utara, Kab. Badung, Bali', 2, '2 tamu • AC • Wi-Fi • Kolam renang', 350000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 09:00:00'),
(5, 5, 2, 1, 'Kintamani Mist Cabin', 'Jl. Raya Penelokan No. 19, Kec. Kintamani, Kab. Bangli, Bali', 4, '4 tamu • Air hangat • Sarapan • Wi-Fi', 400000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 09:05:00'),
(6, 6, 3, 1, 'Lovina Sunrise House', 'Jl. Seririt-Singaraja No. 27, Kec. Buleleng, Kab. Buleleng, Bali', 3, '3 tamu • AC • Wi-Fi • Parkir gratis', 275000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 09:10:00'),
(7, 6, 4, 1, 'Sanur Garden Stay', 'Jl. Danau Tamblingan No. 64, Kec. Denpasar Selatan, Kota Denpasar, Bali', 2, '2 tamu • AC • Kamar mandi dalam • Wi-Fi', 300000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 09:15:00'),
(8, 7, 6, 1, 'Medewi Surf Cottage', 'Jl. Pantai Medewi No. 10, Kec. Pekutatan, Kab. Jembrana, Bali', 3, '3 tamu • Kipas angin • Dapur kecil • Wi-Fi', 220000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 09:20:00'),
(9, 7, 7, 1, 'Amed Coral Bungalow', 'Jl. Raya Amed No. 33, Kec. Abang, Kab. Karangasem, Bali', 2, '2 tamu • AC • Balkon laut • Wi-Fi', 320000, '/images/DhyanaVilla.png', NULL, 'APPROVED', '2026-11-30 09:25:00'),
(10, 7, 8, 1, 'Nusa Cliff Homestay', 'Jl. Crystal Bay No. 07, Kec. Nusa Penida, Kab. Klungkung, Bali', 4, '4 tamu • AC • Air hangat • Wi-Fi', 380000, '/images/DhyanaVilla.png', NULL, 'PENDING', '2026-11-30 09:30:00');

ALTER TABLE `kabupaten`
  ADD PRIMARY KEY (`id_kabupaten`),
  ADD UNIQUE KEY `nama_kabupaten` (`nama_kabupaten`),
  MODIFY `id_kabupaten` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

ALTER TABLE `users`
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`),
  MODIFY `id_user` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

ALTER TABLE `rekening`
  ADD PRIMARY KEY (`id_rekening`),
  ADD UNIQUE KEY `id_pemilik` (`id_pemilik`),
  MODIFY `id_rekening` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

ALTER TABLE `homestay`
  ADD PRIMARY KEY (`id_homestay`),
  ADD KEY `id_pemilik` (`id_pemilik`),
  ADD KEY `id_kabupaten` (`id_kabupaten`),
  ADD KEY `id_admin` (`id_admin`),
  MODIFY `id_homestay` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

ALTER TABLE `reservasi`
  ADD PRIMARY KEY (`id_reservasi`),
  ADD UNIQUE KEY `kode_pesanan` (`kode_pesanan`),
  ADD KEY `id_tamu` (`id_tamu`),
  ADD KEY `id_homestay` (`id_homestay`),
  MODIFY `id_reservasi` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `pembayaran`
  ADD PRIMARY KEY (`id_pembayaran`),
  ADD UNIQUE KEY `id_reservasi` (`id_reservasi`),
  ADD KEY `id_rekening` (`id_rekening`),
  MODIFY `id_pembayaran` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `rekening`
  ADD CONSTRAINT `fk_rekening_pemilik` FOREIGN KEY (`id_pemilik`) REFERENCES `users` (`id_user`) ON DELETE CASCADE;

ALTER TABLE `homestay`
  ADD CONSTRAINT `fk_homestay_pemilik` FOREIGN KEY (`id_pemilik`) REFERENCES `users` (`id_user`),
  ADD CONSTRAINT `fk_homestay_kabupaten` FOREIGN KEY (`id_kabupaten`) REFERENCES `kabupaten` (`id_kabupaten`),
  ADD CONSTRAINT `fk_homestay_admin` FOREIGN KEY (`id_admin`) REFERENCES `users` (`id_user`);

ALTER TABLE `reservasi`
  ADD CONSTRAINT `fk_reservasi_tamu` FOREIGN KEY (`id_tamu`) REFERENCES `users` (`id_user`),
  ADD CONSTRAINT `fk_reservasi_homestay` FOREIGN KEY (`id_homestay`) REFERENCES `homestay` (`id_homestay`);

ALTER TABLE `pembayaran`
  ADD CONSTRAINT `fk_pembayaran_reservasi` FOREIGN KEY (`id_reservasi`) REFERENCES `reservasi` (`id_reservasi`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_pembayaran_rekening` FOREIGN KEY (`id_rekening`) REFERENCES `rekening` (`id_rekening`);

COMMIT;