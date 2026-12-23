package siplab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import siplab.model.Anggota;
import siplab.model.DetailPeminjaman;
import siplab.model.ModelFactory;
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.model.StatusPeminjaman;
import siplab.util.AturanBisnisException;
import siplab.util.Koneksi;

public class PeminjamanDao {

    /** Header, semua detail, dan pengurangan stok berhasil bersama atau batal bersama. */
    public void simpan(Peminjaman peminjaman) throws SQLException {
        try (Connection koneksi = Koneksi.buka()) {
            koneksi.setAutoCommit(false);
            try {
                peminjaman.setNo(buatNomor(koneksi, peminjaman.getTanggal()));
                simpanHeader(koneksi, peminjaman);
                for (DetailPeminjaman detail : peminjaman.getDaftarDetail()) {
                    kurangiStok(koneksi, detail);
                    simpanDetail(koneksi, peminjaman.getNo(), detail);
                }
                koneksi.commit();
            } catch (SQLException | RuntimeException e) {
                koneksi.rollback();
                throw e;
            }
        }
    }

    /** Status header, tanggal kembali + denda tiap detail, dan stok diperbarui dalam satu transaksi. */
    public void simpanPengembalian(Peminjaman peminjaman) throws SQLException {
        try (Connection koneksi = Koneksi.buka()) {
            koneksi.setAutoCommit(false);
            try {
                ubahStatusKembali(koneksi, peminjaman);
                for (DetailPeminjaman detail : peminjaman.getDaftarDetail()) {
                    ubahDetailKembali(koneksi, peminjaman.getNo(), detail);
                    tambahStok(koneksi, detail);
                }
                koneksi.commit();
            } catch (SQLException | RuntimeException e) {
                koneksi.rollback();
                throw e;
            }
        }
    }

    /** Format nomor: PJ-yyyyMMdd-urut, misalnya PJ-20261223-001. */
    private String buatNomor(Connection koneksi, LocalDate tanggal) throws SQLException {
        String awalan = "PJ-" + tanggal.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        String sql = "SELECT MAX(no) FROM peminjaman WHERE no LIKE ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                String terakhir = rs.getString(1);
                int urut = terakhir == null ? 1 : Integer.parseInt(terakhir.substring(awalan.length())) + 1;
                return awalan + String.format("%03d", urut);
            }
        }
    }

    private void simpanHeader(Connection koneksi, Peminjaman p) throws SQLException {
        String sql = "INSERT INTO peminjaman (no, tanggal, jatuh_tempo, id_anggota, id_petugas, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, p.getNo());
            ps.setObject(2, p.getTanggal());
            ps.setObject(3, p.getJatuhTempo());
            ps.setString(4, p.getAnggota().getId());
            ps.setInt(5, p.getPetugas().getId());
            ps.setString(6, p.getStatus().name());
            ps.executeUpdate();
        }
    }

    private void simpanDetail(Connection koneksi, String no, DetailPeminjaman detail) throws SQLException {
        String sql = "INSERT INTO detail_peminjaman (no_peminjaman, kode_alat, jumlah) VALUES (?, ?, ?)";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, no);
            ps.setString(2, detail.getAlat().getKode());
            ps.setInt(3, detail.getJumlah());
            ps.executeUpdate();
        }
    }

    /** Syarat `stok >= ?` membuat UPDATE tidak mengenai baris apa pun bila stok kurang. */
    private void kurangiStok(Connection koneksi, DetailPeminjaman detail) throws SQLException {
        String sql = "UPDATE alat SET stok = stok - ? WHERE kode = ? AND stok >= ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, detail.getJumlah());
            ps.setString(2, detail.getAlat().getKode());
            ps.setInt(3, detail.getJumlah());
            if (ps.executeUpdate() == 0) {
                throw new AturanBisnisException("Stok " + detail.getAlat().getNama() + " tidak cukup.");
            }
        }
    }

    private void tambahStok(Connection koneksi, DetailPeminjaman detail) throws SQLException {
        String sql = "UPDATE alat SET stok = stok + ? WHERE kode = ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, detail.getJumlah());
            ps.setString(2, detail.getAlat().getKode());
            ps.executeUpdate();
        }
    }

    /** Syarat status DIPINJAM mencegah satu transaksi dikembalikan dua kali. */
    private void ubahStatusKembali(Connection koneksi, Peminjaman p) throws SQLException {
        String sql = "UPDATE peminjaman SET status = ? WHERE no = ? AND status = ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, StatusPeminjaman.KEMBALI.name());
            ps.setString(2, p.getNo());
            ps.setString(3, StatusPeminjaman.DIPINJAM.name());
            if (ps.executeUpdate() == 0) {
                throw new AturanBisnisException("Peminjaman " + p.getNo() + " sudah dikembalikan.");
            }
        }
    }

    private void ubahDetailKembali(Connection koneksi, String no, DetailPeminjaman detail) throws SQLException {
        String sql = "UPDATE detail_peminjaman SET tgl_kembali = ?, denda = ? "
                + "WHERE no_peminjaman = ? AND kode_alat = ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setObject(1, detail.getTglKembali());
            ps.setInt(2, detail.getDenda());
            ps.setString(3, no);
            ps.setString(4, detail.getAlat().getKode());
            ps.executeUpdate();
        }
    }

    /** Jumlah unit yang masih dibawa anggota dari semua transaksi yang belum kembali. */
    public int hitungUnitDipinjam(String idAnggota) throws SQLException {
        String sql = "SELECT COALESCE(SUM(d.jumlah), 0) FROM peminjaman p "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no "
                + "WHERE p.id_anggota = ? AND p.status = ?";
        try (Connection koneksi = Koneksi.buka();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, idAnggota);
            ps.setString(2, StatusPeminjaman.DIPINJAM.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Daftar transaksi beserta detailnya, dicari dari nomor atau nama anggota, terbaru di atas. */
    public List<Peminjaman> cari(String kataKunci) throws SQLException {
        String sql = "SELECT p.no, p.tanggal, p.jatuh_tempo, p.status, "
                + "a.id, a.jenis, a.nama, a.no_hp, a.nomor_induk, a.prodi_unit, "
                + "t.id AS petugas_id, t.username, t.password, t.nama AS petugas_nama "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN petugas t ON t.id = p.id_petugas "
                + "WHERE p.no LIKE ? OR a.nama LIKE ? "
                + "ORDER BY p.tanggal DESC, p.no DESC";
        try (Connection koneksi = Koneksi.buka();
             PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, "%" + kataKunci + "%");
            ps.setString(2, "%" + kataKunci + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<Peminjaman> hasil = new ArrayList<>();
                while (rs.next()) {
                    Peminjaman peminjaman = bacaHeader(rs);
                    muatDetail(koneksi, peminjaman);
                    hasil.add(peminjaman);
                }
                return hasil;
            }
        }
    }

    private Peminjaman bacaHeader(ResultSet rs) throws SQLException {
        Anggota anggota = ModelFactory.buatAnggota(rs.getString("jenis"), rs.getString("id"),
                rs.getString("nama"), rs.getString("no_hp"),
                rs.getString("nomor_induk"), rs.getString("prodi_unit"));
        Petugas petugas = new Petugas(rs.getInt("petugas_id"), rs.getString("username"),
                rs.getString("password"), rs.getString("petugas_nama"));
        return new Peminjaman(rs.getString("no"), rs.getObject("tanggal", LocalDate.class),
                rs.getObject("jatuh_tempo", LocalDate.class), anggota, petugas,
                StatusPeminjaman.valueOf(rs.getString("status")));
    }

    private void muatDetail(Connection koneksi, Peminjaman peminjaman) throws SQLException {
        String sql = "SELECT a.jenis, a.kode, a.nama, a.stok, d.jumlah, d.tgl_kembali, d.denda "
                + "FROM detail_peminjaman d JOIN alat a ON a.kode = d.kode_alat "
                + "WHERE d.no_peminjaman = ? ORDER BY d.id";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, peminjaman.getNo());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    peminjaman.tambahDetail(new DetailPeminjaman(
                            ModelFactory.buatAlat(rs.getString("jenis"), rs.getString("kode"),
                                    rs.getString("nama"), rs.getInt("stok")),
                            rs.getInt("jumlah"), rs.getObject("tgl_kembali", LocalDate.class),
                            rs.getInt("denda")));
                }
            }
        }
    }
}
