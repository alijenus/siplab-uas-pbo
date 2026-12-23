package siplab.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import siplab.dao.AlatDao;
import siplab.dao.PeminjamanDao;
import siplab.model.Alat;
import siplab.model.Anggota;
import siplab.model.AturanBisnisException;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;

/** Aturan bisnis peminjaman. Form hanya memanggil class ini, tidak memeriksa aturan sendiri. */
public class PeminjamanService {
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final AlatDao alatDao = new AlatDao();

    public void pinjam(Peminjaman p) throws SQLException {
        if (p.getDetail().isEmpty()) {
            throw new AturanBisnisException("Tambahkan minimal satu alat.");
        }
        periksaBatasPinjam(p);
        periksaStok(p);
        peminjamanDao.simpan(p);
    }

    /** getBatasPinjam() dijalankan sesuai class asli anggota, tanpa if jenis. */
    private void periksaBatasPinjam(Peminjaman p) throws SQLException {
        Anggota anggota = p.getAnggota();
        int sedangDipinjam = peminjamanDao.hitungUnitDipinjam(anggota.getId());
        if (sedangDipinjam + p.getTotalUnit() > anggota.getBatasPinjam()) {
            throw new AturanBisnisException("Batas pinjam " + anggota.getJenis().toLowerCase() + " adalah "
                    + anggota.getBatasPinjam() + " alat. Sedang dipinjam " + sedangDipinjam
                    + ", permintaan baru " + p.getTotalUnit() + ".");
        }
    }

    /** Stok dibaca ulang dari database karena data di form bisa sudah berubah. */
    private void periksaStok(Peminjaman p) throws SQLException {
        for (DetailPeminjaman d : p.getDetail()) {
            Alat alat = alatDao.cariById(d.getAlat().getKode());
            if (alat == null) {
                throw new AturanBisnisException("Alat " + d.getAlat().getKode() + " tidak ditemukan.");
            }
            if (d.getJumlah() > alat.getStok()) {
                throw new AturanBisnisException("Stok " + alat.getNama() + " tidak cukup (tersedia "
                        + alat.getStok() + ", diminta " + d.getJumlah() + ").");
            }
        }
    }

    /** Mengembalikan transaksi yang sudah berisi denda tiap alat. */
    public Peminjaman kembalikan(String no, LocalDate tglKembali) throws SQLException {
        Peminjaman p = peminjamanDao.cariByNo(no);
        if (p == null) {
            throw new AturanBisnisException("Transaksi " + no + " tidak ditemukan.");
        }
        p.kembalikan(tglKembali);
        peminjamanDao.simpanPengembalian(p);
        return p;
    }

    public List<Peminjaman> cariSemua() throws SQLException {
        return peminjamanDao.cariSemua();
    }
}
