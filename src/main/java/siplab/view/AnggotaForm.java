package siplab.view;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import siplab.dao.AnggotaDao;
import siplab.model.Anggota;
import siplab.model.ModelFactory;

public class AnggotaForm extends MasterForm<Anggota> {
    private final AnggotaDao anggotaDao;
    private final JTextField txtId;
    private final JComboBox<String> cmbJenis = new JComboBox<>(ModelFactory.getJenisAnggota());
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtNomorInduk = new JTextField();
    private final JTextField txtProdiUnit = new JTextField();

    public AnggotaForm() {
        this(new AnggotaDao(), new JTextField(14));
    }

    private AnggotaForm(AnggotaDao anggotaDao, JTextField txtId) {
        super("Data Anggota", anggotaDao, txtId, ModelFactory.getJenisAnggota(),
                "ID", "Jenis", "Nama", "No. HP", "NIM/NIDN", "Prodi/Unit");
        this.anggotaDao = anggotaDao;
        this.txtId = txtId;
        tambahInput(new JLabel("ID Anggota"), txtId);
        tambahInput(new JLabel("Jenis"), cmbJenis);
        tambahInput(new JLabel("Nama"), txtNama);
        tambahInput(new JLabel("No. HP"), txtNoHp);
        tambahInput(new JLabel("NIM / NIDN"), txtNomorInduk);
        tambahInput(new JLabel("Prodi / Unit"), txtProdiUnit);
    }

    @Override
    protected Anggota bacaForm() {
        return ModelFactory.buatAnggota((String) cmbJenis.getSelectedItem(), txtId.getText(),
                txtNama.getText(), txtNoHp.getText(), txtNomorInduk.getText(), txtProdiUnit.getText());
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
    protected Object[] barisTabel(Anggota anggota) {
        return new Object[] {anggota.getId(), anggota.getJenis(), anggota.getNama(), anggota.getNoHp(),
            anggota.getNomorInduk(), anggota.getProdiUnit()};
    }

    @Override
    protected List<Anggota> cari(String kataKunci, String jenis) throws SQLException {
        return anggotaDao.cari(kataKunci, jenis);
    }
}
