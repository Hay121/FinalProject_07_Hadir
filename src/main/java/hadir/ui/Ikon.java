package hadir.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.Icon;

/**
 * Ikon garis sederhana yang digambar dengan kode di kotak 16 x 16, jadi tetap tajam di semua ukuran
 * dan tidak perlu berkas gambar.
 */
public class Ikon implements Icon {

    public enum Bentuk { TAMBAH, QR, LAYAR, ORANG, TABEL, IMPOR, EKSPOR, SUARA, SUARA_MATI, HAPUS, PENGATURAN, BERHENTI, MAIN, WIFI,
        UBAH, LAINNYA, TEMPEL, FOLDER, SALIN }

    private final Bentuk bentuk;
    private final int ukuran;
    private final Color warna;

    public Ikon(Bentuk bentuk, int ukuran, Color warna) {
        this.bentuk = bentuk;
        this.ukuran = ukuran;
        this.warna = warna;
    }

    @Override
    public void paintIcon(Component komponen, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.haluskan(g2);
        g2.translate(x, y);
        g2.scale(ukuran / 16.0, ukuran / 16.0);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (bentuk == Bentuk.BERHENTI || bentuk == Bentuk.MAIN || bentuk == Bentuk.LAINNYA) {
            g2.fill(bentuk());
        } else {
            g2.draw(bentuk());
        }
        g2.dispose();
    }

    private Shape bentuk() {
        switch (bentuk) {
            case TAMBAH: return garis(8, 3, 8, 13, 3, 8, 13, 8);
            case QR: return qr();
            case LAYAR: return gabung(new RoundRectangle2D.Double(1.5, 2.5, 13, 9, 2, 2), garis(5.5, 14, 10.5, 14, 8, 11.5, 8, 14));
            case ORANG: return gabung(new Ellipse2D.Double(5, 1.8, 6, 6), lengkung(2.5, 14.5, 8, 7.5, 13.5, 14.5));
            case TABEL: return gabung(new RoundRectangle2D.Double(1.5, 2.5, 13, 11, 2, 2), garis(1.5, 6.5, 14.5, 6.5, 6, 6.5, 6, 13.5));
            case IMPOR: return gabung(garis(8, 1.5, 8, 10, 4.5, 6.5, 8, 10), garis(8, 10, 11.5, 6.5, 2, 11.5, 2, 14), garis(2, 14, 14, 14, 14, 14, 14, 11.5));
            case EKSPOR: return gabung(garis(8, 10, 8, 1.5, 4.5, 5, 8, 1.5), garis(8, 1.5, 11.5, 5, 2, 11.5, 2, 14), garis(2, 14, 14, 14, 14, 14, 14, 11.5));
            case SUARA: return gabung(speaker(), lengkung(10.5, 5, 12.5, 8, 10.5, 11));
            case SUARA_MATI: return gabung(speaker(), garis(10.5, 6, 14, 10, 14, 6, 10.5, 10));
            case HAPUS: return gabung(garis(2.5, 4, 13.5, 4, 6, 4, 6.5, 2), garis(6.5, 2, 9.5, 2, 9.5, 2, 10, 4), terbuka(3.8, 4, 4.6, 14, 11.4, 14, 12.2, 4));
            case PENGATURAN: return gabung(garis(1.5, 4, 14.5, 4, 1.5, 8, 14.5, 8), garis(1.5, 12, 14.5, 12, 1.5, 12, 1.5, 12),
                    new Ellipse2D.Double(8.5, 2.2, 3.6, 3.6), new Ellipse2D.Double(3.5, 6.2, 3.6, 3.6), new Ellipse2D.Double(9.5, 10.2, 3.6, 3.6));
            case BERHENTI: return new RoundRectangle2D.Double(3, 3, 10, 10, 2.5, 2.5);
            case MAIN: return terbuka(4, 2.5, 13.5, 8, 4, 13.5, 4, 2.5);
            case WIFI: return gabung(lengkung(1.5, 6.5, 8, 0.5, 14.5, 6.5), lengkung(4, 9.5, 8, 5.5, 12, 9.5), new Ellipse2D.Double(7, 12, 2, 2));
            case UBAH: return gabung(terbuka(2.5, 13.5, 3.2, 10.3, 10.8, 2.7, 13.3, 5.2, 5.7, 12.8, 2.5, 13.5), garis(9.2, 4.3, 11.7, 6.8, 9.2, 4.3, 9.2, 4.3));
            case LAINNYA: return gabung(new Ellipse2D.Double(1.8, 6.6, 2.8, 2.8), new Ellipse2D.Double(6.6, 6.6, 2.8, 2.8), new Ellipse2D.Double(11.4, 6.6, 2.8, 2.8));
            case TEMPEL: return gabung(new RoundRectangle2D.Double(2.5, 3, 11, 11.5, 2, 2), new RoundRectangle2D.Double(5.5, 1.5, 5, 3, 1.5, 1.5), garis(5.5, 8, 10.5, 8, 5.5, 11, 9, 11));
            case FOLDER: return terbuka(1.5, 4, 1.5, 13, 14.5, 13, 14.5, 5.5, 8, 5.5, 6.5, 3.5, 1.5, 3.5, 1.5, 4);
            // bentuk terakhir, SALIN, menjadi cabang default supaya switch selalu mengembalikan nilai
            default: return gabung(new RoundRectangle2D.Double(5.5, 5.5, 9, 9, 2, 2), terbuka(10.5, 3.5, 10.5, 1.5, 1.5, 1.5, 1.5, 10.5, 3.5, 10.5));
        }
    }

    private static Shape qr() {
        Path2D jalur = new Path2D.Double();
        jalur.append(new RoundRectangle2D.Double(1.5, 1.5, 5, 5, 1.5, 1.5), false);
        jalur.append(new RoundRectangle2D.Double(9.5, 1.5, 5, 5, 1.5, 1.5), false);
        jalur.append(new RoundRectangle2D.Double(1.5, 9.5, 5, 5, 1.5, 1.5), false);
        jalur.append(garis(9.5, 9.5, 9.5, 14.5, 12, 9.5, 14.5, 9.5), false);
        jalur.append(garis(12, 12, 14.5, 14.5, 12, 12, 12, 12), false);
        return jalur;
    }

    private static Shape speaker() {
        return terbuka(1.5, 6, 4.5, 6, 8, 2.5, 8, 13.5, 4.5, 10, 1.5, 10, 1.5, 6);
    }

    /** Dua ruas garis: (x1,y1)-(x2,y2) dan (x3,y3)-(x4,y4). */
    private static Shape garis(double x1, double y1, double x2, double y2, double x3, double y3, double x4, double y4) {
        Path2D jalur = new Path2D.Double();
        jalur.moveTo(x1, y1);
        jalur.lineTo(x2, y2);
        jalur.moveTo(x3, y3);
        jalur.lineTo(x4, y4);
        return jalur;
    }

    private static Shape terbuka(double... titik) {
        Path2D jalur = new Path2D.Double();
        jalur.moveTo(titik[0], titik[1]);
        for (int i = 2; i < titik.length; i += 2) {
            jalur.lineTo(titik[i], titik[i + 1]);
        }
        return jalur;
    }

    private static Shape lengkung(double x1, double y1, double cx, double cy, double x2, double y2) {
        Path2D jalur = new Path2D.Double();
        jalur.moveTo(x1, y1);
        jalur.quadTo(cx, cy, x2, y2);
        return jalur;
    }

    private static Shape gabung(Shape... bagian) {
        Path2D jalur = new Path2D.Double();
        for (Shape satu : bagian) {
            jalur.append(satu, false);
        }
        return jalur;
    }

    @Override
    public int getIconWidth() {
        return ukuran;
    }

    @Override
    public int getIconHeight() {
        return ukuran;
    }
}
