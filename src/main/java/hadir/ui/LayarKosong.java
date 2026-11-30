package hadir.ui;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Tampilan saat tabel belum berisi: ikon, judul, satu kalimat langkah berikutnya, dan tombol aksinya.
 */
public class LayarKosong extends JPanel {

    public LayarKosong(Ikon.Bentuk bentuk, String judul, String penjelasan, JButton... tombol) {
        super(new GridBagLayout());
        setBackground(Tema.PERMUKAAN);
        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        JLabel gambar = new JLabel(new Ikon(bentuk, 40, Tema.GARIS));
        JLabel teksJudul = Tema.judul(judul, 18);
        JLabel teksPenjelasan = Tema.labelRedup(penjelasan);
        JPanel barisTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        barisTombol.setOpaque(false);
        for (JButton satu : tombol) {
            barisTombol.add(satu);
        }
        for (Component bagian : new Component[] {gambar, teksJudul, teksPenjelasan, barisTombol}) {
            ((JComponent) bagian).setAlignmentX(CENTER_ALIGNMENT);
        }
        isi.add(gambar);
        isi.add(Box.createVerticalStrut(14));
        isi.add(teksJudul);
        isi.add(Box.createVerticalStrut(6));
        isi.add(teksPenjelasan);
        isi.add(Box.createVerticalStrut(18));
        isi.add(barisTombol);
        add(isi);
    }
}
