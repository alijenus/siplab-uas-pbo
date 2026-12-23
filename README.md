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
3. Pilih `db/siplab.sql`, lalu klik **Import/Go**.
   Script ini menghapus database `siplab` lama dan membuatnya ulang.

## Konfigurasi MySQL
Ada di `src/main/resources/db.properties`. Nilai awalnya sesuai bawaan XAMPP:
user `root`, password kosong, port 3306. Ubah file itu bila pengaturan Anda berbeda.
Untuk JAR, taruh salinan `db.properties` di folder tempat JAR dijalankan; file itu yang dipakai lebih dulu.

## Menjalankan
1. VS Code: **File > Open Folder**, pilih folder proyek ini, tunggu proyek Java selesai dimuat.
2. Buka `src/main/java/siplab/Main.java`, klik **Run**.
3. Login: `admin` / `admin123`

Contoh polymorphism di konsol (tanpa database): pilih **Demo Polimorfisme (konsol)** di panel
Run and Debug, atau jalankan `Main` dengan argumen `--demo`.

Bila Maven terpasang:
```
mvn clean package
java -jar target/siplab-1.0.jar
java -jar target/siplab-1.0.jar --demo
```
`mvn clean package` juga menjalankan 18 tes JUnit. Delapan di antaranya memakai MySQL: nyalakan
MySQL dan impor `db/siplab.sql` lebih dulu. Bila MySQL mati, delapan tes itu
dilewati, sehingga hanya 10 tes yang tercatat.

## Struktur folder
```
├── db/siplab.sql              Script DDL 5 tabel + data contoh
├── docs/                      Class diagram dan ERD (.puml = sumber PlantUML), catatan uji
├── laporan/                   Contoh hasil ekspor L1 dan L2 (PDF)
├── src/main/java/siplab/
│   ├── Main.java              Menjalankan aplikasi (--demo = contoh di konsol)
│   ├── model/                 Class data dan aturan yang di-override
│   ├── dao/                   Semua SQL, interface Dao<T>
│   ├── service/               PeminjamanService, LaporanService
│   ├── view/                  Form Swing, tanpa SQL
│   └── util/                  Koneksi, Pesan, PdfExporter, Format, Validasi, ModelFactory
├── src/main/resources/db.properties
├── src/test/java/siplab/      ModelTest, DatabaseIntegrationTest
└── pom.xml
```

## Letak setiap kebutuhan
| Kode | Kebutuhan | Letak |
|---|---|---|
| T1 | Proyek Java di VS Code | `Main.java`, `pom.xml`, README ini |
| F1 | Constructor, overloading | Class di `model`; `Alat.hitungDenda(...)`; `cari(...)` di `AnggotaDao` dan `AlatDao` |
| F2 | Encapsulation | Setter di `model`, dibantu `Validasi` |
| F3 | Inheritance | `Anggota` → `Mahasiswa`, `Dosen`; `Alat` → `AlatElektronik`, `AlatNonElektronik` |
| F4 | Polymorphism | `getBatasPinjam()`, `getLamaPinjam()`, `hitungDenda()`; dipakai di `Peminjaman` dan `PeminjamanService` |
| F5 | Modularitas | Lima package di atas; `Dao<T>` dipakai `AnggotaDao` dan `AlatDao` |
| D1 | Rancangan | `docs/class-diagram.*`, `docs/erd.*` |
| D2 | GUI dan JDBC | `view/`, `Koneksi`, `db.properties` |
| D3 | CRUD, validasi, pencarian | `MasterForm`, `AnggotaForm`, `AlatForm` beserta DAO-nya |
| D4 | Transaksi | `PeminjamanService`, `PeminjamanDao`, `TransaksiForm` |
| L1 | Bukti peminjaman | `LaporanDao.buktiPeminjaman()`, `LaporanForm`, `PratinjauDialog`, `PdfExporter` |
| L2 | Rekap per periode | `LaporanDao.rekapPeriode()`, `LaporanForm`, `PratinjauDialog`, `PdfExporter` |
| Q1 | Exception handling | `Ui.jalankan()`, `Pesan.ramah()`, try-with-resources di `dao` |
| Q2 | Pengujian | `src/test/java`, Bagian 7 Template Pengerjaan UAS PBO |
| Q3 | Catatan refactoring | Diisi di Template Pengerjaan UAS PBO |
