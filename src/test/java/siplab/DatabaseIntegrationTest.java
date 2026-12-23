package siplab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import siplab.dao.AlatDao;
import siplab.dao.AnggotaDao;
import siplab.dao.PeminjamanDao;
import siplab.dao.PetugasDao;
import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.model.Anggota;
import siplab.model.AturanBisnisException;
import siplab.model.Laporan;
import siplab.model.Mahasiswa;
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.model.StatusPinjam;
import siplab.service.LaporanService;
import siplab.service.PeminjamanService;
import siplab.util.Koneksi;

/**
 * Uji DAO dan service ke database siplab. Semua data uji berkode UJI... dan dihapus lagi
 * setelah tiap tes. Bila MySQL tidak menyala, tes di class ini dilewati (skipped).
 */
class DatabaseIntegrationTest {
    /** Tahun yang tidak dipakai data asli, supaya laporan hanya berisi data uji. */
    private static final LocalDate TANGGAL = LocalDate.of(2099, 1, 1);

    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final AlatDao alatDao = new AlatDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final PeminjamanService service = new PeminjamanService();
    private final Anggota anggota = new Mahasiswa("UJI-M", "Mahasiswa Uji", "081200000000", "UJI-NIM", "SI");
    private final Alat elektronik = new AlatElektronik("UJI-E", "Elektronik Uji", 5);
    private final Alat nonElektronik = new AlatNonElektronik("UJI-N", "Non Elektronik Uji", 1);

    @BeforeAll
    static void periksaKoneksi() {
        boolean terhubung;
        try (Connection c = Koneksi.getConnection()) {
            terhubung = true;
        } catch (SQLException e) {
            terhubung = false;
        }
        assumeTrue(terhubung, "MySQL tidak menyala, uji database dilewati.");
    }

    @BeforeEach
    void siapkanDataUji() throws SQLException {
        hapusDataUji();
        anggotaDao.simpan(anggota);
        alatDao.simpan(elektronik);
        alatDao.simpan(nonElektronik);
    }

    @AfterEach
    void hapusDataUji() throws SQLException {
        try (Connection c = Koneksi.getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM peminjaman WHERE id_anggota = 'UJI-M'"); // detail ikut (CASCADE)
            s.executeUpdate("DELETE FROM anggota WHERE id = 'UJI-M'");
            s.executeUpdate("DELETE FROM alat WHERE kode IN ('UJI-E', 'UJI-N')");
        }
    }

    private Peminjaman transaksiBaru() throws SQLException {
        Petugas petugas = new PetugasDao().login("admin", "admin123");
        assertNotNull(petugas, "Data contoh petugas belum diimpor.");
        return new Peminjaman(TANGGAL, anggota, petugas);
    }

    private int stok(Alat alat) throws SQLException {
        return alatDao.cariById(alat.getKode()).getStok();
    }

    @Test
    void loginMemeriksaPassword() throws SQLException {
        assertNotNull(new PetugasDao().login("admin", "admin123"));
        assertNull(new PetugasDao().login("admin", "salah"));
    }

    @Test
    void crudAnggota() throws SQLException {
        anggota.setNama("Nama Baru");
        anggotaDao.ubah(anggota);
        assertEquals("Nama Baru", anggotaDao.cariById("UJI-M").getNama());
        anggotaDao.hapus("UJI-M");
        assertNull(anggotaDao.cariById("UJI-M"));
    }

    @Test
    void kodeDuplikatDitolak() {
        SQLException e = assertThrows(SQLException.class, () -> alatDao.simpan(elektronik));
        assertEquals(1062, e.getErrorCode());
    }

    @Test
    void pencarianAlatDenganFilterJenis() throws SQLException {
        assertEquals(2, alatDao.cari("UJI-").size());
        assertEquals(1, alatDao.cari("UJI-", AlatElektronik.JENIS).size());
    }

    @Test
    void pinjamLaluKembaliTerlambat() throws SQLException {
        Peminjaman p = transaksiBaru();
        p.tambahDetail(elektronik, 1);
        p.tambahDetail(nonElektronik, 1);
        service.pinjam(p);
        assertEquals(4, stok(elektronik));
        assertEquals(0, stok(nonElektronik));

        service.kembalikan(p.getNo(), TANGGAL.plusDays(5));
        Peminjaman tersimpan = peminjamanDao.cariByNo(p.getNo());
        assertEquals(StatusPinjam.KEMBALI, tersimpan.getStatus());
        assertEquals(14_000, tersimpan.getTotalDenda());
        assertEquals(5, stok(elektronik));
        assertEquals(1, stok(nonElektronik));
    }

    @Test
    void batasPinjamDanStokDiperiksa() throws SQLException {
        Peminjaman lebihBatas = transaksiBaru();
        lebihBatas.tambahDetail(elektronik, 3);
        assertThrows(AturanBisnisException.class, () -> service.pinjam(lebihBatas));

        Peminjaman lebihStok = transaksiBaru();
        lebihStok.tambahDetail(nonElektronik, 2);
        assertThrows(AturanBisnisException.class, () -> service.pinjam(lebihStok));
        assertEquals(0, peminjamanDao.hitungUnitDipinjam("UJI-M"));
    }

    @Test
    void transaksiDirollbackBilaSalahSatuDetailGagal() throws SQLException {
        Peminjaman p = transaksiBaru();
        p.tambahDetail(elektronik, 1);
        p.tambahDetail(new AlatElektronik("TIDAK-ADA", "Alat fiktif", 1), 1);
        // Langsung ke DAO: detail pertama berhasil, detail kedua melanggar foreign key
        assertThrows(SQLException.class, () -> peminjamanDao.simpan(p));
        assertNull(p.getNo());
        assertEquals(0, peminjamanDao.hitungUnitDipinjam("UJI-M"));
        assertEquals(5, stok(elektronik));
    }

    @Test
    void laporanBuktiDanRekap() throws SQLException {
        Peminjaman p = transaksiBaru();
        p.tambahDetail(elektronik, 1);
        p.tambahDetail(nonElektronik, 1);
        service.pinjam(p);

        LaporanService laporanService = new LaporanService();
        assertEquals(2, laporanService.buktiPeminjaman(p.getNo()).getBaris().size());
        Laporan rekap = laporanService.rekapPeriode(TANGGAL, TANGGAL);
        assertEquals(1, rekap.getBaris().size());
        assertEquals(1, rekap.getBaris().get(0)[4]); // satu transaksi walau dua detail
        assertThrows(AturanBisnisException.class,
                () -> laporanService.rekapPeriode(TANGGAL, TANGGAL.minusDays(1)));
    }
}
