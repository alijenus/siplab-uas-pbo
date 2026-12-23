-- =====================================================================
-- SIPLab - Sistem Informasi Peminjaman Alat Laboratorium
-- Script DDL 5 tabel + data contoh (MySQL 8 / MariaDB XAMPP)
-- PERHATIAN: script ini menghapus database `siplab` lama lalu membuat ulang.
-- =====================================================================
DROP DATABASE IF EXISTS siplab;
CREATE DATABASE siplab CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE siplab;

CREATE TABLE petugas (
    id       INT          NOT NULL AUTO_INCREMENT,
    username VARCHAR(30)  NOT NULL,
    password CHAR(64)     NOT NULL,              -- hash SHA-256
    nama     VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_petugas_username (username)
) ENGINE=InnoDB;

-- Mahasiswa dan Dosen disimpan di satu tabel, dibedakan kolom `jenis`
CREATE TABLE anggota (
    id          VARCHAR(10)  NOT NULL,
    jenis       VARCHAR(20)  NOT NULL,           -- Mahasiswa / Dosen
    nama        VARCHAR(100) NOT NULL,
    no_hp       VARCHAR(15)  NOT NULL,
    nomor_induk VARCHAR(20)  NOT NULL,           -- NIM atau NIDN
    prodi_unit  VARCHAR(100) NOT NULL,           -- prodi atau unit kerja
    PRIMARY KEY (id),
    UNIQUE KEY uk_anggota_nomor_induk (nomor_induk)
) ENGINE=InnoDB;

CREATE TABLE alat (
    kode  VARCHAR(10)  NOT NULL,
    jenis VARCHAR(20)  NOT NULL,                 -- Elektronik / NonElektronik
    nama  VARCHAR(100) NOT NULL,
    stok  INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (kode)
) ENGINE=InnoDB;

CREATE TABLE peminjaman (
    no          VARCHAR(20) NOT NULL,
    tanggal     DATE        NOT NULL,
    jatuh_tempo DATE        NOT NULL,
    id_anggota  VARCHAR(10) NOT NULL,
    id_petugas  INT         NOT NULL,
    status      VARCHAR(10) NOT NULL,            -- DIPINJAM / KEMBALI
    PRIMARY KEY (no),
    CONSTRAINT fk_peminjaman_anggota FOREIGN KEY (id_anggota) REFERENCES anggota (id),
    CONSTRAINT fk_peminjaman_petugas FOREIGN KEY (id_petugas) REFERENCES petugas (id)
) ENGINE=InnoDB;

CREATE TABLE detail_peminjaman (
    id            INT         NOT NULL AUTO_INCREMENT,
    no_peminjaman VARCHAR(20) NOT NULL,
    kode_alat     VARCHAR(10) NOT NULL,
    jumlah        INT         NOT NULL,
    tgl_kembali   DATE        NULL,              -- NULL = belum kembali
    denda         INT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_detail (no_peminjaman, kode_alat),
    CONSTRAINT fk_detail_peminjaman FOREIGN KEY (no_peminjaman) REFERENCES peminjaman (no) ON DELETE CASCADE,
    CONSTRAINT fk_detail_alat FOREIGN KEY (kode_alat) REFERENCES alat (kode)
) ENGINE=InnoDB;

-- ------------------------------ DATA CONTOH ---------------------------
-- Login aplikasi: admin / admin123
INSERT INTO petugas (username, password, nama) VALUES
('admin',   SHA2('admin123', 256),   'Ali Akbar Jendral Nusantara'),
('petugas', SHA2('petugas123', 256), 'Petugas Laboratorium');

INSERT INTO anggota (id, jenis, nama, no_hp, nomor_induk, prodi_unit) VALUES
('A001', 'Mahasiswa', 'Budi Santoso',      '081234567801', '202553101',  'Sistem Informasi'),
('A002', 'Mahasiswa', 'Siti Rahmawati',    '081234567802', '202553102',  'Sistem Informasi'),
('A003', 'Mahasiswa', 'Dimas Prasetyo',    '081234567803', '202551103',  'Teknik Informatika'),
('A004', 'Dosen',     'Rina Wulandari',    '081234567804', '0612345601', 'Fakultas Teknik'),
('A005', 'Dosen',     'Agus Setiawan',     '081234567805', '0612345602', 'Lab Jaringan'),
('A006', 'Mahasiswa', 'Nur Hidayah',       '081234567806', '202552104',  'Teknik Elektro');

-- Stok = jumlah yang tersedia di lab (yang sedang dipinjam sudah dikurangi)
INSERT INTO alat (kode, jenis, nama, stok) VALUES
('E001', 'Elektronik',    'Multimeter Digital',  8),
('E002', 'Elektronik',    'Osiloskop',           3),
('E003', 'Elektronik',    'Arduino Uno R3',     14),
('E004', 'Elektronik',    'Proyektor',           2),
('N001', 'NonElektronik', 'Obeng Set',          10),
('N002', 'NonElektronik', 'Tang Crimping',       5),
('N003', 'NonElektronik', 'Kabel LAN 5 Meter',  20);

INSERT INTO peminjaman (no, tanggal, jatuh_tempo, id_anggota, id_petugas, status) VALUES
('PJ-20261201-001', '2026-12-01', '2026-12-04', 'A001', 1, 'KEMBALI'),   -- terlambat 2 hari
('PJ-20261203-001', '2026-12-03', '2026-12-10', 'A004', 1, 'KEMBALI'),   -- tepat waktu
('PJ-20261207-001', '2026-12-07', '2026-12-10', 'A002', 2, 'KEMBALI'),   -- terlambat 3 hari
('PJ-20261214-001', '2026-12-14', '2026-12-17', 'A003', 1, 'DIPINJAM');  -- belum kembali

INSERT INTO detail_peminjaman (no_peminjaman, kode_alat, jumlah, tgl_kembali, denda) VALUES
('PJ-20261201-001', 'E001', 1, '2026-12-06', 10000),
('PJ-20261201-001', 'N001', 1, '2026-12-06',  4000),
('PJ-20261203-001', 'E004', 1, '2026-12-09',     0),
('PJ-20261203-001', 'N003', 3, '2026-12-09',     0),
('PJ-20261207-001', 'N002', 2, '2026-12-13', 12000),
('PJ-20261214-001', 'E003', 1, NULL,             0),
('PJ-20261214-001', 'N001', 1, NULL,             0);
