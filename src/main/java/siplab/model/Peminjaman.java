package siplab.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Header transaksi: menunjuk Anggota dan Petugas, serta memiliki daftar DetailPeminjaman. */
public class Peminjaman {
    private String no;
    private LocalDate tanggal;
    private Anggota anggota;
    private Petugas petugas;
    private StatusPinjam status = StatusPinjam.DIPINJAM;
    private final List<DetailPeminjaman> detail = new ArrayList<>();

    public Peminjaman() {
    }

    /** Transaksi baru; nomornya dibuat PeminjamanDao saat disimpan. */
    public Peminjaman(LocalDate tanggal, Anggota anggota, Petugas petugas) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal pinjam wajib diisi.");
        }
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota wajib dipilih.");
        }
        this.tanggal = tanggal;
        this.anggota = anggota;
        this.petugas = petugas;
    }

    /** Transaksi yang dibaca kembali dari database. */
    public Peminjaman(String no, LocalDate tanggal, Anggota anggota, Petugas petugas, StatusPinjam status) {
        this(tanggal, anggota, petugas);
        this.no = no;
        this.status = status;
    }

    /** Alat yang sama tidak dibuat dua baris, melainkan jumlahnya ditambah. */
    public DetailPeminjaman tambahDetail(Alat alat, int jumlah) {
        for (DetailPeminjaman d : detail) {
            if (d.getAlat().getKode().equals(alat.getKode())) {
                d.setJumlah(d.getJumlah() + jumlah);
                return d;
            }
        }
        return tambahDetail(new DetailPeminjaman(alat, jumlah));
    }

    public DetailPeminjaman tambahDetail(DetailPeminjaman baru) {
        detail.add(baru);
        return baru;
    }

    /** getLamaPinjam() dijalankan sesuai class asli anggota: 3 hari atau 7 hari. */
    public LocalDate getJatuhTempo() {
        return tanggal.plusDays(anggota.getLamaPinjam());
    }

    public int hitungHariTerlambat(LocalDate tglKembali) {
        long selisih = ChronoUnit.DAYS.between(getJatuhTempo(), tglKembali);
        return (int) Math.max(0, selisih);
    }

    /** Menandai semua alat kembali dan menghitung dendanya. */
    public void kembalikan(LocalDate tglKembali) {
        if (status == StatusPinjam.KEMBALI) {
            throw new IllegalStateException("Transaksi " + no + " sudah dikembalikan.");
        }
        if (tglKembali.isBefore(tanggal)) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam.");
        }
        int hariTerlambat = hitungHariTerlambat(tglKembali);
        for (DetailPeminjaman d : detail) {
            d.kembalikan(tglKembali, hariTerlambat);
        }
        status = StatusPinjam.KEMBALI;
    }

    public int getTotalUnit() {
        int total = 0;
        for (DetailPeminjaman d : detail) {
            total += d.getJumlah();
        }
        return total;
    }

    public long getTotalDenda() {
        long total = 0;
        for (DetailPeminjaman d : detail) {
            total += d.getDenda();
        }
        return total;
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        this.no = no;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public StatusPinjam getStatus() {
        return status;
    }

    /** Hanya bisa dibaca; perubahan harus lewat tambahDetail(). */
    public List<DetailPeminjaman> getDetail() {
        return Collections.unmodifiableList(detail);
    }
}
