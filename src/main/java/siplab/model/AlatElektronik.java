package siplab.model;

public class AlatElektronik extends Alat {
    public static final String JENIS = "Elektronik";
    private static final int DENDA_PER_UNIT_PER_HARI = 5_000;

    public AlatElektronik() {
    }

    public AlatElektronik(String kode, String nama, int stok) {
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
