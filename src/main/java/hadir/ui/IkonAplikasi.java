package hadir.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Ikon jendela aplikasi: kotak biru membulat berisi tanda QR putih, digambar dalam beberapa ukuran.
 */
public final class IkonAplikasi {

    private IkonAplikasi() {
    }

    public static List<Image> buat() {
        List<Image> hasil = new ArrayList<>();
        for (int ukuran : new int[] {16, 32, 48, 64, 128}) {
            BufferedImage gambar = new BufferedImage(ukuran, ukuran, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = gambar.createGraphics();
            Tema.haluskan(g2);
            g2.setColor(Tema.BIRU);
            g2.fillRoundRect(0, 0, ukuran, ukuran, ukuran / 3, ukuran / 3);
            int sisi = (int) (ukuran * 0.62);
            new Ikon(Ikon.Bentuk.QR, sisi, Color.WHITE).paintIcon(null, g2, (ukuran - sisi) / 2, (ukuran - sisi) / 2);
            g2.dispose();
            hasil.add(gambar);
        }
        return hasil;
    }
}
