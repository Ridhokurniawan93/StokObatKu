-- ============================================================
-- DATABASE STOKOBATKU - PROJECT TIM 8
-- ============================================================

CREATE DATABASE IF NOT EXISTS `stok_obatku` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `stok_obatku`;

-- 1. Tabel users
DROP TABLE IF EXISTS `transaksi_stok`;
DROP TABLE IF EXISTS `obat`;
DROP TABLE IF EXISTS `kategori_obat`;
DROP TABLE IF EXISTS `users`;

CREATE TABLE `users` (
  `id_user` INT(11) NOT NULL AUTO_INCREMENT,
  `nama_lengkap` VARCHAR(100) NOT NULL,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password_hash` VARCHAR(255) NOT NULL,
  `role` ENUM('admin', 'petugas') NOT NULL DEFAULT 'petugas',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_user`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Initial default users (password for all: 123456)
-- Hash generated via password_hash('123456', PASSWORD_BCRYPT)
INSERT INTO `users` (`id_user`, `nama_lengkap`, `username`, `password_hash`, `role`) VALUES
(1, 'Administrator Apotek', 'admin', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'admin'),
(2, 'Ahmad Petugas', 'petugas', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'petugas');

-- 2. Tabel kategori_obat
CREATE TABLE `kategori_obat` (
  `id_kategori` INT(11) NOT NULL AUTO_INCREMENT,
  `nama_kategori` VARCHAR(100) NOT NULL,
  `deskripsi` TEXT DEFAULT NULL,
  PRIMARY KEY (`id_kategori`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `kategori_obat` (`id_kategori`, `nama_kategori`, `deskripsi`) VALUES
(1, 'Obat Bebas', 'Obat yang dapat dibeli bebas tanpa resep dokter'),
(2, 'Obat Bebas Terbatas', 'Obat bebas yang disertai dengan peringatan khusus'),
(3, 'Obat Resep', 'Obat keras yang hanya bisa dibeli menggunakan resep dokter'),
(4, 'Vitamin dan Suplemen', 'Suplemen makanan dan vitamin penunjang kesehatan'),
(5, 'Obat Herbal', 'Obat tradisional dan bahan alam');

-- 3. Tabel obat
CREATE TABLE `obat` (
  `id_obat` INT(11) NOT NULL AUTO_INCREMENT,
  `kode_obat` VARCHAR(30) NOT NULL UNIQUE,
  `nama_obat` VARCHAR(150) NOT NULL,
  `id_kategori` INT(11) NOT NULL,
  `satuan` VARCHAR(50) NOT NULL,
  `harga` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `stok_tersedia` INT(11) NOT NULL DEFAULT 0,
  `stok_minimum` INT(11) NOT NULL DEFAULT 5,
  `foto_kemasan` VARCHAR(255) DEFAULT NULL,
  `tanggal_kedaluwarsa` DATE DEFAULT NULL,
  `keterangan` TEXT DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_obat`),
  KEY `fk_obat_kategori` (`id_kategori`),
  CONSTRAINT `fk_obat_kategori` FOREIGN KEY (`id_kategori`) REFERENCES `kategori_obat` (`id_kategori`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `obat` (`id_obat`, `kode_obat`, `nama_obat`, `id_kategori`, `satuan`, `harga`, `stok_tersedia`, `stok_minimum`, `foto_kemasan`, `tanggal_kedaluwarsa`, `keterangan`) VALUES
(1, 'OBT-001', 'Paracetamol 500mg', 1, 'Strip', 12000.00, 45, 10, NULL, '2026-10-15', 'Untuk meredakan demam dan nyeri ringan'),
(2, 'OBT-002', 'Amoxicillin 500mg', 3, 'Strip', 18500.00, 4, 10, NULL, '2025-12-01', 'Antibiotik resep dokter'),
(3, 'OBT-003', 'Vitamin C 1000mg', 4, 'Botol', 45000.00, 30, 5, NULL, '2026-08-20', 'Suplemen daya tahan tubuh'),
(4, 'OBT-004', 'Bodrex Extra', 1, 'Strip', 8500.00, 3, 5, NULL, '2024-05-10', 'Obat sakit kepala'),
(5, 'OBT-005', 'Tolak Angin Cair', 5, 'Box', 24000.00, 20, 5, NULL, '2026-03-30', 'Herbal masuk angin');

-- 4. Tabel transaksi_stok
CREATE TABLE `transaksi_stok` (
  `id_transaksi` INT(11) NOT NULL AUTO_INCREMENT,
  `kode_transaksi` VARCHAR(50) NOT NULL UNIQUE,
  `id_obat` INT(11) NOT NULL,
  `id_user` INT(11) NOT NULL,
  `jenis_transaksi` ENUM('masuk', 'keluar') NOT NULL,
  `jumlah` INT(11) NOT NULL,
  `tanggal_transaksi` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `keterangan` TEXT DEFAULT NULL,
  PRIMARY KEY (`id_transaksi`),
  KEY `fk_transaksi_obat` (`id_obat`),
  KEY `fk_transaksi_user` (`id_user`),
  CONSTRAINT `fk_transaksi_obat` FOREIGN KEY (`id_obat`) REFERENCES `obat` (`id_obat`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_transaksi_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id_user`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. TRIGGER MYSQL PERBARUI STOK OTOMATIS
DELIMITER $$

DROP TRIGGER IF EXISTS `trg_update_stok_after_insert`$$

CREATE TRIGGER `trg_update_stok_after_insert`
AFTER INSERT ON `transaksi_stok`
FOR EACH ROW
BEGIN
    IF NEW.jenis_transaksi = 'masuk' THEN
        UPDATE `obat`
        SET `stok_tersedia` = `stok_tersedia` + NEW.jumlah
        WHERE `id_obat` = NEW.id_obat;
    ELSEIF NEW.jenis_transaksi = 'keluar' THEN
        UPDATE `obat`
        SET `stok_tersedia` = `stok_tersedia` - NEW.jumlah
        WHERE `id_obat` = NEW.id_obat;
    END IF;
END$$

DELIMITER ;

-- Sample initial transaction
INSERT INTO `transaksi_stok` (`id_transaksi`, `kode_transaksi`, `id_obat`, `id_user`, `jenis_transaksi`, `jumlah`, `tanggal_transaksi`, `keterangan`) VALUES
(1, 'TRX-20231001-001', 1, 1, 'masuk', 50, NOW(), 'Stok awal supplier A'),
(2, 'TRX-20231002-002', 1, 2, 'keluar', 5, NOW(), 'Penjualan resep #102');
