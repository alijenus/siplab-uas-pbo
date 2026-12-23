# SIPLab - Sistem Informasi Peminjaman Alat Laboratorium

UAS Praktek Pemrograman Berorientasi Objek (SOB213)
Nama: Ali Akbar Jendral Nusantara | NIM: (isi NIM lengkap) | Varian: 0 (SIPLab)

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
1. VS Code: **File > Open Folder**, pilih folder `siplab`, tunggu proyek Java selesai dimuat.
2. Buka `src/main/java/siplab/Main.java`, klik **Run**.
3. Login: `admin` / `admin123`

Contoh polymorphism di konsol: jalankan `DemoPolimorfisme.java` (tanpa database).

Bila Maven terpasang: `mvn package`, lalu `java -jar target/siplab.jar`.

## Struktur package
| Package | Isi |
|---|---|
| `model` | Class data dan aturan yang di-override |
| `dao` | Semua SQL, interface `Dao<T>` |
| `service` | Aturan bisnis peminjaman |
| `view` | Form Swing |
| `util` | Koneksi, format, pesan error, pembuat PDF |
