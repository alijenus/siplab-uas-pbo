package siplab.util;

import java.sql.SQLException;

/** Mengubah kode error MySQL menjadi pesan yang dimengerti petugas. */
public final class PesanDatabase {
    private static final int AKSES_DITOLAK = 1045;
    private static final int DATABASE_TIDAK_ADA = 1049;
    private static final int DATA_DUPLIKAT = 1062;
    private static final int MASIH_DIPAKAI = 1451;

    private PesanDatabase() {
    }

    public static String dari(SQLException e) {
        String sqlState = e.getSQLState();
        if (sqlState != null && sqlState.startsWith("08")) {
            return "Tidak dapat terhubung ke MySQL.\n"
                    + "Pastikan MySQL di XAMPP Control Panel sudah Start dan port di db.properties benar.";
        }
        return switch (e.getErrorCode()) {
            case AKSES_DITOLAK -> "User atau password MySQL di db.properties salah.";
            case DATABASE_TIDAK_ADA -> "Database siplab belum ada. Import database/siplab.sql lewat phpMyAdmin.";
            case DATA_DUPLIKAT -> "Data ditolak: kode/ID atau NIM/NIDN tersebut sudah terdaftar.";
            case MASIH_DIPAKAI -> "Data tidak dapat dihapus karena sudah dipakai di transaksi peminjaman.";
            default -> "Terjadi kesalahan database: " + e.getMessage();
        };
    }
}
