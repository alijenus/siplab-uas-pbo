package siplab.view;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import siplab.dao.AnggotaDao;
import siplab.model.Anggota;
import siplab.model.Mahasiswa;
import siplab.util.ModelFactory;

public class AnggotaForm extends MasterForm<Anggota> {
    private final AnggotaDao anggotaDao;
    private final JTextField txtId = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(ModelFactory.getJenisAnggota());
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JLabel lblNomorInduk = new JLabel("NIM");
    private final JTextField txtNomorInduk = new JTextField();
    private final JLabel lblProdiUnit = new JLabel("Program studi");
    private final JTextField txtProdiUnit = new JTextField();

    public AnggotaForm() {
        this(new AnggotaDao());
    }

    private AnggotaForm(AnggotaDao anggotaDao) {
        super("Anggota", anggotaDao, ModelFactory.getJenisAnggota(),
                "Kode", "Jenis", "Nama", "No. HP", "NIM / NIDN", "Prodi / Unit");
        this.anggotaDao = anggotaDao;
        tambahInput(new JLabel("Kode anggota"), txtId);
        tambahInput(new JLabel("Jenis"), cmbJenis);
        tambahInput(new JLabel("Nama lengkap"), txtNama);
        tambahInput(new JLabel("No. HP"), txtNoHp);
        tambahInput(lblNomorInduk, txtNomorInduk);
        tambahInput(lblProdiUnit, txtProdiUnit);
        cmbJenis.addActionListener(e -> sesuaikanLabel());
    }

    /** Hanya mengganti teks label; aturan tiap jenis tetap ada di subclass Anggota. */
    private void sesuaikanLabel() {
        boolean mahasiswa = Mahasiswa.JENIS.equals(cmbJenis.getSelectedItem());
        lblNomorInduk.setText(mahasiswa ? "NIM" : "NIDN");
        lblProdiUnit.setText(mahasiswa ? "Program studi" : "Unit kerja");
    }

    @Override
    protected Anggota bacaForm() {
        return ModelFactory.buatAnggota((String) cmbJenis.getSelectedItem(), txtId.getText(),
                txtNama.getText(), txtNoHp.getText(), txtNomorInduk.getText(), txtProdiUnit.getText());
    }

    @Override
    protected String bacaKode() {
        return txtId.getText().trim();
    }

    @Override
    protected void isiForm(Anggota anggota) {
        txtId.setText(anggota.getId());
        cmbJenis.setSelectedItem(anggota.getJenis());
        txtNama.setText(anggota.getNama());
        txtNoHp.setText(anggota.getNoHp());
        txtNomorInduk.setText(anggota.getNomorInduk());
        txtProdiUnit.setText(anggota.getProdiUnit());
    }

    @Override
    protected void kosongkanForm() {
        txtId.setText("");
        cmbJenis.setSelectedIndex(0);
        txtNama.setText("");
        txtNoHp.setText("");
        txtNomorInduk.setText("");
        txtProdiUnit.setText("");
    }

    @Override
    protected void isiTabel(String kataKunci, String jenis) throws SQLException {
        List<Object[]> baris = new ArrayList<>();
        for (Anggota a : anggotaDao.cari(kataKunci, jenis)) {
            baris.add(new Object[] {a.getId(), a.getJenis(), a.getNama(), a.getNoHp(),
                a.getNomorInduk(), a.getProdiUnit()});
        }
        Ui.isiTabel(model, baris);
        Ui.sesuaikanLebar(tabel);
    }
}
