# SIPLab - Sistem Informasi Peminjaman Alat Laboratorium

UAS Praktek Pemrograman Berorientasi Objek (SOB213)
Nama: Ali Akbar Jendral Nusantara | NIM: 202553100 | Varian: 0 (SIPLab)

## Kebutuhan
- JDK 17 atau lebih baru
- Visual Studio Code + Extension Pack for Java
- XAMPP (MySQL/MariaDB)
- Internet saat pertama kali dibuka (Maven mengunduh library)

## Menyiapkan database
1. Buka XAMPP Control Panel, Start **Apache** dan **MySQL**.
2. Buka http://localhost/phpmyadmin, pilih tab **Import**.
3. Pilih `database/siplab.sql`, lalu klik **Import/Go**.
   Script ini menghapus database `siplab` lama dan membuatnya ulang.

## Konfigurasi MySQL
Ada di `src/main/resources/db.properties`. Nilai awalnya sesuai bawaan XAMPP:
user `root`, password kosong, port 3306. Ubah file itu bila pengaturan Anda berbeda.

## Menjalankan
1. VS Code: **File > Open Folder**, pilih folder proyek ini, tunggu proyek Java selesai dimuat.
2. Buka `src/main/java/siplab/Main.java`, klik **Run**.
3. Login: `admin` / `admin123`

Contoh polymorphism di konsol: jalankan `DemoPolimorfisme.java` (tanpa database).

Bila Maven terpasang: `mvn package`, lalu `java -jar target/siplab.jar`.

## Struktur folder
```
├── database/siplab.sql        Script DDL 5 tabel + data contoh
├── docs/rancangan/            Class diagram, ERD, pemetaan class-tabel
├── docs/hasil-uji.txt         Catatan 10 kasus uji black-box
├── laporan/                   Contoh hasil cetak L1 dan L2 (PDF)
├── src/main/java/siplab/
│   ├── Main.java              Menjalankan aplikasi
│   ├── DemoPolimorfisme.java  Contoh polymorphism di konsol
│   ├── model/                 Class data dan aturan yang di-override
│   ├── dao/                   Semua SQL, interface Dao<T>
│   ├── service/               Aturan bisnis peminjaman
│   ├── view/                  Form Swing
│   └── util/                  Koneksi, format, pesan error, pembuat PDF
├── src/main/resources/db.properties
└── pom.xml
```

## Letak setiap kebutuhan
| Kode | Kebutuhan | Letak |
|---|---|---|
| T1 | Proyek Java di VS Code | `Main.java`, `pom.xml`, README ini |
| F1 | Constructor, overloading | Class di `model`; `cari(...)` di `AnggotaDao` dan `AlatDao` |
| F2 | Encapsulation | Setter di `model`, dibantu `Validasi` |
| F3 | Inheritance | `Anggota` → `Mahasiswa`, `Dosen`; `Alat` → `AlatElektronik`, `AlatNonElektronik` |
| F4 | Polymorphism | `getBatasPinjam()`, `getLamaPinjam()`, `hitungDenda()`; dipakai di `Peminjaman` dan `PeminjamanService` |
| F5 | Modularitas | Lima package di atas; `Dao<T>` dipakai `AnggotaDao` dan `AlatDao` |
| D1 | Rancangan | `docs/rancangan/` (sketsa form diisi di template) |
| D2 | GUI dan JDBC | `view/`, `Koneksi`, `db.properties` |
| D3 | CRUD, validasi, pencarian | `MasterForm`, `AnggotaForm`, `AlatForm` beserta DAO-nya |
| D4 | Transaksi | `PeminjamanService`, `PeminjamanDao`, `TransaksiForm` (tab `PanelPinjam` dan `PanelKembali`) |
| L1 | Bukti peminjaman | `LaporanPdf.buktiPeminjaman()`, `PreviewDialog` |
| L2 | Rekap per periode | `LaporanDao`, `LaporanPdf.rekapPeriode()`, `RekapForm` |
| Q1 | Exception handling | `Ui.jalankan()`, `PesanDatabase`, try-with-resources di `dao` |
| Q2 | Pengujian | `docs/hasil-uji.txt`, disalin ke Template Pengerjaan UAS PBO |
| Q3 | Catatan refactoring | Diisi di Template Pengerjaan UAS PBO |
