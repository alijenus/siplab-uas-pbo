package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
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

/**
 * Kerangka form CRUD: tabel, pencarian, dan tombol. AnggotaForm dan AlatForm hanya mengisi
 * bagian yang berbeda lewat method abstract di bawah.
 */
abstract class MasterForm<T> extends JPanel implements Halaman {
    private static final String SEMUA_JENIS = "Semua jenis";

    private final Dao<T> dao;
    private final JTextField kolomKunci;
    private final JPanel panelInput = new JPanel(new GridLayout(0, 2, 8, 8));
    private final JTextField txtCari = new JTextField(14);
    private final JComboBox<String> cmbFilter = new JComboBox<>();
    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final DefaultTableModel model;
    private final JTable tabel;
    private List<T> daftar = List.of();

    /** kolomKunci adalah input primary key; dikunci saat mengubah data lama. */
    MasterForm(String judul, Dao<T> dao, JTextField kolomKunci, String[] daftarJenis, String... kolomTabel) {
        super(new BorderLayout(16, 0));
        this.dao = dao;
        this.kolomKunci = kolomKunci;
        this.model = Ui.modelTabel(kolomTabel);
        this.tabel = Ui.tabel(model);
        cmbFilter.addItem(SEMUA_JENIS);
        for (String jenis : daftarJenis) {
            cmbFilter.addItem(jenis);
        }
        susunTampilan(judul);
        pasangAksi();
        aturTombol(false);
    }

    /** Membuat object dari input; setter model melempar IllegalArgumentException bila tidak sah. */
    protected abstract T bacaForm();

    protected abstract void isiForm(T data);

    protected abstract void kosongkanForm();

    protected abstract Object[] barisTabel(T data);

    protected abstract List<T> cari(String kataKunci, String jenis) throws SQLException;

    protected final void tambahInput(JComponent label, JComponent input) {
        panelInput.add(label);
        panelInput.add(input);
    }

    private void susunTampilan(String judul) {
        JButton btnBersih = new JButton("Bersihkan");
        btnBersih.addActionListener(e -> bersihkan());
        JPanel panelTombol = new JPanel(new GridLayout(2, 2, 8, 8));
        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersih);

        JPanel susunanInput = new JPanel(new BorderLayout(0, 16));
        susunanInput.add(panelInput, BorderLayout.NORTH);
        susunanInput.add(panelTombol, BorderLayout.CENTER);
        JPanel sisiInput = new JPanel(new BorderLayout());
        sisiInput.add(susunanInput, BorderLayout.NORTH);

        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatData());
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelCari.add(new JLabel("Cari kode/nama:"));
        panelCari.add(txtCari);
        panelCari.add(cmbFilter);
        panelCari.add(btnCari);
        JPanel sisiTabel = new JPanel(new BorderLayout(0, 8));
        sisiTabel.add(panelCari, BorderLayout.NORTH);
        sisiTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(Ui.judul(judul), BorderLayout.NORTH);
        add(sisiInput, BorderLayout.WEST);
        add(sisiTabel, BorderLayout.CENTER);
    }

    private void pasangAksi() {
        txtCari.addActionListener(e -> muatData());
        cmbFilter.addActionListener(e -> muatData());
        btnSimpan.addActionListener(e -> proses("Data berhasil disimpan.", () -> dao.simpan(bacaForm())));
        btnUbah.addActionListener(e -> proses("Data berhasil diubah.", () -> dao.ubah(bacaForm())));
        btnHapus.addActionListener(e -> {
            if (Ui.konfirmasi(this, "Hapus data " + kolomKunci.getText() + "?")) {
                proses("Data berhasil dihapus.", () -> dao.hapus(kolomKunci.getText()));
            }
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0) {
                isiForm(daftar.get(baris));
                aturTombol(true);
            }
        });
    }

    private void proses(String pesanBerhasil, Ui.Aksi aksi) {
        if (Ui.jalankan(this, aksi)) {
            Ui.info(this, pesanBerhasil);
            muatData();
        }
    }

    @Override
    public final void muatData() {
        Ui.jalankan(this, () -> {
            String jenis = cmbFilter.getSelectedIndex() == 0 ? "" : (String) cmbFilter.getSelectedItem();
            daftar = cari(txtCari.getText().trim(), jenis);
            model.setRowCount(0);
            for (T data : daftar) {
                model.addRow(barisTabel(data));
            }
            bersihkan();
        });
    }

    private void bersihkan() {
        tabel.clearSelection();
        kosongkanForm();
        aturTombol(false);
    }

    private void aturTombol(boolean adaPilihan) {
        kolomKunci.setEnabled(!adaPilihan);
        btnSimpan.setEnabled(!adaPilihan);
        btnUbah.setEnabled(adaPilihan);
        btnHapus.setEnabled(adaPilihan);
    }
}
