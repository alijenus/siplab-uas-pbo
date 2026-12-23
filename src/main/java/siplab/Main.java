package siplab;

import java.time.LocalDate;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.model.Anggota;
import siplab.model.DetailPeminjaman;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;
import siplab.model.Peminjaman;
import siplab.util.Format;
import siplab.view.LoginForm;

/** Tanpa argumen: membuka GUI. Dengan --demo: contoh polymorphism di konsol (tanpa database). */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--demo")) {
            demo();
            return;
        }
        SwingUtilities.invokeLater(() -> {
            pasangTampilan();
            new LoginForm().setVisible(true);
        });
    }

    private static void pasangTampilan() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            System.err.println("Tampilan Nimbus tidak tersedia, memakai tampilan bawaan.");
        }
    }

    private static void demo() {
        Anggota mahasiswa = new Mahasiswa("AGT001", "Budi Santoso", "081234567801", "202651001", "Sistem Informasi");
        Anggota dosen = new Dosen("AGT005", "Dr. Hendra Wijaya", "081234567805", "0610018801", "Lab Jaringan");
        System.out.println("=== Polimorfisme pada Anggota (upcasting ke superclass) ===");
        for (Anggota a : List.of(mahasiswa, dosen)) {
            System.out.printf("%-20s %-10s batas %d alat, lama pinjam %d hari%n",
                    a.getNama(), a.getJenis(), a.getBatasPinjam(), a.getLamaPinjam());
        }

        Alat osiloskop = new AlatElektronik("ALT001", "Osiloskop Digital", 4);
        Alat jangkaSorong = new AlatNonElektronik("ALT004", "Jangka Sorong", 12);
        System.out.println("\n=== Polimorfisme pada Alat: denda 3 hari x 2 unit ===");
        for (Alat a : List.of(osiloskop, jangkaSorong)) {
            System.out.printf("%-20s %-15s denda = %s%n",
                    a.getNama(), a.getJenis(), Format.rupiah(a.hitungDenda(3, 2)));
        }

        System.out.println("\n=== Transaksi: mahasiswa meminjam 2 alat, kembali terlambat 2 hari ===");
        Peminjaman p = new Peminjaman(LocalDate.of(2026, 12, 1), mahasiswa, null);
        p.tambahDetail(osiloskop, 1);
        p.tambahDetail(jangkaSorong, 1);
        LocalDate tglKembali = p.getJatuhTempo().plusDays(2);
        p.kembalikan(tglKembali);
        System.out.println("Jatuh tempo   : " + Format.tanggal(p.getJatuhTempo()));
        System.out.println("Dikembalikan  : " + Format.tanggal(tglKembali));
        for (DetailPeminjaman d : p.getDetail()) {
            System.out.printf("  %-20s x%d -> %s%n",
                    d.getAlat().getNama(), d.getJumlah(), Format.rupiah(d.getDenda()));
        }
        System.out.println("Total denda   : " + Format.rupiah(p.getTotalDenda()));
    }
}
