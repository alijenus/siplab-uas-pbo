package siplab.model;

/** Pemeriksaan nilai yang dipakai bersama oleh setter semua class model. */
final class Validasi {
    private Validasi() {
    }

    static String wajib(String nilai, String namaKolom, int maksimal) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(namaKolom + " wajib diisi.");
        }
        String bersih = nilai.trim();
        if (bersih.length() > maksimal) {
            throw new IllegalArgumentException(namaKolom + " maksimal " + maksimal + " karakter.");
        }
        return bersih;
    }

    static String angka(String nilai, String namaKolom, int minimal, int maksimal) {
        String bersih = wajib(nilai, namaKolom, maksimal);
        if (!bersih.matches("[0-9]+") || bersih.length() < minimal) {
            throw new IllegalArgumentException(
                    namaKolom + " harus berupa " + minimal + "-" + maksimal + " digit angka.");
        }
        return bersih;
    }
}
