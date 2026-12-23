package siplab.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.printing.PDFPageable;
import org.apache.pdfbox.rendering.PDFRenderer;
import siplab.model.Peminjaman;
import siplab.util.LaporanPdf;

/** Menampilkan PDF laporan, lalu mencetak atau menyimpannya. Dipakai oleh L1 dan L2. */
class PreviewDialog extends JDialog {
    private static final int DPI_LAYAR = 96;

    private final String namaFile;
    private final byte[] pdf;

    PreviewDialog(Component induk, String namaFile, byte[] pdf) {
        super(SwingUtilities.getWindowAncestor(induk), "Preview - " + namaFile, ModalityType.APPLICATION_MODAL);
        this.namaFile = namaFile;
        this.pdf = pdf;

        JButton btnCetak = new JButton("Cetak");
        JButton btnSimpan = new JButton("Simpan PDF");
        btnCetak.addActionListener(e -> cetak());
        btnSimpan.addActionListener(e -> simpan());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(btnCetak);
        tombol.add(btnSimpan);

        JScrollPane gulir = new JScrollPane(gambarHalaman());
        gulir.getVerticalScrollBar().setUnitIncrement(24);
        add(gulir, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        setSize(880, 700);
        setLocationRelativeTo(getOwner());
    }

    static void tampilkanBukti(Component induk, Peminjaman peminjaman) {
        new PreviewDialog(induk, "Bukti_" + peminjaman.getNo(),
                LaporanPdf.buktiPeminjaman(peminjaman)).setVisible(true);
    }

    private Box gambarHalaman() {
        Box halaman = Box.createVerticalBox();
        try (PDDocument dokumen = PDDocument.load(pdf)) {
            PDFRenderer perender = new PDFRenderer(dokumen);
            for (int i = 0; i < dokumen.getNumberOfPages(); i++) {
                JLabel label = new JLabel(new ImageIcon(perender.renderImageWithDPI(i, DPI_LAYAR)));
                label.setAlignmentX(CENTER_ALIGNMENT);
                label.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
                halaman.add(label);
            }
        } catch (IOException e) {
            tampilkanError("Preview gagal dibuat: " + e.getMessage());
        }
        return halaman;
    }

    private void cetak() {
        try (PDDocument dokumen = PDDocument.load(pdf)) {
            PrinterJob pekerjaan = PrinterJob.getPrinterJob();
            pekerjaan.setJobName(namaFile);
            pekerjaan.setPageable(new PDFPageable(dokumen));
            if (pekerjaan.printDialog()) {
                pekerjaan.print();
            }
        } catch (IOException | PrinterException e) {
            tampilkanError("Gagal mencetak: " + e.getMessage());
        }
    }

    private void simpan() {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setSelectedFile(new File(namaFile + ".pdf"));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File tujuan = pemilih.getSelectedFile();
        if (tujuan.exists() && !Ui.konfirmasi(this, tujuan.getName() + " sudah ada. Timpa?")) {
            return;
        }
        try {
            Files.write(tujuan.toPath(), pdf);
            Ui.info(this, "Tersimpan di " + tujuan.getAbsolutePath());
        } catch (IOException e) {
            tampilkanError("Gagal menyimpan: " + e.getMessage());
        }
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
