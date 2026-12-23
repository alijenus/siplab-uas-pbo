package siplab.model;

import siplab.util.Validasi;

public class Dosen extends Anggota {
    public static final String JENIS = "DOSEN";

    private String nidn;
    private String unit;

    public Dosen() {
        super();
    }

    public Dosen(String id, String nama, String noHp, String nidn, String unit) {
        super(id, nama, noHp);
        setNidn(nidn);
        setUnit(unit);
    }

    @Override
    public int getBatasPinjam() {
        return 5;
    }

    @Override
    public int getLamaPinjam() {
        return 7;
    }

    @Override
    public String getJenis() {
        return JENIS;
    }

    @Override
    public String getNomorInduk() {
        return nidn;
    }

    @Override
    public String getProdiUnit() {
        return unit;
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        this.nidn = Validasi.wajib(nidn, "NIDN", 20);
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = Validasi.wajib(unit, "Unit kerja", 100);
    }
}
