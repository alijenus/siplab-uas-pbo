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
    private LocalDate jatuhTempo;
    private Anggota anggota;
    private Petugas petugas;
    private StatusPeminjaman status = StatusPeminjaman.DIPINJAM;
    private final List<DetailPeminjaman> daftarDetail = new ArrayList<>();

    public Peminjaman() {
    }

    /** Transaksi baru: jatuh tempo dihitung dari lama pinjam jenis anggota. */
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
        this.jatuhTempo = tanggal.plusDays(anggota.getLamaPinjam());
    }

    /** Transaksi yang dibaca kembali dari database. */
    public Peminjaman(String no, LocalDate tanggal, LocalDate jatuhTempo, Anggota anggota,
                      Petugas petugas, StatusPeminjaman status) {
        this(tanggal, anggota, petugas);
        this.no = no;
        this.jatuhTempo = jatuhTempo;
        this.status = status;
    }

    /** Alat yang sama tidak dibuat dua baris, melainkan jumlahnya ditambah. */
    public void tambahDetail(Alat alat, int jumlah) {
        for (DetailPeminjaman detail : daftarDetail) {
            if (detail.getAlat().getKode().equals(alat.getKode())) {
                detail.setJumlah(detail.getJumlah() + jumlah);
                return;
            }
        }
        tambahDetail(new DetailPeminjaman(alat, jumlah));
    }

    public void tambahDetail(DetailPeminjaman detail) {
        daftarDetail.add(detail);
    }

    public int getTotalUnit() {
        int total = 0;
        for (DetailPeminjaman detail : daftarDetail) {
            total += detail.getJumlah();
        }
        return total;
    }

    public int hitungHariTerlambat(LocalDate tanggalKembali) {
        long selisih = ChronoUnit.DAYS.between(jatuhTempo, tanggalKembali);
        return (int) Math.max(0, selisih);
    }

    /** Menandai semua alat kembali dan menghitung dendanya. */
    public void kembalikan(LocalDate tanggalKembali) {
        if (status == StatusPeminjaman.KEMBALI) {
            throw new IllegalArgumentException("Peminjaman " + no + " sudah dikembalikan.");
        }
        if (tanggalKembali.isBefore(tanggal)) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam.");
        }
        int hariTerlambat = hitungHariTerlambat(tanggalKembali);
        for (DetailPeminjaman detail : daftarDetail) {
            detail.kembalikan(tanggalKembali, hariTerlambat);
        }
        status = StatusPeminjaman.KEMBALI;
    }

    public int getTotalDenda() {
        int total = 0;
        for (DetailPeminjaman detail : daftarDetail) {
            total += detail.getDenda();
        }
        return total;
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        this.no = Validasi.wajib(no, "Nomor peminjaman", 20);
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public LocalDate getJatuhTempo() {
        return jatuhTempo;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public StatusPeminjaman getStatus() {
        return status;
    }

    /** Hanya bisa dibaca; perubahan harus lewat tambahDetail(). */
    public List<DetailPeminjaman> getDaftarDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }
}
