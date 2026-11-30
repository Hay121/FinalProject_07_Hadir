package hadir.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;

import hadir.model.Kelas;
import hadir.model.Pertemuan;
import hadir.model.StatusKehadiran;
import hadir.teks.FormatWaktu;

/**
 * Riwayat pertemuan sebuah kelas: grafik kehadiran, lalu daftar pertemuan dari yang terbaru.
 * Setiap pertemuan punya menu untuk mengubah, membuka lagi presensinya, atau menghapusnya.
 */
public class PanelRiwayat extends Kartu {

    private final GrafikRiwayat grafik = new GrafikRiwayat();
    private final JLabel ringkasan = Tema.labelRedup(" ");
    private final JLabel keteranganWarna = Tema.labelRedup("<html><font color='#13854E'>\u25A0</font> tepat waktu &nbsp;&nbsp; "
            + "<font color='#B9650C'>\u25A0</font> terlambat &nbsp;&nbsp; garis putus-putus: batas 75%</html>");
    private final JPanel daftar = new JPanel();
    private final Consumer<Pertemuan> aksiUbah;
    private final Consumer<Pertemuan> aksiBukaLagi;
    private final Consumer<Pertemuan> aksiHapus;

    public PanelRiwayat(Consumer<Pertemuan> aksiUbah, Consumer<Pertemuan> aksiBukaLagi, Consumer<Pertemuan> aksiHapus) {
        super(new BorderLayout(0, 14), 24);
        this.aksiUbah = aksiUbah;
        this.aksiBukaLagi = aksiBukaLagi;
        this.aksiHapus = aksiHapus;
        JPanel kepala = new JPanel(new GridLayout(2, 1, 0, 2));
        kepala.setOpaque(false);
        kepala.add(Tema.judul("Riwayat pertemuan", 18));
        kepala.add(ringkasan);
        JPanel atas = new JPanel(new BorderLayout(0, 14));
        atas.setOpaque(false);
        atas.add(kepala, BorderLayout.NORTH);
        atas.add(grafik, BorderLayout.CENTER);
        atas.add(keteranganWarna, BorderLayout.SOUTH);
        daftar.setOpaque(false);
        daftar.setLayout(new BoxLayout(daftar, BoxLayout.Y_AXIS));
        JPanel wadahDaftar = new JPanel(new BorderLayout());
        wadahDaftar.setOpaque(false);
        wadahDaftar.add(daftar, BorderLayout.NORTH);
        JScrollPane gulir = new JScrollPane(wadahDaftar);
        gulir.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.GARIS_HALUS));
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        gulir.getVerticalScrollBar().setUnitIncrement(16);
        add(atas, BorderLayout.NORTH);
        add(gulir, BorderLayout.CENTER);
    }

    public void tampilkan(Kelas kelas) {
        List<Pertemuan> semua = kelas.salinDaftarPertemuan();
        grafik.isi(kelas);
        grafik.setVisible(!semua.isEmpty());
        keteranganWarna.setVisible(!semua.isEmpty());
        ringkasan.setText(semua.isEmpty() ? "Belum ada pertemuan. Grafik muncul setelah presensi pertama."
                : semua.size() + " pertemuan, " + kelas.getJumlahMahasiswa() + " mahasiswa. Sorot batang untuk rinciannya.");
        daftar.removeAll();
        for (int i = semua.size() - 1; i >= 0; i--) {
            daftar.add(barisPertemuan(kelas, semua.get(i)));
        }
        daftar.revalidate();
        daftar.repaint();
    }

    private JPanel barisPertemuan(Kelas kelas, Pertemuan pertemuan) {
        int hadir = pertemuan.hitung(StatusKehadiran.HADIR) + pertemuan.hitung(StatusKehadiran.TERLAMBAT);
        JLabel judul = Tema.judul("Pertemuan " + pertemuan.getNomor() + (pertemuan.getTopik().isEmpty() ? "" : ", " + pertemuan.getTopik()), 14);
        JLabel rincian = Tema.labelRedup(FormatWaktu.tanggalPanjang(pertemuan.getTanggal()) + ", mulai " + FormatWaktu.jam(pertemuan.getJamMulai())
                + ". " + hadir + " dari " + kelas.getJumlahMahasiswa() + " hadir.");
        JPanel teks = new JPanel(new GridLayout(2, 1, 0, 2));
        teks.setOpaque(false);
        teks.add(judul);
        teks.add(rincian);
        JButton tombolMenu = new JButton(new Ikon(Ikon.Bentuk.LAINNYA, 16, Tema.REDUP));
        tombolMenu.putClientProperty("JButton.buttonType", "toolBarButton");
        tombolMenu.setToolTipText("Ubah, buka lagi, atau hapus pertemuan " + pertemuan.getNomor());
        tombolMenu.addActionListener(e -> menuUntuk(pertemuan).show(tombolMenu, 0, tombolMenu.getHeight()));
        JPanel baris = new JPanel(new BorderLayout(12, 0));
        baris.setOpaque(false);
        baris.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS_HALUS),
                BorderFactory.createEmptyBorder(10, 0, 10, 0)));
        baris.add(teks, BorderLayout.CENTER);
        baris.add(tombolMenu, BorderLayout.EAST);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, baris.getPreferredSize().height));
        return baris;
    }

    private JPopupMenu menuUntuk(Pertemuan pertemuan) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem ubah = new JMenuItem("Ubah pertemuan…", new Ikon(Ikon.Bentuk.UBAH, 14, Tema.TINTA));
        ubah.addActionListener(e -> aksiUbah.accept(pertemuan));
        JMenuItem bukaLagi = new JMenuItem("Buka lagi presensi", new Ikon(Ikon.Bentuk.MAIN, 12, Tema.TINTA));
        // membuka ulang pertemuan lama akan mencatat kedatangan dengan tanggal yang salah
        bukaLagi.setEnabled(pertemuan.getTanggal().equals(LocalDate.now()));
        bukaLagi.setToolTipText(bukaLagi.isEnabled() ? null : "Hanya untuk pertemuan hari ini.");
        bukaLagi.addActionListener(e -> aksiBukaLagi.accept(pertemuan));
        JMenuItem hapus = new JMenuItem("Hapus pertemuan…", new Ikon(Ikon.Bentuk.HAPUS, 14, Tema.MERAH));
        hapus.setForeground(Tema.MERAH);
        hapus.addActionListener(e -> aksiHapus.accept(pertemuan));
        menu.add(ubah);
        menu.add(bukaLagi);
        menu.addSeparator();
        menu.add(hapus);
        return menu;
    }
}
