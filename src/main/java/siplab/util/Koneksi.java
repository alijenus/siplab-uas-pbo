package siplab.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya pintu ke MySQL. Pemanggil wajib menutup koneksi dengan try-with-resources. */
public final class Koneksi {
    private static final String NAMA_FILE = "db.properties";

    private Koneksi() {
    }

    public static Connection getConnection() throws SQLException {
        Properties p = muatProperti();
        String url = p.getProperty("db.url");
        try {
            return DriverManager.getConnection(url, p.getProperty("db.user"), p.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke MySQL (" + url + "). Pastikan MySQL sudah berjalan, "
                    + "database 'siplab' sudah dibuat dari db/siplab.sql, dan user/password di db.properties benar.",
                    e.getSQLState(), e.getErrorCode(), e);
        }
    }

    /** File di folder kerja diutamakan, supaya konfigurasi bisa diubah tanpa build ulang. */
    private static Properties muatProperti() throws SQLException {
        Path fileLuar = Path.of(NAMA_FILE);
        try (InputStream masukan = Files.exists(fileLuar)
                ? Files.newInputStream(fileLuar)
                : Koneksi.class.getResourceAsStream("/" + NAMA_FILE)) {
            if (masukan == null) {
                throw new SQLException("File db.properties tidak ditemukan.");
            }
            Properties p = new Properties();
            p.load(masukan);
            return p;
        } catch (IOException e) {
            throw new SQLException("File db.properties tidak dapat dibaca.", e);
        }
    }
}
