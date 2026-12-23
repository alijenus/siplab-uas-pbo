package siplab.model;

public class AlatNonElektronik extends Alat {
    public static final String JENIS = "NonElektronik";
    private static final int DENDA_PER_UNIT_PER_HARI = 2_000;

    public AlatNonElektronik() {
    }

    public AlatNonElektronik(String kode, String nama, int stok) {
        super(kode, nama, stok);
    }

    @Override
    public int hitungDenda(int hari, int jumlah) {
        return hari * jumlah * DENDA_PER_UNIT_PER_HARI;
    }

    @Override
    public String getJenis() {
        return JENIS;
    }
}
