package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import siplab.model.Peminjaman;
import siplab.service.LaporanService;
import siplab.service.PeminjamanService;
import siplab.util.Format;

/** Memilih parameter L1 dan L2, lalu membuka pratinjaunya. */
public class LaporanForm extends JPanel implements Halaman {
    private final LaporanService laporanService = new LaporanService();
    private final PeminjamanService peminjamanService = new PeminjamanService();
    private final JComboBox<String> cmbNomor = new JComboBox<>();
    private final JTextField txtAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtAkhir = new JTextField(LocalDate.now().toString(), 10);

    public LaporanForm() {
        super(new BorderLayout());
        JButton btnBukti = new JButton("Pratinjau Bukti");
        JButton btnRekap = new JButton("Pratinjau Rekap");
        btnBukti.addActionListener(e -> pratinjauBukti());
        btnRekap.addActionListener(e -> pratinjauRekap());

        JPanel panelBukti = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        Ui.beriJudul(panelBukti, "L1 - Bukti Peminjaman (per nomor transaksi)");
        panelBukti.add(new JLabel("No. transaksi:"));
        panelBukti.add(cmbNomor);
        panelBukti.add(btnBukti);

        JPanel panelRekap = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        Ui.beriJudul(panelRekap, "L2 - Rekap Peminjaman per Periode (per anggota)");
        panelRekap.add(new JLabel("Tanggal awal (yyyy-MM-dd):"));
        panelRekap.add(txtAwal);
        panelRekap.add(new JLabel("Tanggal akhir (yyyy-MM-dd):"));
        panelRekap.add(txtAkhir);
        panelRekap.add(btnRekap);

        JPanel atas = new JPanel(new GridLayout(0, 1, 0, 12));
        atas.add(panelBukti);
        atas.add(panelRekap);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(atas, BorderLayout.NORTH);
    }

    @Override
    public void muatData() {
        Ui.jalankan(this, () -> {
            cmbNomor.removeAllItems();
            for (Peminjaman p : peminjamanService.cariSemua()) {
                cmbNomor.addItem(p.getNo());
            }
        });
    }

    private void pratinjauBukti() {
        Ui.jalankan(this, () -> {
            String no = (String) cmbNomor.getSelectedItem();
            new PratinjauDialog(this, laporanService.buktiPeminjaman(no), "Bukti_" + no).setVisible(true);
        });
    }

    private void pratinjauRekap() {
        Ui.jalankan(this, () -> {
            LocalDate awal = Format.parseTanggal(txtAwal.getText());
            LocalDate akhir = Format.parseTanggal(txtAkhir.getText());
            new PratinjauDialog(this, laporanService.rekapPeriode(awal, akhir),
                    "Rekap_" + awal + "_" + akhir).setVisible(true);
        });
    }
}
