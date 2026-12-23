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
    jenis       ENUM('MAHASISWA','DOSEN') NOT NULL,
    nama        VARCHAR(100) NOT NULL,
    no_hp       VARCHAR(15)  NOT NULL,
    nomor_induk VARCHAR(20)  NOT NULL,           -- NIM atau NIDN
    prodi_unit  VARCHAR(100) NOT NULL,           -- prodi atau unit kerja
    PRIMARY KEY (id),
    UNIQUE KEY uk_anggota_nomor_induk (nomor_induk)
) ENGINE=InnoDB;

CREATE TABLE alat (
    kode  VARCHAR(10)  NOT NULL,
    nama  VARCHAR(100) NOT NULL,
    jenis ENUM('ELEKTRONIK','NON_ELEKTRONIK') NOT NULL,
    stok  INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (kode),
    CONSTRAINT ck_alat_stok CHECK (stok >= 0)
) ENGINE=InnoDB;

CREATE TABLE peminjaman (
    no_peminjaman VARCHAR(20) NOT NULL,
    tanggal       DATE        NOT NULL,
    id_anggota    VARCHAR(10) NOT NULL,
    id_petugas    INT         NOT NULL,
    status        ENUM('DIPINJAM','KEMBALI') NOT NULL DEFAULT 'DIPINJAM',
    PRIMARY KEY (no_peminjaman),
    CONSTRAINT fk_peminjaman_anggota FOREIGN KEY (id_anggota) REFERENCES anggota (id),
    CONSTRAINT fk_peminjaman_petugas FOREIGN KEY (id_petugas) REFERENCES petugas (id)
) ENGINE=InnoDB;

CREATE TABLE detail_peminjaman (
    id            INT         NOT NULL AUTO_INCREMENT,
    no_peminjaman VARCHAR(20) NOT NULL,
    kode_alat     VARCHAR(10) NOT NULL,
    jumlah        INT         NOT NULL,
    tgl_kembali   DATE        NULL,              -- NULL = belum kembali
    denda         BIGINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT ck_detail_jumlah CHECK (jumlah > 0),
    CONSTRAINT fk_detail_peminjaman FOREIGN KEY (no_peminjaman)
        REFERENCES peminjaman (no_peminjaman) ON DELETE CASCADE,
    CONSTRAINT fk_detail_alat FOREIGN KEY (kode_alat) REFERENCES alat (kode)
) ENGINE=InnoDB;

-- ------------------------------ DATA CONTOH ---------------------------
-- Login aplikasi: admin / admin123
INSERT INTO petugas (username, password, nama) VALUES
('admin',   SHA2('admin123', 256),   'Administrator Laboratorium'),
('petugas', SHA2('petugas123', 256), 'Petugas Laboratorium');

INSERT INTO anggota (id, jenis, nama, no_hp, nomor_induk, prodi_unit) VALUES
('AGT001', 'MAHASISWA', 'Budi Santoso',      '081234567801', '202651001',  'Sistem Informasi'),
('AGT002', 'MAHASISWA', 'Citra Lestari',     '081234567802', '202651002',  'Sistem Informasi'),
('AGT003', 'MAHASISWA', 'Dimas Prakoso',     '081234567803', '202651003',  'Teknik Informatika'),
('AGT004', 'MAHASISWA', 'Eka Wulandari',     '081234567804', '202651004',  'Teknik Elektro'),
('AGT005', 'DOSEN',     'Dr. Hendra Wijaya', '081234567805', '0610018801', 'Lab Jaringan'),
('AGT006', 'DOSEN',     'Rina Kusumawati',   '081234567806', '0610018802', 'Lab Multimedia');

-- Stok = jumlah yang tersedia di lab (yang sedang dipinjam sudah dikurangi)
INSERT INTO alat (kode, nama, jenis, stok) VALUES
('ALT001', 'Osiloskop Digital', 'ELEKTRONIK',      4),
('ALT002', 'Multimeter',        'ELEKTRONIK',     10),
('ALT003', 'Laptop Praktikum',  'ELEKTRONIK',      8),
('ALT004', 'Jangka Sorong',     'NON_ELEKTRONIK', 12),
('ALT005', 'Gelas Ukur 500 mL', 'NON_ELEKTRONIK', 19),
('ALT006', 'Tripod Kamera',     'NON_ELEKTRONIK',  6),
('ALT007', 'Proyektor',         'ELEKTRONIK',      3);

INSERT INTO peminjaman (no_peminjaman, tanggal, id_anggota, id_petugas, status) VALUES
('PJ-20261201-001', '2026-12-01', 'AGT001', 1, 'KEMBALI'),    -- terlambat 2 hari
('PJ-20261205-001', '2026-12-05', 'AGT005', 2, 'KEMBALI'),    -- tepat waktu
('PJ-20261214-001', '2026-12-14', 'AGT002', 1, 'DIPINJAM');   -- belum kembali

INSERT INTO detail_peminjaman (no_peminjaman, kode_alat, jumlah, tgl_kembali, denda) VALUES
('PJ-20261201-001', 'ALT002', 1, '2026-12-06', 10000),
('PJ-20261201-001', 'ALT004', 1, '2026-12-06',  4000),
('PJ-20261205-001', 'ALT003', 2, '2026-12-10',     0),
('PJ-20261205-001', 'ALT006', 1, '2026-12-10',     0),
('PJ-20261214-001', 'ALT001', 1, NULL,             0),
('PJ-20261214-001', 'ALT005', 1, NULL,             0);
