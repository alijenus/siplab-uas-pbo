package siplab.model;

import java.util.List;

/** Isi laporan siap tampil, dipakai bersama oleh pratinjau, cetak, dan ekspor PDF. */
public class Laporan {
    private final String judul;
    private final List<String> info;
    private final String[] kolom;
    private final List<Object[]> baris;
    private final List<String> ringkasan;

    /** info tampil di bawah judul, ringkasan tampil di bawah tabel. */
    public Laporan(String judul, List<String> info, String[] kolom, List<Object[]> baris,
                   List<String> ringkasan) {
        this.judul = judul;
        this.info = info;
        this.kolom = kolom;
        this.baris = baris;
        this.ringkasan = ringkasan;
    }

    public String getJudul() {
        return judul;
    }

    public List<String> getInfo() {
        return info;
    }

    public String[] getKolom() {
        return kolom;
    }

    public List<Object[]> getBaris() {
        return baris;
    }

    public List<String> getRingkasan() {
        return ringkasan;
    }
}
