package hadir.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import hadir.model.Kelas;
import hadir.presensi.SesiPresensi;
import hadir.server.AlamatLokal;

/**
 * Tab Presensi. Sebelum mulai: kartu pertemuan baru di kiri dan riwayat pertemuan di kanan.
 * Saat presensi berjalan: berganti ke pratinjau proyektor, angka, dan daftar peserta.
 */
public class PanelPresensi extends JPanel {

    private static final String KARTU_MULAI = "mulai";
    private static final String KARTU_BERJALAN = "berjalan";

    private final CardLayout kartu = new CardLayout();
    private final PanelMulai panelMulai;
    private final PanelRiwayat panelRiwayat;
    private final PanelBerjalan panelBerjalan;

    public PanelPresensi(AksiPresensi aksi) {
        panelMulai = new PanelMulai(aksi);
        panelRiwayat = new PanelRiwayat(aksi::ubahPertemuan,
                pertemuan -> aksi.bukaLagiPresensi(pertemuan, panelMulai.getAlamatTerpilih()), aksi::hapusPertemuan);
        panelBerjalan = new PanelBerjalan(aksi);
        panelMulai.setPreferredSize(new Dimension(500, 0));
        JPanel sebelumMulai = new JPanel(new BorderLayout(20, 0));
        sebelumMulai.setBackground(Tema.LATAR);
        sebelumMulai.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        sebelumMulai.add(panelMulai, BorderLayout.WEST);
        sebelumMulai.add(panelRiwayat, BorderLayout.CENTER);
        setLayout(kartu);
        add(sebelumMulai, KARTU_MULAI);
        add(panelBerjalan, KARTU_BERJALAN);
    }

    public void tampilkanMulai(Kelas kelas, int batasBawaan) {
        panelBerjalan.kosongkan();
        panelMulai.tampilkan(kelas, batasBawaan);
        panelRiwayat.tampilkan(kelas);
        kartu.show(this, KARTU_MULAI);
    }

    /** Menyegarkan nomor pertemuan dan riwayat setelah data berubah, tanpa menghapus isian formulir. */
    public void segarkan(Kelas kelas) {
        panelMulai.segarkan(kelas);
        panelRiwayat.tampilkan(kelas);
    }

    public void isiAlamat(List<AlamatLokal> daftar, String alamatTerakhir) {
        panelMulai.isiAlamat(daftar, alamatTerakhir);
    }

    public void tampilkanBerjalan(Kelas kelas, SesiPresensi sesi, TampilanSesi tampilan, String alamat, boolean suara) {
        panelBerjalan.tampilkan(kelas, sesi, tampilan, alamat, suara);
        kartu.show(this, KARTU_BERJALAN);
    }

    public void perbarui() {
        panelBerjalan.perbarui();
    }

    public void tampilkanLuarJaringan(String alamatHp, List<String> alamatLaptop) {
        panelBerjalan.tampilkanLuarJaringan(alamatHp, alamatLaptop);
    }
}
