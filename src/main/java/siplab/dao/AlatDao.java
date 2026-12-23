package siplab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siplab.model.Alat;
import siplab.model.ModelFactory;
import siplab.util.Koneksi;

public class AlatDao implements Dao<Alat> {

    @Override
    public void simpan(Alat alat) throws SQLException {
        jalankan("INSERT INTO alat (jenis, nama, stok, kode) VALUES (?, ?, ?, ?)", alat);
    }

    @Override
    public void ubah(Alat alat) throws SQLException {
        jalankan("UPDATE alat SET jenis = ?, nama = ?, stok = ? WHERE kode = ?", alat);
    }

    /** INSERT dan UPDATE di atas sengaja memakai urutan parameter yang sama. */
    private void jalankan(String sql, Alat alat) throws SQLException {
        try (Connection koneksi = Koneksi.buka();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, alat.getJenis());
            ps.setString(2, alat.getNama());
            ps.setInt(3, alat.getStok());
            ps.setString(4, alat.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(String kode) throws SQLException {
        try (Connection koneksi = Koneksi.buka();
             PreparedStatement ps = koneksi.prepareStatement("DELETE FROM alat WHERE kode = ?")) {
            ps.setString(1, kode);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Alat> cariSemua() throws SQLException {
        return cari("");
    }

    /** Pencarian di semua jenis alat. */
    public List<Alat> cari(String kataKunci) throws SQLException {
        return cari(kataKunci, "");
    }

    /** Overloading: pencarian dibatasi jenis tertentu; jenis kosong berarti semua. */
    public List<Alat> cari(String kataKunci, String jenis) throws SQLException {
        String sql = "SELECT kode, jenis, nama, stok FROM alat "
                + "WHERE (kode LIKE ? OR nama LIKE ?) AND (? = '' OR jenis = ?) ORDER BY kode";
        try (Connection koneksi = Koneksi.buka();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, "%" + kataKunci + "%");
            ps.setString(2, "%" + kataKunci + "%");
            ps.setString(3, jenis);
            ps.setString(4, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                List<Alat> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(ModelFactory.buatAlat(rs.getString("jenis"), rs.getString("kode"),
                            rs.getString("nama"), rs.getInt("stok")));
                }
                return hasil;
            }
        }
    }
}
