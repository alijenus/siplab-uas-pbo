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
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.model.StatusPinjam;
import siplab.util.Koneksi;
import siplab.util.ModelFactory;

public class PeminjamanDao {
    private static final String SELECT_HEADER = "SELECT p.no_peminjaman, p.tanggal, p.status, "
            + "a.id, a.jenis, a.nama, a.no_hp, a.nomor_induk, a.prodi_unit, "
            + "pt.id AS petugas_id, pt.username, pt.password, pt.nama AS petugas_nama "
            + "FROM peminjaman p "
            + "JOIN anggota a ON a.id = p.id_anggota "
            + "JOIN petugas pt ON pt.id = p.id_petugas ";

    /** Header, semua detail, dan pengurangan stok berhasil bersama atau batal bersama. */
    public void simpan(Peminjaman p) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);                                      // 1. mulai transaksi
            try {
                p.setNo(buatNomor(c, p.getTanggal()));
                insertHeader(c, p);                                      // 2. header peminjaman
                for (DetailPeminjaman d : p.getDetail()) {
                    insertDetail(c, p.getNo(), d);                       // 3. tiap detail
                    ubahStok(c, d.getAlat().getKode(), -d.getJumlah());  // 4. kurangi stok
                }
                c.commit();                                              // 5. semua berhasil -> commit
            } catch (SQLException | RuntimeException e) {
                c.rollback();                                            // gagal -> batalkan semua
                p.setNo(null);
                throw e;
            }
        }
    }

    /** Update detail, tambah stok, dan ubah status header dalam satu transaksi. */
    public void simpanPengembalian(Peminjaman p) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                updateStatusKembali(c, p);
                for (DetailPeminjaman d : p.getDetail()) {
                    updateDetailKembali(c, d);
                    ubahStok(c, d.getAlat().getKode(), d.getJumlah());
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Format nomor: PJ-yyyyMMdd-urut, misalnya PJ-20261218-001. */
    private String buatNomor(Connection c, LocalDate tanggal) throws SQLException {
        String awalan = "PJ-" + tanggal.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        String sql = "SELECT MAX(no_peminjaman) FROM peminjaman WHERE no_peminjaman LIKE ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                String terakhir = rs.getString(1);
                int urut = terakhir == null ? 1 : Integer.parseInt(terakhir.substring(awalan.length())) + 1;
                return awalan + String.format("%03d", urut);
            }
        }
    }

    private void insertHeader(Connection c, Peminjaman p) throws SQLException {
        String sql = "INSERT INTO peminjaman (no_peminjaman, tanggal, id_anggota, id_petugas, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNo());
            ps.setObject(2, p.getTanggal());
            ps.setString(3, p.getAnggota().getId());
            ps.setInt(4, p.getPetugas().getId());
            ps.setString(5, p.getStatus().name());
            ps.executeUpdate();
        }
    }

    private void insertDetail(Connection c, String no, DetailPeminjaman d) throws SQLException {
        String sql = "INSERT INTO detail_peminjaman (no_peminjaman, kode_alat, jumlah) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            ps.setString(2, d.getAlat().getKode());
            ps.setInt(3, d.getJumlah());
            ps.executeUpdate();
        }
    }

    /** Selisih negatif = dipinjam, positif = kembali. Syarat WHERE mencegah stok menjadi minus. */
    private void ubahStok(Connection c, String kodeAlat, int selisih) throws SQLException {
        String sql = "UPDATE alat SET stok = stok + ? WHERE kode = ? AND stok + ? >= 0";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, selisih);
            ps.setString(2, kodeAlat);
            ps.setInt(3, selisih);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Stok alat " + kodeAlat + " tidak cukup atau alat tidak ditemukan.");
            }
        }
    }

    /** Syarat status DIPINJAM mencegah satu transaksi dikembalikan dua kali. */
    private void updateStatusKembali(Connection c, Peminjaman p) throws SQLException {
        String sql = "UPDATE peminjaman SET status = ? WHERE no_peminjaman = ? AND status = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, StatusPinjam.KEMBALI.name());
            ps.setString(2, p.getNo());
            ps.setString(3, StatusPinjam.DIPINJAM.name());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Transaksi " + p.getNo() + " sudah dikembalikan.");
            }
        }
    }

    private void updateDetailKembali(Connection c, DetailPeminjaman d) throws SQLException {
        String sql = "UPDATE detail_peminjaman SET tgl_kembali = ?, denda = ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, d.getTglKembali());
            ps.setLong(2, d.getDenda());
            ps.setInt(3, d.getId());
            ps.executeUpdate();
        }
    }

    /** Jumlah unit yang masih dibawa anggota dari semua transaksi yang belum kembali. */
    public int hitungUnitDipinjam(String idAnggota) throws SQLException {
        String sql = "SELECT COALESCE(SUM(d.jumlah), 0) FROM peminjaman p "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no_peminjaman "
                + "WHERE p.id_anggota = ? AND p.status = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idAnggota);
            ps.setString(2, StatusPinjam.DIPINJAM.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Semua transaksi beserta detailnya, terbaru di atas. */
    public List<Peminjaman> cariSemua() throws SQLException {
        String sql = SELECT_HEADER + "ORDER BY p.tanggal DESC, p.no_peminjaman DESC";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Peminjaman> hasil = new ArrayList<>();
            while (rs.next()) {
                hasil.add(bacaBaris(c, rs));
            }
            return hasil;
        }
    }

    /** Mengembalikan null bila nomor tidak ditemukan. */
    public Peminjaman cariByNo(String no) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_HEADER + "WHERE p.no_peminjaman = ?")) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? bacaBaris(c, rs) : null;
            }
        }
    }

    private Peminjaman bacaBaris(Connection c, ResultSet rs) throws SQLException {
        Anggota anggota = ModelFactory.buatAnggota(rs.getString("jenis"), rs.getString("id"),
                rs.getString("nama"), rs.getString("no_hp"),
                rs.getString("nomor_induk"), rs.getString("prodi_unit"));
        Petugas petugas = new Petugas(rs.getInt("petugas_id"), rs.getString("username"),
                rs.getString("password"), rs.getString("petugas_nama"));
        Peminjaman p = new Peminjaman(rs.getString("no_peminjaman"), rs.getObject("tanggal", LocalDate.class),
                anggota, petugas, StatusPinjam.valueOf(rs.getString("status")));
        muatDetail(c, p);
        return p;
    }

    private void muatDetail(Connection c, Peminjaman p) throws SQLException {
        String sql = "SELECT d.id, a.jenis, a.kode, a.nama, a.stok, d.jumlah, d.tgl_kembali, d.denda "
                + "FROM detail_peminjaman d JOIN alat a ON a.kode = d.kode_alat "
                + "WHERE d.no_peminjaman = ? ORDER BY d.id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNo());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    p.tambahDetail(new DetailPeminjaman(rs.getInt("id"),
                            ModelFactory.buatAlat(rs.getString("jenis"), rs.getString("kode"),
                                    rs.getString("nama"), rs.getInt("stok")),
                            rs.getInt("jumlah"), rs.getObject("tgl_kembali", LocalDate.class),
                            rs.getLong("denda")));
                }
            }
        }
    }
}
