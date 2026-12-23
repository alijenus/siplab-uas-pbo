package siplab.model;

public class AlatNonElektronik extends Alat {
    public static final String JENIS = "NON_ELEKTRONIK";
    private static final long DENDA_PER_UNIT_PER_HARI = 2_000;

    public AlatNonElektronik() {
        super();
    }

    public AlatNonElektronik(String kode, String nama, int stok) {
        super(kode, nama, stok);
    }

    @Override
    public long hitungDenda(int hari, int jumlah) {
        return hari * jumlah * DENDA_PER_UNIT_PER_HARI;
    }

    @Override
    public String getJenis() {
        return JENIS;
    }
}
