package siplab.view;

import java.awt.Component;
import java.awt.Font;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siplab.util.AturanBisnisException;
import siplab.util.PesanDatabase;

/** Potongan tampilan dan penanganan error yang dipakai bersama semua form. */
final class Ui {

    /** Kode yang dijalankan sebuah tombol dan boleh melempar SQLException. */
    @FunctionalInterface
    interface Aksi {
        void jalankan() throws SQLException;
    }

    private Ui() {
    }

    /** Menjalankan aksi; semua kesalahan yang wajar berakhir sebagai dialog, bukan crash. */
    static boolean jalankan(Component induk, Aksi aksi) {
        try {
            aksi.jalankan();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(induk, PesanDatabase.dari(e), "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | AturanBisnisException e) {
            JOptionPane.showMessageDialog(induk, e.getMessage(), "Periksa Kembali",
                    JOptionPane.WARNING_MESSAGE);
        }
        return false;
    }

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean konfirmasi(Component induk, String pertanyaan) {
        return JOptionPane.showConfirmDialog(induk, pertanyaan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    static JLabel judul(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return label;
    }

    static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
    }

    static JTable tabel(DefaultTableModel model) {
        JTable tabel = new JTable(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(26);
        tabel.setShowHorizontalLines(true);
        tabel.getTableHeader().setReorderingAllowed(false);
        return tabel;
    }
}
