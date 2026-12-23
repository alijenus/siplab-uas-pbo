package siplab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.model.Anggota;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;
import siplab.model.Peminjaman;
import siplab.model.StatusPinjam;

/** Uji class model tanpa database. */
class ModelTest {
    private static final LocalDate TANGGAL = LocalDate.of(2026, 12, 1);

    private final Anggota mahasiswa = new Mahasiswa("M1", "Budi", "081234567801", "202651001", "SI");
    private final Anggota dosen = new Dosen("D1", "Hendra", "081234567805", "0610018801", "Lab");
    private final Alat elektronik = new AlatElektronik("E1", "Multimeter", 5);
    private final Alat nonElektronik = new AlatNonElektronik("N1", "Jangka Sorong", 5);

    private Peminjaman pinjamDuaAlat() {
        Peminjaman p = new Peminjaman(TANGGAL, mahasiswa, null);
        p.tambahDetail(elektronik, 1);
        p.tambahDetail(nonElektronik, 1);
        return p;
    }

    @Test
    void batasDanLamaPinjamBerbedaPerSubclass() {
        assertEquals(2, mahasiswa.getBatasPinjam());
        assertEquals(3, mahasiswa.getLamaPinjam());
        assertEquals(5, dosen.getBatasPinjam());
        assertEquals(7, dosen.getLamaPinjam());
    }

    @Test
    void dendaBerbedaPerSubclass() {
        assertEquals(30_000, elektronik.hitungDenda(3, 2));
        assertEquals(12_000, nonElektronik.hitungDenda(3, 2));
    }

    @Test
    void overloadHitungDendaUntukSatuUnit() {
        assertEquals(elektronik.hitungDenda(4, 1), elektronik.hitungDenda(4));
    }

    @Test
    void stokNegatifDitolak() {
        assertThrows(IllegalArgumentException.class, () -> elektronik.setStok(-1));
        assertEquals(5, elektronik.getStok());
    }

    @Test
    void namaKosongDitolak() {
        Exception e = assertThrows(IllegalArgumentException.class, () -> mahasiswa.setNama("  "));
        assertEquals("Nama tidak boleh kosong.", e.getMessage());
    }

    @Test
    void noHpHarus8Sampai15DigitAngka() {
        assertThrows(IllegalArgumentException.class, () -> mahasiswa.setNoHp("1234567"));
        assertThrows(IllegalArgumentException.class, () -> mahasiswa.setNoHp("08123abc456"));
        mahasiswa.setNoHp("12345678");
        assertEquals("12345678", mahasiswa.getNoHp());
    }

    @Test
    void jatuhTempoMengikutiJenisAnggota() {
        assertEquals(TANGGAL.plusDays(3), new Peminjaman(TANGGAL, mahasiswa, null).getJatuhTempo());
        assertEquals(TANGGAL.plusDays(7), new Peminjaman(TANGGAL, dosen, null).getJatuhTempo());
    }

    @Test
    void kembaliTerlambatDuaHariKenaDenda() {
        Peminjaman p = pinjamDuaAlat();
        p.kembalikan(TANGGAL.plusDays(5));
        assertEquals(10_000, p.getDetail().get(0).getDenda());
        assertEquals(4_000, p.getDetail().get(1).getDenda());
        assertEquals(14_000, p.getTotalDenda());
        assertEquals(StatusPinjam.KEMBALI, p.getStatus());
    }

    @Test
    void kembaliTepatWaktuTanpaDenda() {
        Peminjaman p = pinjamDuaAlat();
        p.kembalikan(TANGGAL.plusDays(3));
        assertEquals(0, p.getTotalDenda());
    }

    @Test
    void pengembalianTidakSahDitolak() {
        Peminjaman p = pinjamDuaAlat();
        assertThrows(IllegalArgumentException.class, () -> p.kembalikan(TANGGAL.minusDays(1)));
        p.kembalikan(TANGGAL);
        assertThrows(IllegalStateException.class, () -> p.kembalikan(TANGGAL));
    }
}
