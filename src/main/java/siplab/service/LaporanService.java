package siplab.service;

import java.sql.SQLException;
import java.time.LocalDate;
import siplab.dao.LaporanDao;
import siplab.model.AturanBisnisException;
import siplab.model.Laporan;

/** Memeriksa parameter laporan sebelum query dijalankan. */
public class LaporanService {
    private final LaporanDao laporanDao = new LaporanDao();

    public Laporan buktiPeminjaman(String no) throws SQLException {
        if (no == null || no.isBlank()) {
            throw new AturanBisnisException("Pilih nomor transaksi terlebih dahulu.");
        }
        Laporan laporan = laporanDao.buktiPeminjaman(no.trim());
        if (laporan == null) {
            throw new AturanBisnisException("Transaksi " + no.trim() + " tidak ditemukan.");
        }
        return laporan;
    }

    public Laporan rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        if (akhir.isBefore(awal)) {
            throw new AturanBisnisException("Tanggal akhir tidak boleh sebelum tanggal awal.");
        }
        return laporanDao.rekapPeriode(awal, akhir);
    }
}
