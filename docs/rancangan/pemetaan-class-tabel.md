# Pemetaan Class dan Tabel (D1)

## 1. Class ke tabel
| Class | Tabel | Primary key | Foreign key | DAO |
|---|---|---|---|---|
| `Petugas` | `petugas` | `id` | - | `PetugasDao` |
| `Anggota` (abstract), `Mahasiswa`, `Dosen` | `anggota` | `id` | - | `AnggotaDao` |
| `Alat` (abstract), `AlatElektronik`, `AlatNonElektronik` | `alat` | `kode` | - | `AlatDao` |
| `Peminjaman` | `peminjaman` | `no` | `id_anggota`, `id_petugas` | `PeminjamanDao` |
| `DetailPeminjaman` | `detail_peminjaman` | `id` | `no_peminjaman`, `kode_alat` | `PeminjamanDao` |

## 2. Atribut ke kolom
| Class | Atribut → kolom |
|---|---|
| `Petugas` | `id` → `id`, `username` → `username`, `password` → `password` (hash SHA-256), `nama` → `nama` |
| `Anggota` | `id` → `id`, `nama` → `nama`, `noHp` → `no_hp`, `getJenis()` → `jenis` |
| `Mahasiswa` | `nim` → `nomor_induk`, `prodi` → `prodi_unit` |
| `Dosen` | `nidn` → `nomor_induk`, `unit` → `prodi_unit` |
| `Alat` | `kode` → `kode`, `nama` → `nama`, `stok` → `stok`, `getJenis()` → `jenis` |
| `Peminjaman` | `no` → `no`, `tanggal` → `tanggal`, `jatuhTempo` → `jatuh_tempo`, `anggota` → `id_anggota`, `petugas` → `id_petugas`, `status` → `status` |
| `DetailPeminjaman` | `alat` → `kode_alat`, `jumlah` → `jumlah`, `tglKembali` → `tgl_kembali`, `denda` → `denda` |

## 3. Relasi
| Relasi di class | Bentuk di database |
|---|---|
| Inheritance (`Anggota`, `Alat`) | Satu tabel per hierarki, dibedakan kolom `jenis` |
| Aggregation `Peminjaman` → `Anggota` | FK `peminjaman.id_anggota` |
| Association `Peminjaman` → `Petugas` | FK `peminjaman.id_petugas` |
| Composition `Peminjaman` → `DetailPeminjaman` | FK `detail_peminjaman.no_peminjaman`, `ON DELETE CASCADE` |
| Association `DetailPeminjaman` → `Alat` | FK `detail_peminjaman.kode_alat` |
