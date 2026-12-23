package siplab.view;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

/** Input tanggal dd-MM-yyyy; teks yang bukan tanggal otomatis ditolak oleh JSpinner. */
class InputTanggal extends JSpinner {
    InputTanggal(LocalDate awal) {
        super(new SpinnerDateModel());
        setEditor(new DateEditor(this, "dd-MM-yyyy"));
        setTanggal(awal);
    }

    LocalDate getTanggal() {
        return ((Date) getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    final void setTanggal(LocalDate tanggal) {
        setValue(Date.from(tanggal.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }
}
