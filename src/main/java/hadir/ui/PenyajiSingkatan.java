package hadir.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

import hadir.model.Kehadiran;
import hadir.model.StatusKehadiran;

/**
 * Sel status di tabel rekap: kotak kecil berisi singkatan H, T, I, S, atau A dengan warna statusnya.
 * Tanpa catatan berarti Alpa, kecuali di pertemuan yang presensinya masih berjalan.
 */
public class PenyajiSingkatan extends JComponent implements TableCellRenderer {

    private final ModelTabelRekap model;
    private String singkatan;
    private Color[] warna;
    private boolean terpilih;

    public PenyajiSingkatan(ModelTabelRekap model) {
        this.model = model;
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih, boolean fokus, int baris, int kolom) {
        Kehadiran kehadiran = (Kehadiran) nilai;
        terpilih = dipilih;
        if (kehadiran == null && model.isPertemuanAktif(tabel.convertColumnIndexToModel(kolom))) {
            singkatan = "–";
            warna = LabelStatus.warna(null);
        } else {
            StatusKehadiran status = kehadiran == null ? StatusKehadiran.ALPA : kehadiran.getStatus();
            singkatan = status.getSingkatan();
            warna = LabelStatus.warna(status);
        }
        setToolTipText(kehadiran == null ? "Belum ada catatan" : kehadiran.getStatus().getLabel());
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.haluskan(g2);
        g2.setColor(terpilih ? Tema.BIRU_MUDA : Tema.PERMUKAAN);
        g2.fillRect(0, 0, getWidth(), getHeight());
        int x = (getWidth() - 28) / 2;
        int y = (getHeight() - 28) / 2;
        g2.setColor(warna[1]);
        g2.fillRoundRect(x, y, 28, 28, 9, 9);
        g2.setFont(Tema.huruf(true, 14));
        g2.setColor(warna[0]);
        int lebar = g2.getFontMetrics().stringWidth(singkatan);
        g2.drawString(singkatan, x + (28 - lebar) / 2, y + 19);
        g2.dispose();
    }
}
