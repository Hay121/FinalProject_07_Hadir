package hadir.ui;

import java.awt.Dimension;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

import com.formdev.flatlaf.FlatLightLaf;

/**
 * Warna, huruf, dan pengaturan tampilan. Warnanya meniru spidol papan tulis: biru untuk aksi,
 * hijau untuk hadir, oranye untuk terlambat, merah untuk ditolak. Hurufnya Atkinson Hyperlegible,
 * yang dirancang agar angka dan huruf mirip tetap mudah dibedakan dari jauh.
 */
public final class Tema {

    public static final Color LATAR = new Color(0xF3F5F8);
    public static final Color SAMPING = new Color(0xEAEEF3);
    public static final Color PERMUKAAN = Color.WHITE;
    public static final Color TINTA = new Color(0x172033);
    public static final Color REDUP = new Color(0x5D6678);
    public static final Color GARIS = new Color(0xD6DCE5);
    public static final Color GARIS_HALUS = new Color(0xE8ECF1);
    public static final Color BIRU = new Color(0x2350D8);
    public static final Color BIRU_TEKAN = new Color(0x1A3EAD);
    public static final Color BIRU_MUDA = new Color(0xE6ECFC);
    public static final Color HIJAU = new Color(0x13854E);
    public static final Color HIJAU_MUDA = new Color(0xE2F3E9);
    public static final Color ORANYE = new Color(0xB9650C);
    public static final Color ORANYE_MUDA = new Color(0xFCEEDB);
    public static final Color MERAH = new Color(0xC8372A);
    public static final Color MERAH_MUDA = new Color(0xFBE6E3);

    private static Font hurufBiasa = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    private static Font hurufTebal = new Font(Font.SANS_SERIF, Font.BOLD, 14);

    private Tema() {
    }

    public static void pasang() {
        hurufBiasa = muatHuruf("AtkinsonHyperlegible-Regular.ttf", hurufBiasa);
        hurufTebal = muatHuruf("AtkinsonHyperlegible-Bold.ttf", hurufTebal);
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new FontUIResource(huruf(false, 14)));
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusColor", BIRU);
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("Button.margin", new Insets(7, 14, 7, 14));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", PERMUKAAN);
        UIManager.put("ToolTip.background", TINTA);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        aturTabel();
    }

    private static void aturTabel() {
        UIManager.put("Table.rowHeight", 40);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("Table.gridColor", GARIS_HALUS);
        UIManager.put("Table.selectionBackground", BIRU_MUDA);
        UIManager.put("Table.selectionForeground", TINTA);
        UIManager.put("Table.selectionInactiveBackground", BIRU_MUDA);
        UIManager.put("Table.selectionInactiveForeground", TINTA);
        UIManager.put("TableHeader.background", PERMUKAAN);
        UIManager.put("TableHeader.foreground", REDUP);
        UIManager.put("TableHeader.separatorColor", PERMUKAAN);
        UIManager.put("TableHeader.bottomSeparatorColor", GARIS);
        UIManager.put("TableHeader.height", 38);
        UIManager.put("TableHeader.font", new FontUIResource(huruf(true, 13)));
        UIManager.put("TableHeader.cellMargins", new Insets(2, 14, 2, 8));
        UIManager.put("Table.cellMargins", new Insets(2, 14, 2, 8));
    }

    /** Huruf dibawa di dalam aplikasi; jika gagal dimuat, dipakai huruf bawaan Java tanpa menghentikan aplikasi. */
    private static Font muatHuruf(String nama, Font cadangan) {
        try (InputStream masukan = Tema.class.getResourceAsStream("/hadir/font/" + nama)) {
            if (masukan == null) {
                return cadangan;
            }
            Font huruf = Font.createFont(Font.TRUETYPE_FONT, masukan);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(huruf);
            return huruf;
        } catch (IOException | FontFormatException e) {
            return cadangan;
        }
    }

    public static Font huruf(boolean tebal, float ukuran) {
        return (tebal ? hurufTebal : hurufBiasa).deriveFont(ukuran);
    }

    public static JLabel judul(String teks, float ukuran) {
        JLabel label = new JLabel(teks);
        label.setFont(huruf(true, ukuran));
        label.setForeground(TINTA);
        return label;
    }

    public static JLabel labelRedup(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(huruf(false, 13));
        label.setForeground(REDUP);
        return label;
    }

    public static void jadikanTombolUtama(JButton tombol) {
        tombol.setFont(huruf(true, 14));
        // tombol bawaan dialog (yang dijalankan Enter) punya warna sendiri di FlatLaf, jadi disamakan juga
        tombol.putClientProperty("FlatLaf.style", "background: #2350D8; foreground: #FFFFFF; hoverBackground: #1E46C2;"
                + " pressedBackground: #1A3EAD; focusedBackground: #2350D8; borderWidth: 0; focusWidth: 0;"
                + " default.background: #2350D8; default.foreground: #FFFFFF; default.hoverBackground: #1E46C2;"
                + " default.pressedBackground: #1A3EAD; default.focusedBackground: #2350D8; default.borderWidth: 0");
    }

    public static void jadikanTombolBahaya(JButton tombol) {
        tombol.setFont(huruf(true, 14));
        tombol.putClientProperty("FlatLaf.style", "foreground: #C8372A; borderColor: #E9B4AE; hoverBackground: #FBE6E3");
    }

    /**
     * Menyiapkan mutu gambar untuk komponen yang digambar sendiri. Penghalusan teks mengikuti pengaturan
     * sistem (sub-piksel di Windows), supaya huruf yang digambar setajam huruf komponen bawaan.
     */
    public static void haluskan(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        Object petunjukSistem = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
        if (petunjukSistem instanceof Map) {
            g2.addRenderingHints((Map<?, ?>) petunjukSistem);
        } else {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }
    }

    /** Mencampur dua warna; t = 0 berarti warna a, t = 1 berarti warna b. */
    public static Color campur(Color a, Color b, double t) {
        double s = Math.max(0, Math.min(1, t));
        return new Color((int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * s),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * s),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * s));
    }
}
