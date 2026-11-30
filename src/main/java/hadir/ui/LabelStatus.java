package hadir.ui;

import java.awt.Color;
import java.awt.Graphics2D;

import hadir.model.Kehadiran;
import hadir.model.StatusKehadiran;

/**
 * Warna dan tulisan label status yang sama di semua tabel: hijau hadir, oranye terlambat,
 * biru izin atau sakit, merah alpa, abu-abu belum hadir.
 */
public final class LabelStatus {

    private LabelStatus() {
    }

    /** @return warna tulisan dan warna latar */
    public static Color[] warna(StatusKehadiran status) {
        if (status == null) {
            return new Color[] {Tema.REDUP, new Color(0xEDF0F4)};
        }
        switch (status) {
            case HADIR:
                return new Color[] {Tema.HIJAU, Tema.HIJAU_MUDA};
            case TERLAMBAT:
                return new Color[] {Tema.ORANYE, Tema.ORANYE_MUDA};
            case ALPA:
                return new Color[] {Tema.MERAH, Tema.MERAH_MUDA};
            default:
                return new Color[] {Tema.BIRU, Tema.BIRU_MUDA};
        }
    }

    public static String teks(Kehadiran kehadiran) {
        return kehadiran == null ? "Belum hadir" : kehadiran.getStatus().getLabel();
    }

    /** Menggambar label membulat dengan tepi kiri di x dan garis tengah di y. @return lebar label */
    public static int gambar(Graphics2D g2, String teks, StatusKehadiran status, int x, int tengahY) {
        g2.setFont(Tema.huruf(true, 12.5f));
        int lebar = g2.getFontMetrics().stringWidth(teks) + 20;
        Color[] warna = warna(status);
        g2.setColor(warna[1]);
        g2.fillRoundRect(x, tengahY - 12, lebar, 24, 24, 24);
        g2.setColor(warna[0]);
        g2.drawString(teks, x + 10, tengahY + 5);
        return lebar;
    }
}
