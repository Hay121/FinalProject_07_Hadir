package hadir.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import hadir.galat.DataRusakException;
import hadir.model.Kelas;
import hadir.penyimpanan.HasilImpor;
import hadir.penyimpanan.ImporMahasiswa;

/**
 * Dialog memasukkan banyak mahasiswa sekaligus dengan menempel teks, misalnya dua kolom NIM dan Nama
 * yang disalin dari Excel atau daftar dari grup. Jumlah baris yang dikenali dihitung sambil mengetik.
 */
public class DialogTempelMahasiswa extends DialogDasar {

    private final JTextArea isianTeks = new JTextArea(12, 44);
    private final JLabel hitungan = Tema.labelRedup("Belum ada baris.");
    private final Kelas kelas;
    private HasilImpor hasil;

    public DialogTempelMahasiswa(Window induk, Kelas kelas) {
        super(induk, "Tempel daftar mahasiswa");
        this.kelas = kelas;
        isianTeks.setFont(Tema.huruf(false, 14));
        isianTeks.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        isianTeks.getDocument().addDocumentListener(new PendengarTeks(this::hitungBaris));
        JScrollPane gulir = new JScrollPane(isianTeks);
        gulir.setPreferredSize(new Dimension(520, 280));
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setOpaque(false);
        isi.add(Tema.labelRedup("<html>Satu mahasiswa per baris: NIM, lalu nama. Boleh langsung menempel dua kolom dari Excel.<br>"
                + "Contoh: <b>2305121001 Rina Aprilia Sari</b></html>"), BorderLayout.NORTH);
        isi.add(gulir, BorderLayout.CENTER);
        isi.add(hitungan, BorderLayout.SOUTH);
        susun(isi, "Tambahkan");
    }

    /** Percobaan impor ke kelas bayangan, supaya jumlahnya terlihat tanpa mengubah kelas sungguhan. */
    private void hitungBaris() {
        if (isianTeks.getText().isBlank()) {
            hitungan.setText("Belum ada baris.");
            return;
        }
        try {
            HasilImpor percobaan = ImporMahasiswa.imporTeks(isianTeks.getText(), new Kelas(kelas.getKode(), kelas.getNama()));
            int masalah = percobaan.getDaftarMasalah().size();
            hitungan.setText(percobaan.getJumlahDitambah() + " baris dikenali"
                    + (masalah > 0 ? ", " + masalah + " baris tidak lengkap dan akan dilewati." : "."));
        } catch (DataRusakException e) {
            hitungan.setText("Belum ada baris yang berisi NIM dan nama.");
        }
    }

    @Override
    protected String simpan() {
        try {
            hasil = ImporMahasiswa.imporTeks(isianTeks.getText(), kelas);
            return null;
        } catch (DataRusakException e) {
            return "Belum ada baris yang berisi NIM dan nama.";
        }
    }

    public HasilImpor getHasil() {
        return hasil;
    }
}
