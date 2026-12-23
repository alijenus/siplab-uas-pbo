package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import siplab.dao.AlatDao;
import siplab.dao.AnggotaDao;
import siplab.model.Alat;
import siplab.model.Anggota;
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.service.PeminjamanService;

/** Transaksi master-detail: satu anggota (header) meminjam beberapa alat (detail). */
public class PeminjamanForm extends JPanel implements Halaman {
    private final Petugas petugas;
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final AlatDao alatDao = new AlatDao();
    private final PeminjamanService service = new PeminjamanService();

    private final InputTanggal inputTanggal = new InputTanggal(LocalDate.now());
    private final JComboBox<Anggota> cmbAnggota = new JComboBox<>();
    private final JLabel lblAturan = new JLabel(" ");
    private final JComboBox<Alat> cmbAlat = new JComboBox<>();
    private final JSpinner inputJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final DefaultTableModel model = Ui.modelTabel("Kode", "Nama Alat", "Jenis", "Jumlah");
    private final JTable tabel = Ui.tabel(model);

    /** Alat yang dipilih beserta jumlahnya, belum tersimpan ke database. */
    private final Map<Alat, Integer> keranjang = new LinkedHashMap<>();

    public PeminjamanForm(Petugas petugas) {
        super(new BorderLayout(0, 12));
        this.petugas = petugas;

        JPanel header = new JPanel(new GridLayout(0, 2, 8, 8));
        header.add(new JLabel("Tanggal pinjam"));
        header.add(inputTanggal);
        header.add(new JLabel("Anggota"));
        header.add(cmbAnggota);
        header.add(new JLabel("Aturan pinjam"));
        header.add(lblAturan);

        JButton btnTambah = new JButton("Tambah Alat");
        JButton btnBuang = new JButton("Hapus Baris");
        JPanel panelAlat = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelAlat.add(new JLabel("Alat:"));
        panelAlat.add(cmbAlat);
        panelAlat.add(new JLabel("Jumlah:"));
        panelAlat.add(inputJumlah);
        panelAlat.add(btnTambah);
        panelAlat.add(btnBuang);

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.add(Ui.judul("Peminjaman Alat"), BorderLayout.NORTH);
        atas.add(header, BorderLayout.CENTER);
        atas.add(panelAlat, BorderLayout.SOUTH);

        JButton btnSimpan = new JButton("Simpan Peminjaman");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bawah.add(btnSimpan);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        cmbAnggota.addActionListener(e -> tampilkanAturan());
        btnTambah.addActionListener(e -> tambahAlat());
        btnBuang.addActionListener(e -> hapusBaris());
        btnSimpan.addActionListener(e -> simpan());
    }

    @Override
    public void muatData() {
        Ui.jalankan(this, () -> {
            cmbAnggota.removeAllItems();
            anggotaDao.cariSemua().forEach(cmbAnggota::addItem);
            cmbAlat.removeAllItems();
            alatDao.cariSemua().forEach(cmbAlat::addItem);
            inputTanggal.setTanggal(LocalDate.now());
            inputJumlah.setValue(1);
            keranjang.clear();
            tampilkanKeranjang();
        });
    }

    private void tampilkanAturan() {
        Anggota anggota = (Anggota) cmbAnggota.getSelectedItem();
        lblAturan.setText(anggota == null ? " " : "Maksimal " + anggota.getBatasPinjam()
                + " alat, selama " + anggota.getLamaPinjam() + " hari");
    }

    private void tambahAlat() {
        Alat alat = (Alat) cmbAlat.getSelectedItem();
        if (alat != null) {
            keranjang.merge(alat, (Integer) inputJumlah.getValue(), Integer::sum);
            tampilkanKeranjang();
        }
    }

    private void hapusBaris() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            Ui.info(this, "Pilih baris alat yang akan dihapus.");
            return;
        }
        String kode = (String) model.getValueAt(baris, 0);
        keranjang.keySet().removeIf(alat -> alat.getKode().equals(kode));
        tampilkanKeranjang();
    }

    private void tampilkanKeranjang() {
        model.setRowCount(0);
        keranjang.forEach((alat, jumlah) ->
                model.addRow(new Object[] {alat.getKode(), alat.getNama(), alat.getJenis(), jumlah}));
    }

    private void simpan() {
        Ui.jalankan(this, () -> {
            Peminjaman peminjaman = new Peminjaman(inputTanggal.getTanggal(),
                    (Anggota) cmbAnggota.getSelectedItem(), petugas);
            keranjang.forEach(peminjaman::tambahDetail);
            service.pinjam(peminjaman);
            muatData();
            PreviewDialog.tampilkanBukti(this, peminjaman);
        });
    }
}
