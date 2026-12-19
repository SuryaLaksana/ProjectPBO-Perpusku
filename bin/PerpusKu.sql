CREATE DATABASE IF NOT EXISTS perpusku
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE perpusku;

CREATE TABLE IF NOT EXISTS buku (
    id INT AUTO_INCREMENT PRIMARY KEY,
    judul VARCHAR(150) NOT NULL,
    penulis VARCHAR(100),
    tahun_terbit VARCHAR(4),
    kategori VARCHAR(50) NOT NULL,
    stok INT NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS peminjam (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    telepon VARCHAR(20) NOT NULL UNIQUE,
    jenis_peminjam ENUM('MEMBER', 'UMUM') NOT NULL DEFAULT 'UMUM',
    id_member VARCHAR(10) NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS peminjaman (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_buku INT NOT NULL,
    id_peminjam INT NOT NULL,
    tgl_pinjam DATE NOT NULL,
    batas_kembali DATE NOT NULL,
    tgl_kembali DATE NULL,
    denda INT NOT NULL DEFAULT 0,
    status ENUM('Dipinjam', 'Dikembalikan') NOT NULL DEFAULT 'Dipinjam',
    FOREIGN KEY (id_buku) REFERENCES buku(id),
    FOREIGN KEY (id_peminjam) REFERENCES peminjam(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS petugas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    telepon VARCHAR(20) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

INSERT INTO petugas (nama, telepon, username, password) VALUES
('Admin Perpus', '081200000001', 'admin', 'admin123');

INSERT INTO buku (judul, penulis, tahun_terbit, kategori, stok) VALUES
('Laskar Pelangi', 'Andrea Hirata', '2005', 'Fiksi', 5),
('Bumi', 'Tere Liye', '2014', 'Fiksi', 3),
('Filosofi Teras', 'Henry Manampiring', '2018', 'Non-Fiksi', 4),
('Atomic Habits', 'James Clear', '2018', 'Non-Fiksi', 2);

INSERT INTO peminjam (nama, telepon, jenis_peminjam, id_member) VALUES
('Budi Santoso', '081234567890', 'MEMBER', 'MBR0001'),
('Siti Aminah', '082345678901', 'UMUM', NULL);

ALTER TABLE peminjaman
ADD COLUMN jumlah_perpanjang INT NOT NULL DEFAULT 0 AFTER status;
