package siplab.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak operasi data master. T adalah class model, misalnya Anggota atau Alat. */
public interface Dao<T> {
    void simpan(T data) throws SQLException;

    void ubah(T data) throws SQLException;

    void hapus(String kunci) throws SQLException;

    List<T> cariSemua() throws SQLException;

    /** Mengembalikan null bila tidak ditemukan. */
    T cariById(String kunci) throws SQLException;
}
