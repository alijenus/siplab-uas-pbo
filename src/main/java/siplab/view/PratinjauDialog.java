package siplab.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import siplab.model.Laporan;
import siplab.util.PdfExporter;
import siplab.util.Pesan;

/** Menampilkan Laporan (L1 maupun L2), lalu mengekspornya ke PDF atau mencetaknya. */
class PratinjauDialog extends JDialog {
    private final Laporan laporan;
    private final String namaFile;
    private final JTable tabel;

    PratinjauDialog(Component induk, Laporan laporan, String namaFile) {
        super(SwingUtilities.getWindowAncestor(induk), "Pratinjau - " + laporan.getJudul(),
                ModalityType.APPLICATION_MODAL);
        this.laporan = laporan;
        this.namaFile = namaFile;

        DefaultTableModel model = Ui.modelTabel(laporan.getKolom());
        tabel = Ui.tabel(model);
        tabel.setDefaultRenderer(Object.class, new PerataAngka());
        Ui.isiTabel(model, laporan.getBaris());
        Ui.sesuaikanLebar(tabel);

        add(panelAtas(), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(panelBawah(), BorderLayout.SOUTH);
        setSize(814, 520);
        setLocationRelativeTo(getOwner());
    }

    private JPanel panelAtas() {
        JLabel judul = new JLabel(laporan.getJudul());
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 16f));
        JPanel info = new JPanel(new GridLayout(0, 1));
        for (String teks : laporan.getInfo()) {
            info.add(new JLabel(teks));
        }
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 8, 12));
        panel.add(judul, BorderLayout.NORTH);
        panel.add(info, BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelBawah() {
        JPanel ringkasan = new JPanel(new GridLayout(0, 1));
        for (String teks : laporan.getRingkasan()) {
            ringkasan.add(new JLabel(teks, JLabel.RIGHT));
        }
        JButton btnEkspor = new JButton("Ekspor PDF");
        JButton btnCetak = new JButton("Cetak");
        JButton btnTutup = new JButton("Tutup");
        btnEkspor.addActionListener(e -> ekspor());
        btnCetak.addActionListener(e -> cetak());
        btnTutup.addActionListener(e -> dispose());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        tombol.add(btnEkspor);
        tombol.add(btnCetak);
        tombol.add(btnTutup);

        JPanel panel = new JPanel(new BorderLayout());
        ringkasan.setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 12));
        panel.add(ringkasan, BorderLayout.CENTER);
        panel.add(tombol, BorderLayout.SOUTH);
        return panel;
    }

    private void ekspor() {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setSelectedFile(new File(namaFile + ".pdf"));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File tujuan = pemilih.getSelectedFile();
        if (tujuan.exists() && !Pesan.konfirmasi(this, tujuan.getName() + " sudah ada. Timpa?")) {
            return;
        }
        try {
            PdfExporter.ekspor(laporan, tujuan);
            Pesan.info(this, "PDF tersimpan di " + tujuan.getAbsolutePath());
        } catch (IOException e) {
            Pesan.kesalahan(this, e);
        }
    }

    private void cetak() {
        try {
            // MessageFormat menganggap tanda ' dan { khusus, tetapi judul laporan tidak memuatnya
            tabel.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(laporan.getJudul()),
                    new MessageFormat("Halaman {0}"));
        } catch (PrinterException e) {
            Pesan.kesalahan(this, e);
        }
    }

    /** Angka dan rupiah rata kanan, teks lain rata kiri. */
    private static class PerataAngka extends DefaultTableCellRenderer {
        @Override
        protected void setValue(Object nilai) {
            boolean angka = nilai instanceof Number || String.valueOf(nilai).startsWith("Rp");
            setHorizontalAlignment(angka ? RIGHT : LEFT);
            super.setValue(nilai);
        }
    }
}
