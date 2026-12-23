package siplab.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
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
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import siplab.model.Laporan;

/** Menulis Laporan (L1 maupun L2) ke file PDF dengan OpenPDF. */
public final class PdfExporter {
    private static final Font JUDUL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
    private static final Font BIASA = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private static final Font TEBAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

    private PdfExporter() {
    }

    public static void ekspor(Laporan laporan, File tujuan) throws IOException {
        Document dokumen = new Document(PageSize.A4, 40, 40, 40, 40);
        try (FileOutputStream out = new FileOutputStream(tujuan)) {
            PdfWriter.getInstance(dokumen, out);
            dokumen.open();
            dokumen.add(new Paragraph(laporan.getJudul(), JUDUL));
            for (String info : laporan.getInfo()) {
                dokumen.add(new Paragraph(info, BIASA));
            }
            dokumen.add(buatTabel(laporan));
            for (String ringkasan : laporan.getRingkasan()) {
                Paragraph paragraf = new Paragraph(ringkasan, TEBAL);
                paragraf.setAlignment(Element.ALIGN_RIGHT);
                dokumen.add(paragraf);
            }
            dokumen.close(); // harus SEBELUM stream ditutup try-with-resources
        } catch (DocumentException | IOException e) {
            tujuan.delete(); // jangan tinggalkan PDF setengah jadi
            throw new IOException("Gagal membuat PDF: " + e.getMessage(), e);
        }
    }

    private static PdfPTable buatTabel(Laporan laporan) throws DocumentException {
        PdfPTable tabel = new PdfPTable(laporan.getKolom().length);
        tabel.setWidthPercentage(100);
        tabel.setWidths(lebarKolom(laporan));
        tabel.setSpacingBefore(12);
        tabel.setSpacingAfter(8);
        tabel.setHeaderRows(1);
        for (String kolom : laporan.getKolom()) {
            PdfPCell sel = new PdfPCell(new Phrase(kolom, TEBAL));
            sel.setBackgroundColor(new Color(221, 232, 245));
            sel.setPadding(5);
            tabel.addCell(sel);
        }
        for (Object[] baris : laporan.getBaris()) {
            for (Object nilai : baris) {
                PdfPCell sel = new PdfPCell(new Phrase(String.valueOf(nilai), BIASA));
                sel.setPadding(5);
                tabel.addCell(sel);
            }
        }
        return tabel;
    }

    /** Lebar kolom sebanding dengan teks terpanjangnya, supaya kata tidak terpotong. */
    private static float[] lebarKolom(Laporan laporan) {
        float[] lebar = new float[laporan.getKolom().length];
        for (int k = 0; k < lebar.length; k++) {
            lebar[k] = laporan.getKolom()[k].length() + 3;
            for (Object[] baris : laporan.getBaris()) {
                lebar[k] = Math.max(lebar[k], String.valueOf(baris[k]).length() + 3);
            }
        }
        return lebar;
    }
}
