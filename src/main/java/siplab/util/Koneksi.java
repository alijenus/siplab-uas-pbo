package siplab.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya pintu ke MySQL. Pemanggil wajib menutup koneksi dengan try-with-resources. */
public final class Koneksi {
    private static final String FILE_KONFIGURASI = "/db.properties";

    private Koneksi() {
    }

    public static Connection buka() throws SQLException {
        Properties konfigurasi = bacaKonfigurasi();
        return DriverManager.getConnection(
                konfigurasi.getProperty("db.url"),
                konfigurasi.getProperty("db.user"),
                konfigurasi.getProperty("db.password"));
    }

    private static Properties bacaKonfigurasi() throws SQLException {
        try (InputStream masukan = Koneksi.class.getResourceAsStream(FILE_KONFIGURASI)) {
            if (masukan == null) {
                throw new SQLException("File db.properties tidak ditemukan.");
            }
            Properties konfigurasi = new Properties();
            konfigurasi.load(masukan);
            return konfigurasi;
        } catch (IOException e) {
            throw new SQLException("File db.properties tidak dapat dibaca.", e);
        }
    }
}
