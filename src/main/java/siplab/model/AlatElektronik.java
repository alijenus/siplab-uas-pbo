package siplab.model;

public class AlatElektronik extends Alat {
    public static final String JENIS = "ELEKTRONIK";
    private static final long DENDA_PER_UNIT_PER_HARI = 5_000;

    public AlatElektronik() {
        super();
    }

    public AlatElektronik(String kode, String nama, int stok) {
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
