package siplab.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import siplab.model.Petugas;

public class MenuUtama extends JFrame {
    private final CardLayout tumpukan = new CardLayout();
    private final JPanel isi = new JPanel(tumpukan);
    private final JPanel menu = new JPanel(new GridLayout(0, 1, 0, 8));
    private final ButtonGroup grupMenu = new ButtonGroup();

    public MenuUtama(Petugas petugas) {
        super("SIPLab - Sistem Informasi Peminjaman Alat Laboratorium");
        menu.add(Ui.judul("SIPLab"));
        menu.add(new JLabel("<html>Petugas:<br>" + petugas.getNama() + "</html>"));
        JToggleButton menuAwal = tambahMenu("Data Anggota", new AnggotaForm());
        tambahMenu("Data Alat", new AlatForm());
        tambahMenu("Peminjaman", new PeminjamanForm(petugas));
        tambahMenu("Pengembalian", new PengembalianForm());
        tambahMenu("Rekap Periode", new RekapForm());
        JButton btnKeluar = new JButton("Logout");
        btnKeluar.addActionListener(e -> logout());
        menu.add(btnKeluar);

        JPanel sisiKiri = new JPanel(new BorderLayout());
        sisiKiri.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        sisiKiri.add(menu, BorderLayout.NORTH);
        add(sisiKiri, BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 700);
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
        menuAwal.doClick();
    }

    /** `H extends JPanel & Halaman`: parameter harus berupa panel sekaligus punya muatData(). */
    private <H extends JPanel & Halaman> JToggleButton tambahMenu(String nama, H halaman) {
        halaman.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 16));
        isi.add(halaman, nama);
        JToggleButton tombol = new JToggleButton(nama);
        tombol.addActionListener(e -> {
            halaman.muatData();
            tumpukan.show(isi, nama);
        });
        grupMenu.add(tombol);
        menu.add(tombol);
        return tombol;
    }

    private void logout() {
        if (Ui.konfirmasi(this, "Keluar dari aplikasi?")) {
            new LoginForm().setVisible(true);
            dispose();
        }
    }
}
