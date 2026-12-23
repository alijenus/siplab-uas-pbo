package siplab.model;

import java.time.LocalDate;

/** Satu baris alat di dalam Peminjaman (composition: tidak berdiri sendiri tanpa Peminjaman). */
public class DetailPeminjaman {
    private Alat alat;
    private int jumlah;
    private LocalDate tglKembali;
    private int denda;

    public DetailPeminjaman() {
    }

    public DetailPeminjaman(Alat alat, int jumlah) {
        setAlat(alat);
        setJumlah(jumlah);
    }

    public DetailPeminjaman(Alat alat, int jumlah, LocalDate tglKembali, int denda) {
        this(alat, jumlah);
        this.tglKembali = tglKembali;
        this.denda = denda;
    }

    /** `alat` bertipe superclass, jadi hitungDenda() milik subclass yang berjalan (dynamic binding). */
    void kembalikan(LocalDate tanggal, int hariTerlambat) {
        this.tglKembali = tanggal;
        this.denda = alat.hitungDenda(hariTerlambat, jumlah);
    }

    public Alat getAlat() {
        return alat;
    }

    public void setAlat(Alat alat) {
        if (alat == null) {
            throw new IllegalArgumentException("Alat wajib dipilih.");
        }
        this.alat = alat;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pinjam minimal 1.");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public int getDenda() {
        return denda;
    }
}
