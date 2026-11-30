package hadir.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

/**
 * Dialog kecil yang tampil selama pekerjaan latar berjalan, misalnya membuka jalur internet.
 * Menampilkan kabar terbaru dan tombol Batal; menutup jendelanya juga berarti membatalkan.
 */
public class DialogMenunggu extends JDialog {

    private final JLabel kabar = new JLabel(" ");

    public DialogMenunggu(Window induk, String judul, Runnable aksiBatal) {
        super(induk, judul, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        JProgressBar batang = new JProgressBar();
        batang.setIndeterminate(true);
        JButton tombolBatal = new JButton("Batal");
        tombolBatal.addActionListener(e -> aksiBatal.run());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                aksiBatal.run();
            }
        });
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bawah.setOpaque(false);
        bawah.add(tombolBatal);
        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBackground(Tema.PERMUKAAN);
        isi.setBorder(BorderFactory.createEmptyBorder(24, 24, 20, 24));
        isi.setPreferredSize(new Dimension(460, 150));
        isi.add(kabar, BorderLayout.NORTH);
        isi.add(batang, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);
        pack();
        setLocationRelativeTo(induk);
    }

    public void setKabar(String teks) {
        kabar.setText(teks);
    }
}
