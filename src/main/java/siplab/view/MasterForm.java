package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import siplab.dao.Dao;
import siplab.util.Pesan;

/**
 * Kerangka form CRUD: input, tombol, pencarian, dan tabel. AnggotaForm dan AlatForm hanya
 * mengisi bagian yang berbeda lewat method abstract di bawah.
 */
abstract class MasterForm<T> extends JPanel implements Halaman {
    private final String namaData;
    private final Dao<T> dao;
    private final JPanel panelInput = Ui.panelInput();
    private final JTextField txtCari = new JTextField(15);
    private final JComboBox<String> cmbFilter = new JComboBox<>();
    protected final DefaultTableModel model;
    protected final JTable tabel;

    MasterForm(String namaData, Dao<T> dao, String[] daftarJenis, String... kolomTabel) {
        super(new BorderLayout(0, 8));
        this.namaData = namaData;
        this.dao = dao;
        this.model = Ui.modelTabel(kolomTabel);
        this.tabel = Ui.tabel(model);
        tabel.setAutoCreateRowSorter(true); // klik judul kolom untuk mengurutkan
        cmbFilter.addItem("Semua jenis");
        for (String jenis : daftarJenis) {
            cmbFilter.addItem(jenis);
        }
        susunTampilan();
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                tampilkanPilihan();
            }
        });
    }

    /** Membuat object dari input; setter model melempar IllegalArgumentException bila tidak sah. */
    protected abstract T bacaForm();

    protected abstract void isiForm(T data);

    protected abstract void kosongkanForm();

    /** Isi input primary key, dipakai saat menghapus. */
    protected abstract String bacaKode();

    /** Mencari data lalu menampilkannya di tabel; jenis kosong berarti semua. Kolom pertama = kode. */
    protected abstract void isiTabel(String kataKunci, String jenis) throws SQLException;

    protected final void tambahInput(JLabel label, JComponent input) {
        Ui.tambahBaris(panelInput, panelInput.getComponentCount() / 2, label, input);
    }

    private void susunTampilan() {
        Ui.beriJudul(panelInput, "Data " + namaData);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(panelInput, BorderLayout.NORTH);
        atas.add(panelTombol(), BorderLayout.CENTER);
        atas.add(panelCari(), BorderLayout.SOUTH);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
    }

    private JPanel panelTombol() {
        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");
        btnSimpan.addActionListener(e -> proses("disimpan", () -> dao.simpan(bacaForm())));
        btnUbah.addActionListener(e -> proses("diubah", () -> dao.ubah(bacaForm())));
        btnHapus.addActionListener(e -> hapus());
        btnBersihkan.addActionListener(e -> bersihkan());
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panel.add(btnSimpan);
        panel.add(btnUbah);
        panel.add(btnHapus);
        panel.add(btnBersihkan);
        return panel;
    }

    private JPanel panelCari() {
        JButton btnCari = new JButton("Cari");
        JButton btnSemua = new JButton("Tampilkan semua");
        btnCari.addActionListener(e -> cari());
        txtCari.addActionListener(e -> cari());
        btnSemua.addActionListener(e -> muatData());
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        panel.add(new JLabel("Cari nama / kode:"));
        panel.add(txtCari);
        panel.add(cmbFilter);
        panel.add(btnCari);
        panel.add(btnSemua);
        return panel;
    }

    private void hapus() {
        String kode = bacaKode();
        if (kode.isEmpty()) {
            Pesan.validasi(this, new IllegalArgumentException("Pilih data yang akan dihapus."));
        } else if (Pesan.konfirmasi(this, "Hapus " + namaData.toLowerCase() + " " + kode + "?")) {
            proses("dihapus", () -> dao.hapus(kode));
        }
    }

    private void proses(String hasil, Ui.Aksi aksi) {
        if (Ui.jalankan(this, aksi)) {
            Pesan.info(this, namaData + " berhasil " + hasil + ".");
            muatData();
        }
    }

    private void tampilkanPilihan() {
        // Setelah diurutkan, nomor baris di layar bisa berbeda dengan nomor baris di model
        int baris = tabel.convertRowIndexToModel(tabel.getSelectedRow());
        String kode = (String) model.getValueAt(baris, 0);
        Ui.jalankan(this, () -> {
            T data = dao.cariById(kode);
            if (data == null) {
                throw new IllegalStateException(namaData + " " + kode + " sudah tidak ada.");
            }
            isiForm(data);
        });
    }

    private void cari() {
        Ui.jalankan(this, () -> {
            String jenis = cmbFilter.getSelectedIndex() == 0 ? "" : (String) cmbFilter.getSelectedItem();
            isiTabel(txtCari.getText().trim(), jenis);
        });
    }

    /** Menampilkan semua data dan mengosongkan pencarian. */
    @Override
    public final void muatData() {
        txtCari.setText("");
        cmbFilter.setSelectedIndex(0);
        bersihkan();
        cari();
    }

    private void bersihkan() {
        tabel.clearSelection();
        kosongkanForm();
    }
}
