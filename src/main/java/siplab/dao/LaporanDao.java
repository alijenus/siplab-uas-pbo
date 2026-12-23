package siplab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import siplab.model.RekapAnggota;
import siplab.util.Koneksi;

public class LaporanDao {

    /**
     * Rekap per anggota untuk transaksi yang tanggal pinjamnya di antara awal dan akhir.
     * COUNT memakai DISTINCT karena JOIN ke detail membuat satu transaksi muncul beberapa baris.
     */
    public List<RekapAnggota> rekapPerAnggota(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT a.id, a.nama, a.jenis, "
                + "COUNT(DISTINCT p.no) AS jumlah_transaksi, "
                + "SUM(d.jumlah) AS jumlah_unit, "
                + "SUM(d.denda) AS total_denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY a.id, a.nama, a.jenis "
                + "ORDER BY jumlah_transaksi DESC, a.nama";
        try (Connection koneksi = Koneksi.buka();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setObject(1, awal);
            ps.setObject(2, akhir);
            try (ResultSet rs = ps.executeQuery()) {
                List<RekapAnggota> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(new RekapAnggota(rs.getString("id"), rs.getString("nama"),
                            rs.getString("jenis"), rs.getInt("jumlah_transaksi"),
                            rs.getInt("jumlah_unit"), rs.getInt("total_denda")));
                }
                return hasil;
            }
        }
    }
}
