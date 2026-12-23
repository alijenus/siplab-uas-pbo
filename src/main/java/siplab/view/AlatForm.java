package siplab.view;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import siplab.dao.AlatDao;
import siplab.model.Alat;
import siplab.model.ModelFactory;

public class AlatForm extends MasterForm<Alat> {
    private final AlatDao alatDao;
    private final JTextField txtKode;
    private final JComboBox<String> cmbJenis = new JComboBox<>(ModelFactory.getJenisAlat());
    private final JTextField txtNama = new JTextField();
    private final JTextField txtStok = new JTextField();

    public AlatForm() {
        this(new AlatDao(), new JTextField(14));
    }

    private AlatForm(AlatDao alatDao, JTextField txtKode) {
        super("Data Alat", alatDao, txtKode, ModelFactory.getJenisAlat(), "Kode", "Jenis", "Nama", "Stok");
        this.alatDao = alatDao;
        this.txtKode = txtKode;
        tambahInput(new JLabel("Kode Alat"), txtKode);
        tambahInput(new JLabel("Jenis"), cmbJenis);
        tambahInput(new JLabel("Nama"), txtNama);
        tambahInput(new JLabel("Stok tersedia"), txtStok);
    }

    @Override
    protected Alat bacaForm() {
        return ModelFactory.buatAlat((String) cmbJenis.getSelectedItem(), txtKode.getText(),
                txtNama.getText(), bacaStok());
    }

    private int bacaStok() {
        try {
            return Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa angka bulat.");
        }
    }

    @Override
    protected void isiForm(Alat alat) {
        txtKode.setText(alat.getKode());
        cmbJenis.setSelectedItem(alat.getJenis());
        txtNama.setText(alat.getNama());
        txtStok.setText(String.valueOf(alat.getStok()));
    }

    @Override
    protected void kosongkanForm() {
        txtKode.setText("");
        cmbJenis.setSelectedIndex(0);
        txtNama.setText("");
        txtStok.setText("");
    }

    @Override
    protected Object[] barisTabel(Alat alat) {
        return new Object[] {alat.getKode(), alat.getJenis(), alat.getNama(), alat.getStok()};
    }

    @Override
    protected List<Alat> cari(String kataKunci, String jenis) throws SQLException {
        return alatDao.cari(kataKunci, jenis);
    }
}
