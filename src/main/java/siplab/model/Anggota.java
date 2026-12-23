package siplab.model;

import siplab.util.Validasi;

/** Superclass semua peminjam. Abstract: yang dibuat selalu Mahasiswa atau Dosen. */
public abstract class Anggota {
    private String id;
    private String nama;
    private String noHp;

    protected Anggota() {
    }

    protected Anggota(String id, String nama, String noHp) {
        setId(id);
        setNama(nama);
        setNoHp(noHp);
    }

    /** Jumlah unit alat maksimum yang boleh dipinjam bersamaan. */
    public abstract int getBatasPinjam();

    /** Lama pinjam dalam hari. */
    public abstract int getLamaPinjam();

    /** Isi kolom `jenis` di tabel anggota. */
    public abstract String getJenis();

    /** NIM untuk mahasiswa, NIDN untuk dosen. */
    public abstract String getNomorInduk();

    /** Prodi untuk mahasiswa, unit kerja untuk dosen. */
    public abstract String getProdiUnit();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = Validasi.wajib(id, "Kode anggota", 10);
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.wajib(nama, "Nama", 100);
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = Validasi.angka(noHp, "No. HP", 8, 15);
    }

    /** Teks yang tampil di combo box. */
    @Override
    public String toString() {
        return id + " - " + nama + " (" + getJenis() + ")";
    }
}
