package hadir.ui;

import java.awt.Window;

import javax.swing.JTextField;

import hadir.model.Kelas;
import hadir.model.Mahasiswa;

/**
 * Dialog menambah satu mahasiswa, atau mengoreksi NIM dan nama mahasiswa yang sudah ada.
 * Saat NIM dikoreksi, catatan kehadirannya ikut dipindah oleh Kelas.
 */
public class DialogMahasiswa extends DialogDasar {

    private final JTextField isianNim = new JTextField(16);
    private final JTextField isianNama = new JTextField(26);
    private final Kelas kelas;
    private final Mahasiswa mahasiswaDiubah;

    /** @param mahasiswaDiubah mahasiswa yang dikoreksi, atau null untuk menambah */
    public DialogMahasiswa(Window induk, Kelas kelas, Mahasiswa mahasiswaDiubah) {
        super(induk, mahasiswaDiubah == null ? "Tambah mahasiswa" : "Ubah mahasiswa");
        this.kelas = kelas;
        this.mahasiswaDiubah = mahasiswaDiubah;
        if (mahasiswaDiubah != null) {
            isianNim.setText(mahasiswaDiubah.getNim());
            isianNama.setText(mahasiswaDiubah.getNama());
        }
        TataFormulir formulir = new TataFormulir();
        formulir.tambah("NIM", isianNim, null);
        formulir.tambah("Nama", isianNama, null);
        susun(formulir, mahasiswaDiubah == null ? "Tambah" : "Simpan");
    }

    @Override
    protected String simpan() {
        try {
            Mahasiswa baru = new Mahasiswa(isianNim.getText(), isianNama.getText());
            boolean berhasil = mahasiswaDiubah == null ? kelas.tambahMahasiswa(baru) : kelas.gantiMahasiswa(mahasiswaDiubah, baru);
            return berhasil ? null : "NIM " + baru.getNim() + " sudah dipakai mahasiswa lain di kelas ini.";
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }
}
