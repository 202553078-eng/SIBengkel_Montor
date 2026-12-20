-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 20 Des 2026 pada 02.19
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `sibengkel`
--
CREATE DATABASE IF NOT EXISTS `sibengkel` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `sibengkel`;

-- --------------------------------------------------------

--
-- Struktur dari tabel `detail_servis`
--

DROP TABLE IF EXISTS `detail_servis`;
CREATE TABLE `detail_servis` (
  `id` int(11) NOT NULL,
  `no_servis` varchar(20) NOT NULL,
  `kode_item` varchar(10) NOT NULL,
  `jumlah` int(11) NOT NULL CHECK (`jumlah` > 0),
  `harga_satuan` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `detail_servis`
--

INSERT INTO `detail_servis` (`id`, `no_servis`, `kode_item`, `jumlah`, `harga_satuan`) VALUES
(1, 'SRV-20261201-001', 'JS-001', 1, 25000.00),
(2, 'SRV-20261201-001', 'SP-001', 1, 45000.00),
(3, 'SRV-20261203-001', 'JS-002', 1, 75000.00),
(4, 'SRV-20261203-001', 'SP-003', 2, 18000.00),
(5, 'SRV-20261203-001', 'SP-002', 1, 60000.00),
(6, 'SRV-20261205-001', 'JS-005', 1, 90000.00),
(7, 'SRV-20261205-001', 'SP-005', 1, 135000.00);

-- --------------------------------------------------------

--
-- Struktur dari tabel `item_servis`
--

DROP TABLE IF EXISTS `item_servis`;
CREATE TABLE `item_servis` (
  `kode` varchar(10) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `jenis` enum('JASA','SPAREPART') NOT NULL,
  `harga` decimal(12,2) NOT NULL CHECK (`harga` >= 0),
  `stok` int(11) NOT NULL DEFAULT 0 CHECK (`stok` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `item_servis`
--

INSERT INTO `item_servis` (`kode`, `nama`, `jenis`, `harga`, `stok`) VALUES
('JS-001', 'Ganti Oli', 'JASA', 25000.00, 0),
('JS-002', 'Tune Up', 'JASA', 75000.00, 0),
('JS-003', 'Servis Rem', 'JASA', 40000.00, 0),
('JS-004', 'Ganti Ban', 'JASA', 30000.00, 0),
('JS-005', 'Servis CVT', 'JASA', 90000.00, 0),
('SP-001', 'Oli Mesin 0.8L', 'SPAREPART', 45000.00, 19),
('SP-002', 'Kampas Rem Depan', 'SPAREPART', 60000.00, 9),
('SP-003', 'Busi', 'SPAREPART', 18000.00, 28),
('SP-004', 'Ban Luar 80/90-14', 'SPAREPART', 210000.00, 8),
('SP-005', 'V-Belt CVT', 'SPAREPART', 135000.00, 5);

-- --------------------------------------------------------

--
-- Struktur dari tabel `pelanggan`
--

DROP TABLE IF EXISTS `pelanggan`;
CREATE TABLE `pelanggan` (
  `id` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `no_hp` varchar(15) NOT NULL,
  `jenis` enum('REGULER','MEMBER') NOT NULL,
  `alamat` varchar(150) DEFAULT NULL,
  `no_member` varchar(20) DEFAULT NULL,
  `tgl_bergabung` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `pelanggan`
--

INSERT INTO `pelanggan` (`id`, `nama`, `no_hp`, `jenis`, `alamat`, `no_member`, `tgl_bergabung`) VALUES
(1, 'Budi Santoso', '081234567890', 'REGULER', 'Jl. Sunan Muria No. 1, Kudus', NULL, NULL),
(2, 'Siti Aminah', '085678901234', 'MEMBER', NULL, 'MBR-001', '2026-01-10'),
(3, 'Agus Prasetyo', '081311223344', 'REGULER', 'Jl. Ahmad Yani No. 12, Kudus', NULL, NULL),
(4, 'Dewi Lestari', '082122334455', 'MEMBER', NULL, 'MBR-002', '2026-03-05'),
(5, 'Rizky Pratama', '087711223344', 'REGULER', 'Jl. Jepara Km 3, Kudus', NULL, NULL),
(6, 'Maya Sari', '089955667788', 'MEMBER', NULL, 'MBR-003', '2026-05-20');

-- --------------------------------------------------------

--
-- Struktur dari tabel `petugas`
--

DROP TABLE IF EXISTS `petugas`;
CREATE TABLE `petugas` (
  `id` int(11) NOT NULL,
  `username` varchar(30) NOT NULL,
  `password` varchar(64) NOT NULL,
  `nama` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `petugas`
--

INSERT INTO `petugas` (`id`, `username`, `password`, `nama`) VALUES
(1, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Petugas Bengkel'),
(2, 'kasir', 'f02b7c1e519e4fa436147f7e1399974f9510aa9c8e0cb8be29151eb540f9d214', 'Kasir Bengkel');

-- --------------------------------------------------------

--
-- Struktur dari tabel `servis`
--

DROP TABLE IF EXISTS `servis`;
CREATE TABLE `servis` (
  `no` varchar(20) NOT NULL,
  `tanggal` date NOT NULL,
  `id_pelanggan` int(11) NOT NULL,
  `id_petugas` int(11) NOT NULL,
  `plat_motor` varchar(12) NOT NULL,
  `status` enum('PROSES','SELESAI') NOT NULL DEFAULT 'PROSES'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `servis`
--

INSERT INTO `servis` (`no`, `tanggal`, `id_pelanggan`, `id_petugas`, `plat_motor`, `status`) VALUES
('SRV-20261201-001', '2026-12-01', 1, 1, 'K 1234 AB', 'SELESAI'),
('SRV-20261203-001', '2026-12-03', 2, 1, 'K 5678 CD', 'SELESAI'),
('SRV-20261205-001', '2026-12-05', 4, 2, 'K 9012 EF', 'PROSES');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `detail_servis`
--
ALTER TABLE `detail_servis`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_detail_servis` (`no_servis`),
  ADD KEY `fk_detail_item` (`kode_item`);

--
-- Indeks untuk tabel `item_servis`
--
ALTER TABLE `item_servis`
  ADD PRIMARY KEY (`kode`);

--
-- Indeks untuk tabel `pelanggan`
--
ALTER TABLE `pelanggan`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `no_member` (`no_member`);

--
-- Indeks untuk tabel `petugas`
--
ALTER TABLE `petugas`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indeks untuk tabel `servis`
--
ALTER TABLE `servis`
  ADD PRIMARY KEY (`no`),
  ADD KEY `fk_servis_pelanggan` (`id_pelanggan`),
  ADD KEY `fk_servis_petugas` (`id_petugas`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `detail_servis`
--
ALTER TABLE `detail_servis`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT untuk tabel `pelanggan`
--
ALTER TABLE `pelanggan`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT untuk tabel `petugas`
--
ALTER TABLE `petugas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `detail_servis`
--
ALTER TABLE `detail_servis`
  ADD CONSTRAINT `fk_detail_item` FOREIGN KEY (`kode_item`) REFERENCES `item_servis` (`kode`),
  ADD CONSTRAINT `fk_detail_servis` FOREIGN KEY (`no_servis`) REFERENCES `servis` (`no`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `servis`
--
ALTER TABLE `servis`
  ADD CONSTRAINT `fk_servis_pelanggan` FOREIGN KEY (`id_pelanggan`) REFERENCES `pelanggan` (`id`),
  ADD CONSTRAINT `fk_servis_petugas` FOREIGN KEY (`id_petugas`) REFERENCES `petugas` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
