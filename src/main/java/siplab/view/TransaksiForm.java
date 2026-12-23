package siplab.view;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import siplab.model.Petugas;

/** Satu form transaksi dengan dua tab: pinjam dan kembali. */
public class TransaksiForm extends JPanel implements Halaman {
    private final JTabbedPane tab = new JTabbedPane();

    public TransaksiForm(Petugas petugas) {
        super(new BorderLayout());
        tambahTab("Pinjam", new PanelPinjam(petugas));
        tambahTab("Kembali", new PanelKembali());
        tab.addChangeListener(e -> muatData());
        add(Ui.judul("Transaksi Peminjaman"), BorderLayout.NORTH);
        add(tab, BorderLayout.CENTER);
    }

    private void tambahTab(String nama, JPanel panel) {
        panel.setBorder(BorderFactory.createEmptyBorder(12, 4, 0, 4));
        tab.addTab(nama, panel);
    }

    /** Hanya memuat tab yang sedang terbuka, supaya stok dan daftar transaksi selalu terbaru. */
    @Override
    public void muatData() {
        ((Halaman) tab.getSelectedComponent()).muatData();
    }
}
