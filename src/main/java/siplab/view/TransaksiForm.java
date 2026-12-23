package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import siplab.dao.AlatDao;
import siplab.dao.AnggotaDao;
import siplab.model.Alat;
import siplab.model.Anggota;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.service.PeminjamanService;
import siplab.util.Format;
import siplab.util.Pesan;

/** Satu form transaksi: peminjaman baru di atas, daftar transaksi dan pengembalian di bawah. */
public class TransaksiForm extends JPanel implements Halaman {
    private final Petugas petugas;
    private final PeminjamanService service = new PeminjamanService();
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final AlatDao alatDao = new AlatDao();

    private final JComboBox<Anggota> cmbAnggota = new JComboBox<>();
    private final JTextField txtTanggalPinjam = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<Alat> cmbAlat = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField("1", 4);
    private final JTextField txtTanggalKembali = new JTextField(LocalDate.now().toString(), 10);

    private final DefaultTableModel modelItem = Ui.modelTabel("Kode", "Nama Alat", "Jenis", "Jumlah");
    private final DefaultTableModel modelTransaksi = Ui.modelTabel(
            "No. Transaksi", "Tanggal", "Anggota", "Jatuh Tempo", "Status", "Total Denda");
    private final DefaultTableModel modelDetail = Ui.modelTabel("Alat", "Jumlah", "Tgl Kembali", "Denda");
    private final JTable tabelItem = Ui.tabel(modelItem);
    private final JTable tabelTransaksi = Ui.tabel(modelTransaksi);

    private final List<DetailPeminjaman> daftarItem = new ArrayList<>();
    private List<Peminjaman> daftarTransaksi = List.of();

    public TransaksiForm(Petugas petugas) {
        super(new BorderLayout());
        this.petugas = petugas;
        JSplitPane pemisah = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelPinjam(), panelTransaksi());
        pemisah.setResizeWeight(0.5);
        pemisah.setDividerLocation(300);
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(pemisah, BorderLayout.CENTER);
        tabelTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail();
            }
        });
    }

    private JPanel panelPinjam() {
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        baris1.add(new JLabel("Anggota:"));
        baris1.add(cmbAnggota);
        baris1.add(new JLabel("Tanggal pinjam (yyyy-MM-dd):"));
        baris1.add(txtTanggalPinjam);
        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        baris2.add(new JLabel("Alat:"));
        baris2.add(cmbAlat);
        baris2.add(new JLabel("Jumlah:"));
        baris2.add(txtJumlah);
        baris2.add(tombol("Tambah Alat", this::tambahItem));
        baris2.add(tombol("Hapus Item", this::hapusItem));
        JPanel input = new JPanel(new GridLayout(0, 1));
        input.add(baris1);
        input.add(baris2);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        bawah.add(tombol("Simpan Peminjaman", this::simpan));
        bawah.add(tombol("Reset", this::reset));

        JPanel panel = new JPanel(new BorderLayout());
        Ui.beriJudul(panel, "Peminjaman Baru");
        panel.add(input, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelItem), BorderLayout.CENTER);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel panelTransaksi() {
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        atas.add(new JLabel("Tanggal kembali (yyyy-MM-dd):"));
        atas.add(txtTanggalKembali);
        atas.add(tombol("Kembalikan Alat", this::kembalikan));
        atas.add(tombol("Muat Ulang", this::muatData));

        JSplitPane pemisah = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(tabelTransaksi), new JScrollPane(Ui.tabel(modelDetail)));
        pemisah.setResizeWeight(0.55);
        pemisah.setDividerLocation(660);
        JPanel panel = new JPanel(new BorderLayout());
        Ui.beriJudul(panel, "Daftar Transaksi dan Pengembalian");
        panel.add(atas, BorderLayout.NORTH);
        panel.add(pemisah, BorderLayout.CENTER);
        return panel;
    }

    private JButton tombol(String teks, Runnable aksi) {
        JButton tombol = new JButton(teks);
        tombol.addActionListener(e -> aksi.run());
        return tombol;
    }

    @Override
    public void muatData() {
        Ui.jalankan(this, () -> {
            cmbAnggota.removeAllItems();
            anggotaDao.cariSemua().forEach(cmbAnggota::addItem);
            cmbAlat.removeAllItems();
            alatDao.cariSemua().forEach(cmbAlat::addItem);
            daftarTransaksi = service.cariSemua();
            List<Object[]> baris = new ArrayList<>();
            for (Peminjaman p : daftarTransaksi) {
                baris.add(new Object[] {p.getNo(), Format.tanggal(p.getTanggal()),
                    p.getAnggota().getId() + " - " + p.getAnggota().getNama(),
                    Format.tanggal(p.getJatuhTempo()), p.getStatus(), Format.rupiah(p.getTotalDenda())});
            }
            Ui.isiTabel(modelTransaksi, baris);
            Ui.sesuaikanLebar(tabelTransaksi);
            tampilkanDetail();
        });
    }

    private void tambahItem() {
        Ui.jalankan(this, () -> {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            daftarItem.add(new DetailPeminjaman((Alat) cmbAlat.getSelectedItem(), jumlah));
            tampilkanItem();
        });
    }

    private void hapusItem() {
        int baris = tabelItem.getSelectedRow();
        if (baris >= 0) {
            daftarItem.remove(baris);
            tampilkanItem();
        }
    }

    private void tampilkanItem() {
        List<Object[]> baris = new ArrayList<>();
        for (DetailPeminjaman d : daftarItem) {
            Alat a = d.getAlat();
            baris.add(new Object[] {a.getKode(), a.getNama(), a.getJenis(), d.getJumlah()});
        }
        Ui.isiTabel(modelItem, baris);
    }

    private void simpan() {
        Ui.jalankan(this, () -> {
            Peminjaman p = new Peminjaman(Format.parseTanggal(txtTanggalPinjam.getText()),
                    (Anggota) cmbAnggota.getSelectedItem(), petugas);
            for (DetailPeminjaman d : daftarItem) {
                p.tambahDetail(d.getAlat(), d.getJumlah()); // alat yang sama digabung
            }
            service.pinjam(p);
            Pesan.info(this, "Peminjaman " + p.getNo() + " berhasil disimpan.");
            reset();
            muatData();
        });
    }

    private void reset() {
        daftarItem.clear();
        tampilkanItem();
        txtJumlah.setText("1");
        txtTanggalPinjam.setText(LocalDate.now().toString());
    }

    private void kembalikan() {
        Ui.jalankan(this, () -> {
            int baris = tabelTransaksi.getSelectedRow();
            if (baris < 0) {
                throw new IllegalArgumentException("Pilih transaksi yang akan dikembalikan.");
            }
            Peminjaman p = service.kembalikan(daftarTransaksi.get(baris).getNo(),
                    Format.parseTanggal(txtTanggalKembali.getText()));
            Pesan.info(this, "Pengembalian " + p.getNo() + " berhasil disimpan.\nTotal denda: "
                    + Format.rupiah(p.getTotalDenda()));
            muatData();
            tabelTransaksi.setRowSelectionInterval(baris, baris);
        });
    }

    private void tampilkanDetail() {
        List<Object[]> baris = new ArrayList<>();
        int pilihan = tabelTransaksi.getSelectedRow();
        if (pilihan >= 0) {
            for (DetailPeminjaman d : daftarTransaksi.get(pilihan).getDetail()) {
                baris.add(new Object[] {d.getAlat().getNama(), d.getJumlah(),
                    Format.tanggal(d.getTglKembali()), Format.rupiah(d.getDenda())});
            }
        }
        Ui.isiTabel(modelDetail, baris);
    }
}
