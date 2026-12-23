package siplab.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/** Menerjemahkan exception menjadi pesan yang dimengerti petugas, lalu menampilkannya. */
public final class Pesan {
    private static final int DATA_DUPLIKAT = 1062;
    private static final int MASIH_DIPAKAI = 1451;

    private Pesan() {
    }

    public static String ramah(Exception e) {
        if (e instanceof SQLException sql) {
            return switch (sql.getErrorCode()) {
                case DATA_DUPLIKAT -> "Data duplikat: kode, NIM, atau NIDN tersebut sudah terdaftar.";
                case MASIH_DIPAKAI ->
                        "Data tidak bisa dihapus karena masih dipakai oleh data lain (misalnya transaksi).";
                default -> sql.getMessage();
            };
        }
        if (e instanceof NumberFormatException) {
            return "Isian angka tidak valid. Gunakan bilangan bulat, contoh: 5.";
        }
        return e.getMessage();
    }

    public static void validasi(Component induk, Exception e) {
        JOptionPane.showMessageDialog(induk, ramah(e), "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    public static void kesalahan(Component induk, Exception e) {
        // Lebar dibatasi supaya pesan koneksi yang panjang tidak melewati layar
        String html = "<html><body style='width:320px'>" + ramah(e) + "</body></html>";
        JOptionPane.showMessageDialog(induk, ramah(e).length() > 100 ? html : ramah(e),
                "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean konfirmasi(Component induk, String pertanyaan) {
        return JOptionPane.showConfirmDialog(induk, pertanyaan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
