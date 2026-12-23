package siplab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import siplab.model.Laporan;
import siplab.util.Format;
import siplab.util.Koneksi;

/** Query kedua laporan. Hasilnya langsung disusun menjadi Laporan. */
public class LaporanDao {

    /** L1: JOIN 5 tabel. Mengembalikan null bila nomor tidak ditemukan. */
    public Laporan buktiPeminjaman(String no) throws SQLException {
        String sql = "SELECT p.no_peminjaman, p.tanggal, p.status, "
                + "a.id, a.nama AS nama_anggota, a.jenis AS jenis_anggota, pt.nama AS nama_petugas, "
                + "al.kode, al.nama AS nama_alat, al.jenis AS jenis_alat, "
                + "d.jumlah, d.tgl_kembali, d.denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN petugas pt ON pt.id = p.id_petugas "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no_peminjaman "
                + "JOIN alat al ON al.kode = d.kode_alat "
                + "WHERE p.no_peminjaman = ? "
                + "ORDER BY d.id";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> info = new ArrayList<>();
                List<Object[]> baris = new ArrayList<>();
                int totalUnit = 0;
                long totalDenda = 0;
                while (rs.next()) {
                    if (baris.isEmpty()) {
                        info.add("No. Transaksi: " + rs.getString("no_peminjaman"));
                        info.add("Tanggal Pinjam: " + Format.tanggal(rs.getObject("tanggal", LocalDate.class)));
                        info.add("Anggota: " + rs.getString("id") + " - " + rs.getString("nama_anggota")
                                + " (" + rs.getString("jenis_anggota") + ")");
                        info.add("Petugas: " + rs.getString("nama_petugas"));
                        info.add("Status: " + rs.getString("status"));
                    }
                    int jumlah = rs.getInt("jumlah");
                    long denda = rs.getLong("denda");
                    baris.add(new Object[] {baris.size() + 1, rs.getString("kode"), rs.getString("nama_alat"),
                        rs.getString("jenis_alat"), jumlah,
                        Format.tanggal(rs.getObject("tgl_kembali", LocalDate.class)), Format.rupiah(denda)});
                    totalUnit += jumlah;
                    totalDenda += denda;
                }
                if (baris.isEmpty()) {
                    return null;
                }
                return new Laporan("BUKTI PEMINJAMAN ALAT LABORATORIUM", info,
                        new String[] {"No", "Kode", "Nama Alat", "Jenis", "Jumlah", "Tgl Kembali", "Denda"},
                        baris, List.of("Total unit: " + totalUnit, "Total denda: " + Format.rupiah(totalDenda)));
            }
        }
    }

    /**
     * L2: JOIN 3 tabel + GROUP BY per anggota.
     * COUNT memakai DISTINCT karena JOIN ke detail membuat satu transaksi muncul beberapa baris.
     */
    public Laporan rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT a.id, a.nama, a.jenis, "
                + "COUNT(DISTINCT p.no_peminjaman) AS jml_transaksi, "
                + "SUM(d.jumlah) AS total_unit, "
                + "COALESCE(SUM(d.denda), 0) AS total_denda "
                + "FROM anggota a "
                + "JOIN peminjaman p ON p.id_anggota = a.id "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no_peminjaman "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY a.id, a.nama, a.jenis "
                + "ORDER BY total_denda DESC, a.nama";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, awal);
            ps.setObject(2, akhir);
            try (ResultSet rs = ps.executeQuery()) {
                List<Object[]> baris = new ArrayList<>();
                int totalTransaksi = 0;
                int totalUnit = 0;
                long totalDenda = 0;
                while (rs.next()) {
                    int transaksi = rs.getInt("jml_transaksi");
                    int unit = rs.getInt("total_unit");
                    long denda = rs.getLong("total_denda");
                    baris.add(new Object[] {baris.size() + 1, rs.getString("id"), rs.getString("nama"),
                        rs.getString("jenis"), transaksi, unit, Format.rupiah(denda)});
                    totalTransaksi += transaksi;
                    totalUnit += unit;
                    totalDenda += denda;
                }
                return new Laporan("REKAP PEMINJAMAN PER PERIODE",
                        List.of("Periode: " + Format.tanggal(awal) + " s.d. " + Format.tanggal(akhir)),
                        new String[] {"No", "Kode", "Nama Anggota", "Jenis", "Jml Transaksi", "Total Unit",
                            "Total Denda"},
                        baris, List.of("Jumlah anggota: " + baris.size(), "Total transaksi: " + totalTransaksi,
                                "Total unit dipinjam: " + totalUnit, "Total denda: " + Format.rupiah(totalDenda)));
            }
        }
    }
}
