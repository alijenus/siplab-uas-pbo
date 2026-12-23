package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;
import siplab.model.RekapAnggota;
import siplab.service.PeminjamanService;
import siplab.util.Format;
import siplab.util.LaporanPdf;

public class RekapForm extends JPanel implements Halaman {
    private final PeminjamanService service = new PeminjamanService();
    private final InputTanggal inputAwal = new InputTanggal(LocalDate.now().withDayOfMonth(1));
    private final InputTanggal inputAkhir = new InputTanggal(LocalDate.now());
    private final DefaultTableModel model = Ui.modelTabel(
            "ID", "Nama Anggota", "Jenis", "Jumlah Transaksi", "Jumlah Unit", "Total Denda");

    public RekapForm() {
        super(new BorderLayout(0, 12));
        JButton btnTampil = new JButton("Tampilkan");
        JButton btnCetak = new JButton("Preview/Cetak PDF");
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filter.add(new JLabel("Tanggal pinjam dari"));
        filter.add(inputAwal);
        filter.add(new JLabel("sampai"));
        filter.add(inputAkhir);
        filter.add(btnTampil);
        filter.add(btnCetak);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(Ui.judul("Rekap Peminjaman per Periode"), BorderLayout.NORTH);
        atas.add(filter, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(Ui.tabel(model)), BorderLayout.CENTER);

        btnTampil.addActionListener(e -> muatData());
        btnCetak.addActionListener(e -> cetak());
    }

    @Override
    public void muatData() {
        Ui.jalankan(this, () -> {
            model.setRowCount(0);
            for (RekapAnggota r : service.rekapPerAnggota(inputAwal.getTanggal(), inputAkhir.getTanggal())) {
                model.addRow(new Object[] {r.idAnggota(), r.nama(), r.jenis(), r.jumlahTransaksi(),
                    r.jumlahUnit(), Format.rupiah(r.totalDenda())});
            }
        });
    }

    private void cetak() {
        Ui.jalankan(this, () -> {
            LocalDate awal = inputAwal.getTanggal();
            LocalDate akhir = inputAkhir.getTanggal();
            List<RekapAnggota> daftar = service.rekapPerAnggota(awal, akhir);
            if (daftar.isEmpty()) {
                throw new IllegalArgumentException("Tidak ada transaksi pada periode tersebut.");
            }
            new PreviewDialog(this, "Rekap_" + awal + "_" + akhir,
                    LaporanPdf.rekapPeriode(awal, akhir, daftar)).setVisible(true);
        });
    }
}
