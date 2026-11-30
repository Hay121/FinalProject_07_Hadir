package hadir.ui;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

import hadir.model.Kehadiran;
import hadir.model.Mahasiswa;
import hadir.teks.FormatWaktu;

/**
 * Penyaji sel tabel peserta: nama dan NIM bertumpuk, nama dengan lingkaran inisial, label status,
 * atau jam datang. Satu class untuk empat jenis kolom, karena hanya berbeda cara menggambar isinya.
 */
public class PenyajiSel extends JComponent implements TableCellRenderer {

    public enum Jenis { MAHASISWA, NAMA, STATUS, JAM }

    private final Jenis jenis;
    private Object nilai;
    private boolean terpilih;

    public PenyajiSel(Jenis jenis) {
        this.jenis = jenis;
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih, boolean fokus, int baris, int kolom) {
        this.nilai = nilai;
        this.terpilih = dipilih;
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.haluskan(g2);
        g2.setColor(terpilih ? Tema.BIRU_MUDA : Tema.PERMUKAAN);
        g2.fillRect(0, 0, getWidth(), getHeight());
        int tengah = getHeight() / 2;
        if (jenis == Jenis.MAHASISWA) {
            gambarNamaDanNim(g2, (Mahasiswa) nilai, tengah);
        } else if (jenis == Jenis.NAMA) {
            gambarInisialDanNama(g2, (Mahasiswa) nilai, tengah);
        } else if (jenis == Jenis.STATUS) {
            Kehadiran kehadiran = (Kehadiran) nilai;
            LabelStatus.gambar(g2, LabelStatus.teks(kehadiran), kehadiran == null ? null : kehadiran.getStatus(), 14, tengah);
        } else if (nilai != null) {
            g2.setFont(Tema.huruf(false, 14));
            g2.setColor(Tema.REDUP);
            g2.drawString(FormatWaktu.jam(((Kehadiran) nilai).getWaktu()), 14, tengah + 5);
        }
        g2.dispose();
    }

    private static void gambarNamaDanNim(Graphics2D g2, Mahasiswa mahasiswa, int tengah) {
        g2.setFont(Tema.huruf(true, 14));
        g2.setColor(Tema.TINTA);
        g2.drawString(mahasiswa.getNama(), 14, tengah - 2);
        g2.setFont(Tema.huruf(false, 12.5f));
        g2.setColor(Tema.REDUP);
        g2.drawString(mahasiswa.getNim(), 14, tengah + 15);
    }

    /** Lingkaran berisi inisial membuat daftar nama lebih mudah dipindai mata daripada teks saja. */
    private static void gambarInisialDanNama(Graphics2D g2, Mahasiswa mahasiswa, int tengah) {
        g2.setColor(Tema.BIRU_MUDA);
        g2.fillOval(14, tengah - 14, 28, 28);
        g2.setFont(Tema.huruf(true, 11.5f));
        g2.setColor(Tema.BIRU);
        String inisial = mahasiswa.getInisial();
        g2.drawString(inisial, 28 - g2.getFontMetrics().stringWidth(inisial) / 2, tengah + 4);
        g2.setFont(Tema.huruf(true, 14));
        g2.setColor(Tema.TINTA);
        g2.drawString(mahasiswa.getNama(), 54, tengah + 5);
    }
}
