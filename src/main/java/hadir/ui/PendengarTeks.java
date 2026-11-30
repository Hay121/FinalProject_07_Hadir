package hadir.ui;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Menjalankan satu aksi setiap kali isi kolom teks berubah, apa pun jenis perubahannya.
 */
public class PendengarTeks implements DocumentListener {

    private final Runnable aksi;

    public PendengarTeks(Runnable aksi) {
        this.aksi = aksi;
    }

    @Override
    public void insertUpdate(DocumentEvent e) {
        aksi.run();
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        aksi.run();
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
        aksi.run();
    }
}
