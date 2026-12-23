package siplab.model;

public class Mahasiswa extends Anggota {
    public static final String JENIS = "Mahasiswa";

    private String nim;
    private String prodi;

    public Mahasiswa() {
    }

    public Mahasiswa(String id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp);
        setNim(nim);
        setProdi(prodi);
    }

    @Override
    public int getBatasPinjam() {
        return 2;
    }

    @Override
    public int getLamaPinjam() {
        return 3;
    }

    @Override
    public String getJenis() {
        return JENIS;
    }

    @Override
    public String getNomorInduk() {
        return nim;
    }

    @Override
    public String getProdiUnit() {
        return prodi;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = Validasi.angka(nim, "NIM", 5, 20);
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        this.prodi = Validasi.wajib(prodi, "Prodi", 100);
    }
}
