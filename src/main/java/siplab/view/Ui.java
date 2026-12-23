package siplab.view;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Vector;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import siplab.model.AturanBisnisException;
import siplab.util.Pesan;

/** Potongan tampilan dan penanganan error yang dipakai bersama semua form. */
final class Ui {

    /** Kode yang dijalankan sebuah tombol dan boleh melempar SQLException. */
    @FunctionalInterface
    interface Aksi {
        void jalankan() throws SQLException;
    }

    private Ui() {
    }

    /** Menjalankan aksi; kesalahan yang wajar berakhir sebagai dialog, bukan crash. */
    static boolean jalankan(Component induk, Aksi aksi) {
        try {
            aksi.jalankan();
            return true;
        } catch (SQLException e) {
            Pesan.kesalahan(induk, e);
        } catch (IllegalArgumentException | IllegalStateException | AturanBisnisException e) {
            // NumberFormatException termasuk di sini karena turunan IllegalArgumentException
            Pesan.validasi(induk, e);
        }
        return false;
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
        tabel.setRowHeight(24);
        tabel.getTableHeader().setReorderingAllowed(false);
        return tabel;
    }

    /** Mengganti seluruh isi tabel sekaligus, sehingga seleksi lama ikut di-reset. */
    static void isiTabel(DefaultTableModel model, List<Object[]> baris) {
        Vector<Vector<Object>> data = new Vector<>();
        for (Object[] b : baris) {
            data.add(new Vector<>(Arrays.asList(b)));
        }
        Vector<String> kolom = new Vector<>();
        for (int i = 0; i < model.getColumnCount(); i++) {
            kolom.add(model.getColumnName(i));
        }
        model.setDataVector(data, kolom);
    }

    /** Lebar tiap kolom mengikuti isi terpanjangnya. */
    static void sesuaikanLebar(JTable tabel) {
        for (int k = 0; k < tabel.getColumnCount(); k++) {
            int lebar = tabel.getTableHeader().getFontMetrics(tabel.getTableHeader().getFont())
                    .stringWidth(tabel.getColumnName(k));
            for (int b = 0; b < tabel.getRowCount(); b++) {
                Component sel = tabel.prepareRenderer(tabel.getCellRenderer(b, k), b, k);
                lebar = Math.max(lebar, sel.getPreferredSize().width);
            }
            tabel.getColumnModel().getColumn(k).setPreferredWidth(lebar + 16);
        }
    }

    static void beriJudul(JPanel panel, String judul) {
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(judul), BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    /** Menambah satu baris label + input ke panel ber-GridBagLayout. */
    static void tambahBaris(JPanel panel, int baris, JComponent label, JComponent input) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = baris;
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        panel.add(label, g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        panel.add(input, g);
    }

    static JPanel panelInput() {
        return new JPanel(new GridBagLayout());
    }
}
