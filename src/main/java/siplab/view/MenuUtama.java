package siplab.view;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import siplab.model.Petugas;
import siplab.util.Pesan;

public class MenuUtama extends JFrame {
    private final JTabbedPane tab = new JTabbedPane();

    public MenuUtama(Petugas petugas) {
        super("SIPLab - Menu Utama");
        JMenu menuBerkas = new JMenu("Berkas");
        JMenu menuMaster = new JMenu("Master Data");
        JMenu menuTransaksi = new JMenu("Transaksi");
        JMenu menuLaporan = new JMenu("Laporan");
        tambahItem(menuBerkas, "Logout", this::logout);
        tambahItem(menuBerkas, "Keluar", this::keluar);
        tambahHalaman(menuMaster, "Anggota", new AnggotaForm());
        tambahHalaman(menuMaster, "Alat", new AlatForm());
        tambahHalaman(menuTransaksi, "Peminjaman", new TransaksiForm(petugas));
        tambahHalaman(menuLaporan, "Laporan", new LaporanForm());

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(menuBerkas);
        menuBar.add(menuMaster);
        menuBar.add(menuTransaksi);
        menuBar.add(menuLaporan);
        setJMenuBar(menuBar);

        JLabel status = new JLabel("Petugas: " + petugas.getNama());
        status.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
        add(tab, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        // Data dimuat ulang setiap tab dibuka, supaya stok dan daftar selalu terbaru
        tab.addChangeListener(e -> muatHalamanAktif());
        muatHalamanAktif();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1192, 695);
        setLocationRelativeTo(null);
    }

    /** `H extends JPanel & Halaman`: parameter harus berupa panel sekaligus punya muatData(). */
    private <H extends JPanel & Halaman> void tambahHalaman(JMenu menu, String nama, H halaman) {
        tab.addTab(nama, halaman);
        tambahItem(menu, nama, () -> tab.setSelectedComponent(halaman));
    }

    private void tambahItem(JMenu menu, String nama, Runnable aksi) {
        JMenuItem item = new JMenuItem(nama);
        item.addActionListener(e -> aksi.run());
        menu.add(item);
    }

    private void muatHalamanAktif() {
        ((Halaman) tab.getSelectedComponent()).muatData();
    }

    private void logout() {
        if (Pesan.konfirmasi(this, "Logout dari aplikasi?")) {
            new LoginForm().setVisible(true);
            dispose();
        }
    }

    private void keluar() {
        if (Pesan.konfirmasi(this, "Keluar dari aplikasi?")) {
            System.exit(0);
        }
    }
}
