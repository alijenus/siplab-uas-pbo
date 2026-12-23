package siplab.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import siplab.dao.LaporanDao;
import siplab.dao.PeminjamanDao;
import siplab.model.Anggota;
import siplab.model.Peminjaman;
import siplab.model.RekapAnggota;
import siplab.util.AturanBisnisException;

/** Aturan bisnis peminjaman. Form hanya memanggil class ini, tidak memeriksa aturan sendiri. */
public class PeminjamanService {
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final LaporanDao laporanDao = new LaporanDao();

    public void pinjam(Peminjaman peminjaman) throws SQLException {
        if (peminjaman.getDaftarDetail().isEmpty()) {
            throw new AturanBisnisException("Tambahkan minimal satu alat.");
        }
        tolakTanggalMasaDepan(peminjaman.getTanggal());
        periksaBatasPinjam(peminjaman);
        peminjamanDao.simpan(peminjaman);
    }

    /** getBatasPinjam() dijalankan sesuai class asli anggota, tanpa if jenis. */
    private void periksaBatasPinjam(Peminjaman peminjaman) throws SQLException {
        Anggota anggota = peminjaman.getAnggota();
        int masihDipinjam = peminjamanDao.hitungUnitDipinjam(anggota.getId());
        int diminta = peminjaman.getTotalUnit();
        if (masihDipinjam + diminta > anggota.getBatasPinjam()) {
            throw new AturanBisnisException("Melebihi batas pinjam " + anggota.getJenis() + " ("
                    + anggota.getBatasPinjam() + " alat).\nMasih dipinjam: " + masihDipinjam
                    + ", diminta sekarang: " + diminta + ".");
        }
    }

    public void kembalikan(Peminjaman peminjaman, LocalDate tanggalKembali) throws SQLException {
        tolakTanggalMasaDepan(tanggalKembali);
        peminjaman.kembalikan(tanggalKembali);
        peminjamanDao.simpanPengembalian(peminjaman);
    }

    public List<Peminjaman> cari(String kataKunci) throws SQLException {
        return peminjamanDao.cari(kataKunci);
    }

    public List<RekapAnggota> rekapPerAnggota(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal.isAfter(akhir)) {
            throw new AturanBisnisException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        return laporanDao.rekapPerAnggota(awal, akhir);
    }

    private void tolakTanggalMasaDepan(LocalDate tanggal) {
        if (tanggal.isAfter(LocalDate.now())) {
            throw new AturanBisnisException("Tanggal tidak boleh melewati hari ini.");
        }
    }
}
