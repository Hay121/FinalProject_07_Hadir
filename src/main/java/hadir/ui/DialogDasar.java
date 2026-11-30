package hadir.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Induk semua dialog: judul, isi, tombol Batal dan tombol utama di kanan bawah. Esc membatalkan,
 * Enter menjalankan tombol utama. Turunan cukup menyusun isi dan mengisi simpan().
 */
public abstract class DialogDasar extends JDialog {

    private boolean disimpan;
    private final JLabel galat = new JLabel(" ");

    protected DialogDasar(Window induk, String judul) {
        super(induk, judul, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    protected void susun(JComponent isi, String teksTombolUtama) {
        JButton tombolUtama = new JButton(teksTombolUtama);
        Tema.jadikanTombolUtama(tombolUtama);
        tombolUtama.addActionListener(e -> cobaSimpan());
        JPanel akar = new JPanel(new BorderLayout(0, 8));
        akar.setBackground(Tema.PERMUKAAN);
        akar.setBorder(BorderFactory.createEmptyBorder(24, 24, 20, 24));
        akar.add(isi, BorderLayout.CENTER);
        akar.add(susunBawah(tombolUtama), BorderLayout.SOUTH);
        setContentPane(akar);
        getRootPane().setDefaultButton(tombolUtama);
        akar.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "batal");
        akar.getActionMap().put("batal", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        pack();
        setLocationRelativeTo(getOwner());
    }

    /** Pesan masalah di atas, lalu tombol Batal dan tombol utama di kanan bawah. */
    private JPanel susunBawah(JButton tombolUtama) {
        JButton tombolBatal = new JButton("Batal");
        tombolBatal.addActionListener(e -> dispose());
        galat.setForeground(Tema.MERAH);
        galat.setFont(Tema.huruf(false, 13));
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(tombolBatal);
        tombol.add(tombolUtama);
        JPanel bawah = new JPanel(new BorderLayout(0, 12));
        bawah.setOpaque(false);
        bawah.add(galat, BorderLayout.NORTH);
        bawah.add(tombol, BorderLayout.SOUTH);
        return bawah;
    }

    private void cobaSimpan() {
        String masalah = simpan();
        if (masalah == null) {
            disimpan = true;
            dispose();
        } else {
            galat.setText(masalah);
        }
    }

    /** @return null jika berhasil, atau kalimat masalah yang ditampilkan merah di atas tombol */
    protected abstract String simpan();

    public boolean tampilkan() {
        setVisible(true);
        return disimpan;
    }
}
