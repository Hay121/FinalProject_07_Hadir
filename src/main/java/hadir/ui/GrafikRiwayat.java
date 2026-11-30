package hadir.ui;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;

import hadir.model.Kelas;
import hadir.model.Pertemuan;
import hadir.model.StatusKehadiran;
import hadir.teks.FormatWaktu;

/**
 * Grafik batang kehadiran tiap pertemuan: bagian hijau yang tepat waktu, bagian oranye yang terlambat,
 * dan garis putus-putus di 75% sebagai batas minimal. Menyorot sebuah batang menampilkan rinciannya.
 */
public class GrafikRiwayat extends JComponent {

    private static final int TINGGI_LABEL = 22;
    private static final int LEBAR_SUMBU = 46;

    private final List<Pertemuan> daftarPertemuan = new ArrayList<>();
    private int jumlahPeserta = 1;

    public GrafikRiwayat() {
        setPreferredSize(new Dimension(200, 170));
        setToolTipText("");
    }

    public void isi(Kelas kelas) {
        daftarPertemuan.clear();
        daftarPertemuan.addAll(kelas.salinDaftarPertemuan());
        jumlahPeserta = Math.max(1, kelas.getJumlahMahasiswa());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.haluskan(g2);
        int tinggiBatang = getHeight() - TINGGI_LABEL - 8;
        gambarGarisBantu(g2, tinggiBatang);
        g2.setFont(Tema.huruf(false, 12));
        FontMetrics ukuran = g2.getFontMetrics();
        for (int i = 0; i < daftarPertemuan.size(); i++) {
            Pertemuan pertemuan = daftarPertemuan.get(i);
            int x = xBatang(i);
            int lebar = lebarBatang();
            int tepat = tinggiUntuk(pertemuan.hitung(StatusKehadiran.HADIR), tinggiBatang);
            int telat = tinggiUntuk(pertemuan.hitung(StatusKehadiran.TERLAMBAT), tinggiBatang);
            g2.setColor(Tema.HIJAU);
            g2.fillRoundRect(x, 8 + tinggiBatang - tepat - telat, lebar, tepat + telat, 6, 6);
            g2.setColor(Tema.ORANYE);
            g2.fillRoundRect(x, 8 + tinggiBatang - tepat - telat, lebar, Math.min(telat + 3, tepat + telat), 6, 6);
            g2.setColor(Tema.HIJAU);
            g2.fillRect(x, 8 + tinggiBatang - tepat, lebar, Math.min(3, tepat));
            String label = "P" + pertemuan.getNomor();
            g2.setColor(Tema.REDUP);
            g2.drawString(label, x + (lebar - ukuran.stringWidth(label)) / 2, getHeight() - 5);
        }
        g2.dispose();
    }

    /** Garis dasar, garis 100%, dan garis putus-putus 75% beserta labelnya di kiri. */
    private void gambarGarisBantu(Graphics2D g2, int tinggiBatang) {
        g2.setFont(Tema.huruf(false, 11.5f));
        int[] persen = {100, 75, 0};
        for (int nilai : persen) {
            int y = 8 + tinggiBatang - tinggiBatang * nilai / 100;
            g2.setColor(Tema.REDUP);
            g2.drawString(nilai + "%", 0, y + 4);
            g2.setColor(nilai == 75 ? Tema.REDUP : Tema.GARIS_HALUS);
            g2.setStroke(nilai == 75 ? new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {4, 4}, 0)
                    : new BasicStroke(1f));
            g2.drawLine(LEBAR_SUMBU, y, getWidth(), y);
        }
        g2.setStroke(new BasicStroke(1f));
    }

    private int tinggiUntuk(int jumlah, int tinggiBatang) {
        return (int) Math.round(tinggiBatang * Math.min(1.0, jumlah / (double) jumlahPeserta));
    }

    /** Batang paling lebar 40 piksel; makin banyak pertemuan, batang makin ramping supaya semua muat. */
    private int lebarBatang() {
        int ruang = Math.max(1, getWidth() - LEBAR_SUMBU - 12);
        return Math.max(6, Math.min(40, ruang / Math.max(1, daftarPertemuan.size()) - 10));
    }

    private int xBatang(int indeks) {
        int ruang = Math.max(1, getWidth() - LEBAR_SUMBU - 12);
        int langkah = Math.min(lebarBatang() + 18, ruang / Math.max(1, daftarPertemuan.size()));
        return LEBAR_SUMBU + 12 + indeks * langkah;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        for (int i = 0; i < daftarPertemuan.size(); i++) {
            if (e.getX() >= xBatang(i) && e.getX() <= xBatang(i) + lebarBatang()) {
                Pertemuan pertemuan = daftarPertemuan.get(i);
                int tepat = pertemuan.hitung(StatusKehadiran.HADIR);
                int telat = pertemuan.hitung(StatusKehadiran.TERLAMBAT);
                return "Pertemuan " + pertemuan.getNomor() + ", " + FormatWaktu.tanggalPanjang(pertemuan.getTanggal()) + ": "
                        + (tepat + telat) + " dari " + jumlahPeserta + " hadir, " + telat + " di antaranya terlambat";
            }
        }
        return null;
    }
}
