CREATE DATABASE IF NOT EXISTS PerpusKu;
CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;  

USE PerpusKu;

CREATE TABLE IF NOT EXISTS buku (
    id_buku INT AUTO_INCREMENT PRIMARY KEY,
    judul VARCHAR(30) NOT NULL,
    penulis VARCHAR(30) NOT NULL,
    tahun_terbit YEAR NOT NULL,
    jenis_buku ENUM('Fiksi', 'Non-Fiksi') NOT NULL,
    stok INT NOT NULL
)

CREATE TABLE IF NOT EXISTS peminjam (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    telepon VARCHAR(20)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS peminjaman (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_koleksi INT NOT NULL,
    id_peminjam INT NOT NULL,
    tgl_pinjam DATE NOT NULL,
    batas_kembali DATE NOT NULL,
    tgl_kembali DATE NULL,
    denda INT NOT NULL DEFAULT 0,
    status ENUM('Dipinjam', 'Dikembalikan') NOT NULL DEFAULT 'Dipinjam',
    FOREIGN KEY (id_koleksi) REFERENCES koleksi(id),
    FOREIGN KEY (id_peminjam) REFERENCES peminjam(id)
) ENGINE=InnoDB;
