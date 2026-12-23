package siplab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import siplab.model.Petugas;
import siplab.util.Koneksi;

public class PetugasDao {

    /** Mengembalikan petugas bila username dan password cocok, atau null bila tidak. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password, nama FROM petugas "
                + "WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection koneksi = Koneksi.buka();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Petugas(rs.getInt("id"), rs.getString("username"),
                        rs.getString("password"), rs.getString("nama"));
            }
        }
    }
}
