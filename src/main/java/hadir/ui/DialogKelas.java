package hadir.ui;

import java.awt.Window;
import java.util.List;

import javax.swing.JTextField;

import hadir.model.Kelas;

/**
 * Dialog membuat kelas baru atau mengoreksi nama dan kode kelas yang sudah ada.
 * Kode dipakai sebagai nama berkas data, jadi tidak boleh sama dengan kelas lain.
 */
public class DialogKelas extends DialogDasar {

    private final JTextField isianKode = new JTextField(10);
    private final JTextField isianNama = new JTextField(26);
    private final List<Kelas> daftarKelas;
    private final Kelas kelasDiubah;
    private Kelas hasil;

    /** @param kelasDiubah kelas yang dikoreksi, atau null untuk membuat kelas baru */
    public DialogKelas(Window induk, List<Kelas> daftarKelas, Kelas kelasDiubah) {
        super(induk, kelasDiubah == null ? "Kelas baru" : "Ubah kelas");
        this.daftarKelas = daftarKelas;
        this.kelasDiubah = kelasDiubah;
        if (kelasDiubah != null) {
            isianNama.setText(kelasDiubah.getNama());
            isianKode.setText(kelasDiubah.getKode());
        }
        TataFormulir formulir = new TataFormulir();
        formulir.tambah("Nama mata kuliah", isianNama, null);
        formulir.tambah("Kode kelas", isianKode, "Contoh: PBO-A. Huruf, angka, atau tanda hubung.");
        susun(formulir, kelasDiubah == null ? "Buat kelas" : "Simpan");
    }

    @Override
    protected String simpan() {
        String kodeBaru = isianKode.getText().trim().toUpperCase();
        for (Kelas lain : daftarKelas) {
            if (lain != kelasDiubah && lain.getKode().equals(kodeBaru)) {
                return "Kode " + kodeBaru + " sudah dipakai kelas " + lain.getNama() + ".";
            }
        }
        try {
            if (kelasDiubah == null) {
                hasil = new Kelas(kodeBaru, isianNama.getText());
            } else {
                kelasDiubah.ubahIdentitas(kodeBaru, isianNama.getText());
                hasil = kelasDiubah;
            }
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    public Kelas getHasil() {
        return hasil;
    }
}
