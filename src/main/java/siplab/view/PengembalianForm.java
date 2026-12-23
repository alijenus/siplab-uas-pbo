package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.service.PeminjamanService;
import siplab.util.Format;

/** Daftar transaksi: tabel atas header, tabel bawah detail dari baris yang dipilih. */
public class PengembalianForm extends JPanel implements Halaman {
    private final PeminjamanService service = new PeminjamanService();
    private final JTextField txtCari = new JTextField(18);
    private final InputTanggal inputTanggal = new InputTanggal(LocalDate.now());
    private final DefaultTableModel modelHeader = Ui.modelTabel(
            "No. Peminjaman", "Tanggal", "Jatuh Tempo", "Anggota", "Status", "Total Denda");
    private final DefaultTableModel modelDetail = Ui.modelTabel(
            "Kode", "Nama Alat", "Jumlah", "Tgl Kembali", "Denda");
    private final JTable tabelHeader = Ui.tabel(modelHeader);
    private List<Peminjaman> daftar = List.of();

    public PengembalianForm() {
        super(new BorderLayout(0, 12));
        JButton btnCari = new JButton("Cari");
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelCari.add(new JLabel("Cari nomor/nama anggota:"));
        panelCari.add(txtCari);
        panelCari.add(btnCari);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(Ui.judul("Daftar Transaksi & Pengembalian"), BorderLayout.NORTH);
        atas.add(panelCari, BorderLayout.CENTER);

        JPanel tengah = new JPanel(new GridLayout(2, 1, 0, 12));
        tengah.add(new JScrollPane(tabelHeader));
        tengah.add(new JScrollPane(Ui.tabel(modelDetail)));

        JButton btnKembali = new JButton("Proses Pengembalian");
        JButton btnCetak = new JButton("Bukti (Preview/Cetak)");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bawah.add(new JLabel("Tanggal kembali:"));
        bawah.add(inputTanggal);
        bawah.add(btnKembali);
        bawah.add(btnCetak);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        txtCari.addActionListener(e -> muatData());
        btnCari.addActionListener(e -> muatData());
        tabelHeader.getSelectionModel().addListSelectionListener(e -> tampilkanDetail());
        btnKembali.addActionListener(e -> kembalikan());
        btnCetak.addActionListener(e -> Ui.jalankan(this,
                () -> PreviewDialog.tampilkanBukti(this, peminjamanTerpilih())));
    }

    @Override
    public void muatData() {
        Ui.jalankan(this, () -> {
            daftar = service.cari(txtCari.getText().trim());
            modelHeader.setRowCount(0);
            for (Peminjaman p : daftar) {
                modelHeader.addRow(new Object[] {p.getNo(), Format.tanggal(p.getTanggal()),
                    Format.tanggal(p.getJatuhTempo()), p.getAnggota().getNama(), p.getStatus(),
                    Format.rupiah(p.getTotalDenda())});
            }
            modelDetail.setRowCount(0);
        });
    }

    private void tampilkanDetail() {
        modelDetail.setRowCount(0);
        int baris = tabelHeader.getSelectedRow();
        if (baris < 0) {
            return;
        }
        for (DetailPeminjaman d : daftar.get(baris).getDaftarDetail()) {
            modelDetail.addRow(new Object[] {d.getAlat().getKode(), d.getAlat().getNama(), d.getJumlah(),
                Format.tanggal(d.getTglKembali()), Format.rupiah(d.getDenda())});
        }
    }

    private Peminjaman peminjamanTerpilih() {
        int baris = tabelHeader.getSelectedRow();
        if (baris < 0) {
            throw new IllegalArgumentException("Pilih satu transaksi pada tabel atas.");
        }
        return daftar.get(baris);
    }

    private void kembalikan() {
        Ui.jalankan(this, () -> {
            Peminjaman peminjaman = peminjamanTerpilih();
            LocalDate tanggal = inputTanggal.getTanggal();
            if (Ui.konfirmasi(this, "Kembalikan semua alat pada " + peminjaman.getNo() + "?")) {
                service.kembalikan(peminjaman, tanggal);
                Ui.info(this, "Pengembalian berhasil.\nTerlambat: " + peminjaman.hitungHariTerlambat(tanggal)
                        + " hari\nTotal denda: " + Format.rupiah(peminjaman.getTotalDenda()));
            }
        });
        muatData();
    }
}
