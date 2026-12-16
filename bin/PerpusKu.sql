CREATE DATABASE IF NOT EXISTS PerpusKu CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE PerpusKu;

CREATE TABLE IF NOT EXISTS koleksi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    judul VARCHAR(150) NOT NULL,
    penulis VARCHAR(100),
    tahun_terbit VARCHAR(4),
    jenis ENUM('Fiksi', 'Non Fiksi') NOT NULL,
    stok INT NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS anggota (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    telepon VARCHAR(20)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS peminjaman (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_koleksi INT NOT NULL,
    id_anggota INT NOT NULL,
    tgl_pinjam DATE NOT NULL,
    batas_kembali DATE NOT NULL,
    tgl_kembali DATE NULL,
    denda INT NOT NULL DEFAULT 0,
    status ENUM('Dipinjam', 'Dikembalikan') NOT NULL DEFAULT 'Dipinjam',
    FOREIGN KEY (id_koleksi) REFERENCES koleksi(id),
    FOREIGN KEY (id_anggota) REFERENCES anggota(id)
) ENGINE=InnoDB;

INSERT INTO koleksi (judul, penulis, tahun_terbit, jenis, stok) VALUES
('Laskar Pelangi', 'Andrea Hirata', '2005', 'Fiksi', 5),
('Bumi', 'Tere Liye', '2014', 'Fiksi', 3),
('Filosofi Teras', 'Henry Manampiring', '2018', 'Non-Fiksi', 4),
('Atomic Habits', 'James Clear', '2018', 'Non-Fiksi', 2);

INSERT INTO anggota (nama, telepon) VALUES
('Budi Santoso', '081234567890'),
('Siti Aminah', '082345678901');