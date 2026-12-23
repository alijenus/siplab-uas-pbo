package siplab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siplab.model.Anggota;
import siplab.util.Koneksi;
import siplab.util.ModelFactory;

public class AnggotaDao implements Dao<Anggota> {

    @Override
    public void simpan(Anggota anggota) throws SQLException {
        String sql = "INSERT INTO anggota (jenis, nama, no_hp, nomor_induk, prodi_unit, id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        jalankan(sql, anggota);
    }

    @Override
    public void ubah(Anggota anggota) throws SQLException {
        String sql = "UPDATE anggota SET jenis = ?, nama = ?, no_hp = ?, nomor_induk = ?, prodi_unit = ? "
                + "WHERE id = ?";
        jalankan(sql, anggota);
    }

    /** INSERT dan UPDATE di atas sengaja memakai urutan parameter yang sama. */
    private void jalankan(String sql, Anggota anggota) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, anggota.getJenis());
            ps.setString(2, anggota.getNama());
            ps.setString(3, anggota.getNoHp());
            ps.setString(4, anggota.getNomorInduk());
            ps.setString(5, anggota.getProdiUnit());
            ps.setString(6, anggota.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Anggota dengan kode " + anggota.getId() + " tidak ditemukan.");
            }
        }
    }

    @Override
    public void hapus(String id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM anggota WHERE id = ?")) {
            ps.setString(1, id);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Anggota dengan kode " + id + " tidak ditemukan.");
            }
        }
    }

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        return cari("");
    }

    /** Pencarian di semua jenis anggota. */
    public List<Anggota> cari(String kataKunci) throws SQLException {
        return cari(kataKunci, "");
    }

    /** Overloading: pencarian dibatasi jenis tertentu; jenis kosong berarti semua. */
    public List<Anggota> cari(String kataKunci, String jenis) throws SQLException {
        String sql = "SELECT id, jenis, nama, no_hp, nomor_induk, prodi_unit FROM anggota "
                + "WHERE (id LIKE ? OR nama LIKE ?) AND (? = '' OR jenis = ?) ORDER BY id";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kataKunci + "%");
            ps.setString(2, "%" + kataKunci + "%");
            ps.setString(3, jenis);
            ps.setString(4, jenis);
            try (ResultSet rs = ps.executeQuery()) {
                List<Anggota> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(bacaBaris(rs));
                }
                return hasil;
            }
        }
    }

    @Override
    public Anggota cariById(String id) throws SQLException {
        String sql = "SELECT id, jenis, nama, no_hp, nomor_induk, prodi_unit FROM anggota WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? bacaBaris(rs) : null;
            }
        }
    }

    /** Kolom jenis menentukan subclass yang dibuat. */
    private Anggota bacaBaris(ResultSet rs) throws SQLException {
        return ModelFactory.buatAnggota(rs.getString("jenis"), rs.getString("id"),
                rs.getString("nama"), rs.getString("no_hp"),
                rs.getString("nomor_induk"), rs.getString("prodi_unit"));
    }
}
