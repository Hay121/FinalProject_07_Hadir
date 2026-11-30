package hadir.ui;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Penyusun formulir dua kolom: label di kiri, isian di kanan, keterangan kecil di bawah isian.
 */
public class TataFormulir extends JPanel {

    private int baris;

    public TataFormulir() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    public void tambah(String label, JComponent isian, String keterangan) {
        GridBagConstraints posisi = new GridBagConstraints();
        posisi.gridy = baris++;
        posisi.anchor = GridBagConstraints.FIRST_LINE_START;
        posisi.insets = new Insets(8, 0, 4, 16);
        JLabel teks = new JLabel(label);
        teks.setFont(Tema.huruf(true, 14));
        add(teks, posisi);
        posisi.gridx = 1;
        posisi.weightx = 1;
        posisi.fill = GridBagConstraints.HORIZONTAL;
        posisi.insets = new Insets(4, 0, 4, 0);
        add(isian, posisi);
        if (keterangan != null) {
            posisi.gridy = baris++;
            posisi.insets = new Insets(0, 0, 8, 0);
            add(Tema.labelRedup(keterangan), posisi);
        }
    }
}
