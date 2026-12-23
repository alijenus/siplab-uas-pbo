package siplab.model;

/** Satu baris hasil laporan rekap per periode (hasil GROUP BY, bukan tabel). */
public record RekapAnggota(String idAnggota, String nama, String jenis,
                           int jumlahTransaksi, int jumlahUnit, int totalDenda) {
}
