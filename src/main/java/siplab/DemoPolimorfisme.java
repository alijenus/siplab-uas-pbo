package siplab;

import java.util.List;
import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.model.Anggota;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;

/** Contoh polymorphism di konsol (target Hari 1), tidak membutuhkan database. */
public class DemoPolimorfisme {
    public static void main(String[] args) {
        // Upcasting: object subclass disimpan dalam variabel bertipe superclass
        List<Anggota> daftarAnggota = List.of(
                new Mahasiswa("A001", "Budi", "081234567801", "202553101", "Sistem Informasi"),
                new Dosen("A004", "Rina", "081234567804", "0612345601", "Fakultas Teknik"));
        for (Anggota anggota : daftarAnggota) {
            System.out.printf("%s: batas %d alat, lama %d hari%n",
                    anggota, anggota.getBatasPinjam(), anggota.getLamaPinjam());
        }

        List<Alat> daftarAlat = List.of(
                new AlatElektronik("E001", "Multimeter", 5),
                new AlatNonElektronik("N001", "Obeng Set", 5));
        int total = 0;
        for (Alat alat : daftarAlat) {
            int denda = alat.hitungDenda(2, 1);
            System.out.printf("%s: denda 2 hari x 1 unit = Rp%d%n", alat.getNama(), denda);
            total += denda;
        }
        System.out.println("Total denda = Rp" + total);
    }
}
