package hadir.ui;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

import hadir.model.Kelas;

/**
 * Persentase kehadiran sebagai angka dan batang. Di bawah 75%, keduanya merah sebagai peringatan
 * syarat ikut ujian.
 */
public class PenyajiPersen extends JComponent implements TableCellRenderer {

    private double persen;
    private boolean terpilih;

    @Override
    public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih, boolean fokus, int baris, int kolom) {
        persen = (Double) nilai;
        terpilih = dipilih;
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.haluskan(g2);
        g2.setColor(terpilih ? Tema.BIRU_MUDA : Tema.PERMUKAAN);
        g2.fillRect(0, 0, getWidth(), getHeight());
        boolean kurang = persen < Kelas.BATAS_KEHADIRAN;
        String teks = Math.round(persen * 100) + "%";
        g2.setFont(Tema.huruf(true, 14));
        g2.setColor(kurang ? Tema.MERAH : Tema.TINTA);
        g2.drawString(teks, 14, getHeight() / 2 + 5);
        int xBatang = 62;
        int lebar = Math.max(0, getWidth() - xBatang - 14);
        g2.setColor(Tema.GARIS_HALUS);
        g2.fillRoundRect(xBatang, getHeight() / 2 - 3, lebar, 6, 6, 6);
        g2.setColor(kurang ? Tema.MERAH : Tema.HIJAU);
        g2.fillRoundRect(xBatang, getHeight() / 2 - 3, (int) Math.round(lebar * persen), 6, 6, 6);
        g2.dispose();
    }
}
