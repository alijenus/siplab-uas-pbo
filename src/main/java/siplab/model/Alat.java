package siplab.model;

/** Superclass semua alat. Aturan denda ditentukan oleh masing-masing subclass. */
public abstract class Alat {
    private String kode;
    private String nama;
    private int stok;

    protected Alat() {
    }

    protected Alat(String kode, String nama, int stok) {
        setKode(kode);
        setNama(nama);
        setStok(stok);
    }

    /** Denda untuk sejumlah unit yang terlambat sekian hari. */
    public abstract int hitungDenda(int hari, int jumlah);

    /** Isi kolom `jenis` di tabel alat. */
    public abstract String getJenis();

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = Validasi.wajib(kode, "Kode alat", 10);
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.wajib(nama, "Nama alat", 100);
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    /** Teks yang tampil di combo box. */
    @Override
    public String toString() {
        return kode + " - " + nama + " (stok " + stok + ")";
    }
}
