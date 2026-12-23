package siplab.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public final class Format {
    private static final DateTimeFormatter TAMPILAN = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Format() {
    }

    public static String tanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(TAMPILAN);
    }

    /** Membaca input form berformat yyyy-MM-dd. */
    public static LocalDate parseTanggal(String teks) {
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal salah. Gunakan yyyy-MM-dd, contoh: 2026-12-18.");
        }
    }

    public static String rupiah(long nilai) {
        return "Rp" + NumberFormat.getIntegerInstance(new Locale("id", "ID")).format(nilai);
    }
}
