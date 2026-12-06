-- Skrip Pembuatan Basis Data dan Data Contoh SIMAPAG
-- Sistem Informasi Manajemen Perlengkapan dan Anggota Mapagratwa

CREATE DATABASE IF NOT EXISTS simapag_db;
USE simapag_db;

DROP TABLE IF EXISTS transaksi_peminjaman;
DROP TABLE IF EXISTS alat_outdoor;
DROP TABLE IF EXISTS personel;

CREATE TABLE personel (
    id_personel VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    nia VARCHAR(30) NOT NULL UNIQUE,
    jenis_personel ENUM('PENGURUS', 'ANGGOTA') NOT NULL,
    keterangan VARCHAR(100) NOT NULL
);

CREATE TABLE alat_outdoor (
    kode_alat VARCHAR(20) PRIMARY KEY,
    nama_alat VARCHAR(100) NOT NULL,
    kategori VARCHAR(50) NOT NULL,
    stok INT NOT NULL CHECK (stok >= 0),
    kondisi VARCHAR(50) NOT NULL
);

CREATE TABLE transaksi_peminjaman (
    id_transaksi INT AUTO_INCREMENT PRIMARY KEY,
    id_personel VARCHAR(20) NOT NULL,
    kode_alat VARCHAR(20) NOT NULL,
    jumlah INT NOT NULL CHECK (jumlah > 0),
    tanggal_pinjam DATE NOT NULL,
    status ENUM('DIPINJAM', 'DIKEMBALIKAN') NOT NULL DEFAULT 'DIPINJAM',
    CONSTRAINT fk_transaksi_personel FOREIGN KEY (id_personel)
        REFERENCES personel(id_personel)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_transaksi_alat FOREIGN KEY (kode_alat)
        REFERENCES alat_outdoor(kode_alat)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

INSERT INTO personel (id_personel, nama, nia, jenis_personel, keterangan) VALUES
('PRS-001', 'Christian Bonardo Tambunan', 'MPG-2024-001', 'PENGURUS', 'Ketua Bidang Logistik'),
('PRS-002', 'Rizky Pratama', 'MPG-2024-002', 'PENGURUS', 'Ketua Umum'),
('PRS-003', 'Siti Rahmawati', 'MPG-2025-011', 'ANGGOTA', 'Angkatan XV'),
('PRS-004', 'Dimas Saputra', 'MPG-2025-014', 'ANGGOTA', 'Angkatan XV');

INSERT INTO alat_outdoor (kode_alat, nama_alat, kategori, stok, kondisi) VALUES
('ALT-001', 'Tenda Dome Kapasitas 4 Orang', 'Tenda', 5, 'Baik'),
('ALT-002', 'Carrier Eiger 60L', 'Tas Gunung', 8, 'Baik'),
('ALT-003', 'Kompor Portable & Nesting', 'Alat Masak', 6, 'Baik'),
('ALT-004', 'Kompas Bidik & Peta Topografi', 'Navigasi', 4, 'Baik'),
('ALT-005', 'Tali Karmantel Dinamis 50m', 'Panjat Tebing', 2, 'Layak Pakai');

INSERT INTO transaksi_peminjaman (id_personel, kode_alat, jumlah, tanggal_pinjam, status) VALUES
('PRS-001', 'ALT-001', 2, '2026-11-28', 'DIPINJAM'),
('PRS-003', 'ALT-002', 1, '2026-11-25', 'DIKEMBALIKAN'),
('PRS-004', 'ALT-003', 2, '2026-12-01', 'DIPINJAM');