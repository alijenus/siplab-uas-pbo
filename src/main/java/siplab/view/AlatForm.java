package siplab.view;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import siplab.dao.AlatDao;
import siplab.model.Alat;
import siplab.util.ModelFactory;

public class AlatForm extends MasterForm<Alat> {
    private final AlatDao alatDao;
    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(ModelFactory.getJenisAlat());
    private final JTextField txtStok = new JTextField();

    public AlatForm() {
        this(new AlatDao());
    }

    private AlatForm(AlatDao alatDao) {
        super("Alat", alatDao, ModelFactory.getJenisAlat(), "Kode", "Nama Alat", "Jenis", "Stok");
        this.alatDao = alatDao;
        tambahInput(new JLabel("Kode alat"), txtKode);
        tambahInput(new JLabel("Nama alat"), txtNama);
        tambahInput(new JLabel("Jenis"), cmbJenis);
        tambahInput(new JLabel("Stok"), txtStok);
    }

    /** parseInt melempar NumberFormatException bila stok bukan angka; ditangani Ui.jalankan(). */
    @Override
    protected Alat bacaForm() {
        return ModelFactory.buatAlat((String) cmbJenis.getSelectedItem(), txtKode.getText(),
                txtNama.getText(), Integer.parseInt(txtStok.getText().trim()));
    }

    @Override
    protected String bacaKode() {
        return txtKode.getText().trim();
    }

    @Override
    protected void isiForm(Alat alat) {
        txtKode.setText(alat.getKode());
        txtNama.setText(alat.getNama());
        cmbJenis.setSelectedItem(alat.getJenis());
        txtStok.setText(String.valueOf(alat.getStok()));
    }

    @Override
    protected void kosongkanForm() {
        txtKode.setText("");
        txtNama.setText("");
        cmbJenis.setSelectedIndex(0);
        txtStok.setText("");
    }

    @Override
    protected void isiTabel(String kataKunci, String jenis) throws SQLException {
        List<Object[]> baris = new ArrayList<>();
        for (Alat a : alatDao.cari(kataKunci, jenis)) {
            baris.add(new Object[] {a.getKode(), a.getNama(), a.getJenis(), a.getStok()});
        }
        Ui.isiTabel(model, baris);
        Ui.sesuaikanLebar(tabel);
    }
}
