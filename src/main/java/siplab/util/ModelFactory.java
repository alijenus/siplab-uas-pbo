package siplab.util;

import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.model.Anggota;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;

/**
 * Satu-satunya tempat yang mengubah teks `jenis` (dari database atau form) menjadi object subclass.
 * Menambah subclass baru cukup: buat class-nya, lalu daftarkan di sini.
 */
public final class ModelFactory {
    private static final String[] JENIS_ANGGOTA = {Mahasiswa.JENIS, Dosen.JENIS};
    private static final String[] JENIS_ALAT = {AlatElektronik.JENIS, AlatNonElektronik.JENIS};

    private ModelFactory() {
    }

    public static String[] getJenisAnggota() {
        return JENIS_ANGGOTA.clone();
    }

    public static String[] getJenisAlat() {
        return JENIS_ALAT.clone();
    }

    public static Anggota buatAnggota(String jenis, String id, String nama, String noHp,
                                      String nomorInduk, String prodiUnit) {
        return switch (jenis) {
            case Mahasiswa.JENIS -> new Mahasiswa(id, nama, noHp, nomorInduk, prodiUnit);
            case Dosen.JENIS -> new Dosen(id, nama, noHp, nomorInduk, prodiUnit);
            default -> throw new IllegalArgumentException("Jenis anggota tidak dikenal: " + jenis);
        };
    }

    public static Alat buatAlat(String jenis, String kode, String nama, int stok) {
        return switch (jenis) {
            case AlatElektronik.JENIS -> new AlatElektronik(kode, nama, stok);
            case AlatNonElektronik.JENIS -> new AlatNonElektronik(kode, nama, stok);
            default -> throw new IllegalArgumentException("Jenis alat tidak dikenal: " + jenis);
        };
    }
}
