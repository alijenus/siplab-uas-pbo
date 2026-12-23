package siplab.util;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.model.RekapAnggota;

/** Menyusun laporan L1 dan L2 menjadi PDF (byte[]), belum ditampilkan maupun disimpan. */
public final class LaporanPdf {
    private static final Font JUDUL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
    private static final Font BIASA = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font TEBAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

    private LaporanPdf() {
    }

    /** L1: bukti satu transaksi (header + detail). */
    public static byte[] buktiPeminjaman(Peminjaman p) {
        PdfPTable header = new PdfPTable(new float[] {1, 3});
        header.setWidthPercentage(100);
        header.setSpacingAfter(12);
        tambahInfo(header, "No. Peminjaman", p.getNo());
        tambahInfo(header, "Tanggal Pinjam", Format.tanggal(p.getTanggal()));
        tambahInfo(header, "Jatuh Tempo", Format.tanggal(p.getJatuhTempo()));
        tambahInfo(header, "Peminjam", p.getAnggota().getNama() + " (" + p.getAnggota().getJenis() + ")");
        tambahInfo(header, "NIM / NIDN", p.getAnggota().getNomorInduk());
        tambahInfo(header, "Petugas", p.getPetugas().getNama());
        tambahInfo(header, "Status", p.getStatus().name());

        PdfPTable tabel = buatTabel(new float[] {1.2f, 3, 1, 1.6f, 1.6f},
                "Kode", "Nama Alat", "Jumlah", "Tgl Kembali", "Denda");
        for (DetailPeminjaman detail : p.getDaftarDetail()) {
            tambahBaris(tabel, detail.getAlat().getKode(), detail.getAlat().getNama(), detail.getJumlah(),
                    Format.tanggal(detail.getTglKembali()), Format.rupiah(detail.getDenda()));
        }
        Paragraph total = new Paragraph("Total denda: " + Format.rupiah(p.getTotalDenda()), TEBAL);
        total.setAlignment(Element.ALIGN_RIGHT);
        return buatDokumen("BUKTI PEMINJAMAN ALAT", header, tabel, total, tandaTangan(p));
    }

    /** L2: rekap per anggota pada satu periode. */
    public static byte[] rekapPeriode(LocalDate awal, LocalDate akhir, List<RekapAnggota> daftar) {
        Paragraph periode = new Paragraph(
                "Periode " + Format.tanggal(awal) + " s.d. " + Format.tanggal(akhir), BIASA);
        periode.setAlignment(Element.ALIGN_CENTER);
        periode.setSpacingAfter(12);

        PdfPTable tabel = buatTabel(new float[] {1, 3, 1.6f, 1.4f, 1.2f, 1.7f},
                "ID", "Nama Anggota", "Jenis", "Transaksi", "Unit", "Total Denda");
        int transaksi = 0;
        int unit = 0;
        int denda = 0;
        for (RekapAnggota r : daftar) {
            tambahBaris(tabel, r.idAnggota(), r.nama(), r.jenis(), r.jumlahTransaksi(),
                    r.jumlahUnit(), Format.rupiah(r.totalDenda()));
            transaksi += r.jumlahTransaksi();
            unit += r.jumlahUnit();
            denda += r.totalDenda();
        }
        tambahBaris(tabel, "", "TOTAL", "", transaksi, unit, Format.rupiah(denda));
        return buatDokumen("REKAP PEMINJAMAN PER ANGGOTA", periode, tabel);
    }

    private static byte[] buatDokumen(String judul, Element... isi) {
        ByteArrayOutputStream keluaran = new ByteArrayOutputStream();
        try (Document dokumen = new Document(PageSize.A4, 40, 40, 40, 40)) {
            PdfWriter.getInstance(dokumen, keluaran);
            dokumen.open();
            dokumen.add(paragrafTengah("LABORATORIUM - UNIVERSITAS MURIA KUDUS", BIASA, 2));
            dokumen.add(paragrafTengah(judul, JUDUL, 10));
            for (Element elemen : isi) {
                dokumen.add(elemen);
            }
            dokumen.add(new Paragraph("Dicetak: " + Format.tanggal(LocalDate.now()), BIASA));
        }
        return keluaran.toByteArray();
    }

    private static Paragraph paragrafTengah(String teks, Font font, float jarakBawah) {
        Paragraph paragraf = new Paragraph(teks, font);
        paragraf.setAlignment(Element.ALIGN_CENTER);
        paragraf.setSpacingAfter(jarakBawah);
        return paragraf;
    }

    private static void tambahInfo(PdfPTable tabel, String label, String nilai) {
        for (Phrase isi : List.of(new Phrase(label, BIASA), new Phrase(": " + nilai, BIASA))) {
            PdfPCell sel = new PdfPCell(isi);
            sel.setBorder(PdfPCell.NO_BORDER);
            tabel.addCell(sel);
        }
    }

    private static PdfPTable buatTabel(float[] lebarKolom, String... judulKolom) {
        PdfPTable tabel = new PdfPTable(lebarKolom);
        tabel.setWidthPercentage(100);
        tabel.setHeaderRows(1);
        for (String judul : judulKolom) {
            PdfPCell sel = new PdfPCell(new Phrase(judul, TEBAL));
            sel.setBackgroundColor(new Color(221, 232, 245));
            sel.setPadding(5);
            tabel.addCell(sel);
        }
        return tabel;
    }

    private static void tambahBaris(PdfPTable tabel, Object... nilai) {
        for (Object isi : nilai) {
            PdfPCell sel = new PdfPCell(new Phrase(String.valueOf(isi), BIASA));
            sel.setPadding(5);
            tabel.addCell(sel);
        }
    }

    private static PdfPTable tandaTangan(Peminjaman p) {
        PdfPTable tabel = new PdfPTable(2);
        tabel.setWidthPercentage(100);
        tabel.setSpacingBefore(30);
        tabel.setSpacingAfter(20);
        for (String teks : List.of("Peminjam\n\n\n\n" + p.getAnggota().getNama(),
                "Petugas\n\n\n\n" + p.getPetugas().getNama())) {
            PdfPCell sel = new PdfPCell(new Phrase(teks, BIASA));
            sel.setBorder(PdfPCell.NO_BORDER);
            sel.setHorizontalAlignment(Element.ALIGN_CENTER);
            tabel.addCell(sel);
        }
        return tabel;
    }
}
