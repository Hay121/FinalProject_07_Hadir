package hadir.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Panel putih bersudut bulat dengan garis tepi tipis, wadah setiap kelompok isi di layar.
 * Garis tepi (bukan bayangan) dipakai supaya batasnya tetap tegas di proyektor yang pudar.
 */
public class Kartu extends JPanel {

    private static final int SUDUT = 18;

    public Kartu(LayoutManager tataLetak, int jarakDalam) {
        super(tataLetak);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(jarakDalam, jarakDalam, jarakDalam, jarakDalam));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.haluskan(g2);
        g2.setColor(Tema.PERMUKAAN);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, SUDUT, SUDUT);
        g2.setColor(Tema.GARIS);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, SUDUT, SUDUT);
        g2.dispose();
    }
}
