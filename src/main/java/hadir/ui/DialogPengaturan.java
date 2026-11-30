package hadir.ui;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.IOException;
import java.nio.file.Path;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import hadir.penyimpanan.Pengaturan;

/**
 * Dialog pengaturan: lama tampil kode QR, batas terlambat bawaan, port server, bunyi di laptop,
 * dan lokasi folder data beserta tombol untuk membukanya.
 */
public class DialogPengaturan extends DialogDasar {

    private final Pengaturan pengaturan;
    private final JSpinner pilihanLamaKode;
    private final JSpinner pilihanBatas;
    private final JSpinner pilihanPort;
    private final JCheckBox pilihanSuara = new JCheckBox("Bunyikan nada saat presensi tercatat atau ditolak");
    private final JCheckBox pilihanBatasi = new JCheckBox("Hanya terima HP dari jaringan internet yang sama dengan laptop");

    public DialogPengaturan(Window induk, Pengaturan pengaturan, Path folderData, boolean sesiBerjalan) {
        super(induk, "Pengaturan");
        this.pengaturan = pengaturan;
        pilihanLamaKode = new JSpinner(new SpinnerNumberModel(pengaturan.getLamaKodeDetik(), 10, 120, 5));
        pilihanBatas = new JSpinner(new SpinnerNumberModel(pengaturan.getBatasTerlambatMenit(), 0, 180, 5));
        pilihanPort = new JSpinner(new SpinnerNumberModel(pengaturan.getPort(), 1024, 65535, 1));
        pilihanPort.setEditor(new JSpinner.NumberEditor(pilihanPort, "#"));
        pilihanLamaKode.setEnabled(!sesiBerjalan);
        pilihanPort.setEnabled(!sesiBerjalan);
        pilihanSuara.setSelected(pengaturan.isSuaraAktif());
        pilihanSuara.setOpaque(false);
        String terkunci = "Tutup presensi dulu untuk mengubahnya.";
        TataFormulir formulir = new TataFormulir();
        formulir.tambah("Kode QR berganti", denganSatuan(pilihanLamaKode, "detik"),
                sesiBerjalan ? terkunci : "10 sampai 120 detik. Kode lama masih diterima 10 detik setelah berganti.");
        formulir.tambah("Batas terlambat", denganSatuan(pilihanBatas, "menit setelah jam mulai"), "Untuk pertemuan baru.");
        formulir.tambah("Port server", pilihanPort, sesiBerjalan ? terkunci : "Bawaan 8787. Ganti jika dipakai aplikasi lain.");
        formulir.tambah("Bunyi", pilihanSuara, null);
        pilihanBatasi.setSelected(pengaturan.isBatasiJaringan());
        pilihanBatasi.setOpaque(false);
        pilihanBatasi.setEnabled(!sesiBerjalan);
        formulir.tambah("Mode internet", pilihanBatasi, "HP dengan data seluler atau WiFi lain ditolak. Matikan jika kampus memakai banyak jalur internet.");
        formulir.tambah("Folder data", barisFolder(folderData), "Semua kelas dan kehadiran tersimpan otomatis di folder ini.");
        susun(formulir, "Simpan");
    }

    private static JPanel denganSatuan(JSpinner pilihan, String satuan) {
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        baris.setOpaque(false);
        baris.add(pilihan);
        baris.add(Tema.labelRedup("   " + satuan));
        return baris;
    }

    private JPanel barisFolder(Path folderData) {
        JLabel lokasi = new JLabel(folderData.toAbsolutePath().toString());
        JButton tombolBuka = new JButton("Buka folder", new Ikon(Ikon.Bentuk.FOLDER, 14, Tema.TINTA));
        tombolBuka.addActionListener(e -> {
            try {
                Desktop.getDesktop().open(folderData.toFile());
            } catch (IOException | UnsupportedOperationException | IllegalArgumentException galat) {
                lokasi.setText(folderData.toAbsolutePath() + "  (tidak bisa dibuka otomatis)");
            }
        });
        JPanel baris = new JPanel(new BorderLayout(12, 0));
        baris.setOpaque(false);
        baris.add(lokasi, BorderLayout.CENTER);
        baris.add(tombolBuka, BorderLayout.EAST);
        return baris;
    }

    @Override
    protected String simpan() {
        pengaturan.setLamaKodeDetik((Integer) pilihanLamaKode.getValue());
        pengaturan.setBatasTerlambatMenit((Integer) pilihanBatas.getValue());
        pengaturan.setPort((Integer) pilihanPort.getValue());
        pengaturan.setSuaraAktif(pilihanSuara.isSelected());
        pengaturan.setBatasiJaringan(pilihanBatasi.isSelected());
        return null;
    }
}
