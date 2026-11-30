package hadir.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDateTime;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.Timer;
import javax.swing.event.ChangeListener;

import com.google.zxing.common.BitMatrix;

import hadir.teks.FormatWaktu;

/**
 * Layar presensi untuk proyektor. Semua isi digambar di kanvas maya 1280 x 720 lalu diskalakan ke ukuran
 * layar, jadi tetap proporsional di proyektor mana pun. Unsur andalannya garis biru di tepi kartu QR
 * yang memendek sampai kode berganti.
 */
public class KanvasProyektor extends JComponent {

    private static final int LEBAR = 1280;
    private static final int TINGGI = 720;
    private static final int TINGGI_BARIS = 54;

    private final TampilanSesi tampilan;
    private final ChangeListener pendengar = e -> repaint();
    private final Timer detak = new Timer(33, e -> majukan());
    private BitMatrix pola;
    private long slotTampil = -1;
    private long waktuGantiQr;
    private long waktuKabarTerakhir;
    private int jumlahKabarTerakhir;

    public KanvasProyektor(TampilanSesi tampilan) {
        this.tampilan = tampilan;
        setOpaque(true);
    }

    /** Pewaktu hanya berjalan selama kanvas tampil, supaya jendela yang ditutup tidak menahan Java tetap hidup. */
    @Override
    public void addNotify() {
        super.addNotify();
        tampilan.tambahPendengar(pendengar);
        detak.start();
    }

    @Override
    public void removeNotify() {
        detak.stop();
        tampilan.hapusPendengar(pendengar);
        super.removeNotify();
    }

    private void majukan() {
        long slot = System.currentTimeMillis() / tampilan.getLamaKodeMs();
        if (slot != slotTampil && !tampilan.isDitutup()) {
            slotTampil = slot;
            pola = KodeQr.buat(tampilan.alamatQrSekarang());
            waktuGantiQr = System.nanoTime();
        }
        int jumlahKabar = tampilan.salinDaftarKabar().size();
        if (jumlahKabar != jumlahKabarTerakhir || !tampilan.salinDaftarKabar().isEmpty()
                && tampilan.salinDaftarKabar().get(0).getUmurDetik() < 0.05) {
            waktuKabarTerakhir = System.nanoTime();
            jumlahKabarTerakhir = jumlahKabar;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.haluskan(g2);
        g2.setColor(Tema.LATAR);
        g2.fillRect(0, 0, getWidth(), getHeight());
        double skala = Math.min(getWidth() / (double) LEBAR, getHeight() / (double) TINGGI);
        g2.translate((getWidth() - LEBAR * skala) / 2, (getHeight() - TINGGI * skala) / 2);
        g2.scale(skala, skala);
        gambarKepala(g2);
        gambarKartuQr(g2);
        gambarKelas(g2);
        gambarHitungan(g2);
        gambarKabar(g2);
        g2.dispose();
    }

    private void gambarKepala(Graphics2D g2) {
        new Ikon(Ikon.Bentuk.QR, 22, Tema.BIRU).paintIcon(this, g2, 64, 42);
        tulis(g2, "Hadir", Tema.huruf(true, 22), Tema.TINTA, 96, 61);
        LocalDateTime sekarang = LocalDateTime.now();
        String waktu = FormatWaktu.tanggalPanjang(sekarang.toLocalDate()) + ", " + FormatWaktu.jam(sekarang);
        tulisKanan(g2, waktu, Tema.huruf(false, 19), Tema.REDUP, 1216, 61);
    }

    private void gambarKartuQr(Graphics2D g2) {
        RoundRectangle2D kartu = new RoundRectangle2D.Double(64, 108, 472, 472, 32, 32);
        g2.setColor(Tema.PERMUKAAN);
        g2.fill(kartu);
        g2.setColor(Tema.GARIS);
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(kartu);
        if (tampilan.isDitutup() || pola == null) {
            tulisTengah(g2, tampilan.isDitutup() ? "Presensi sudah ditutup" : "Menyiapkan kode", Tema.huruf(true, 26), Tema.REDUP, 300, 352);
            gambarPetunjuk(g2);
            return;
        }
        KodeQr.gambar(g2, pola, 112, 156, 376, Tema.TINTA);
        double umurQr = (System.nanoTime() - waktuGantiQr) / 1e9;
        if (umurQr < 0.28) {
            // kode baru muncul dari putih dalam seperempat detik, tanda bahwa kodenya berganti
            g2.setColor(new Color(255, 255, 255, (int) (255 * (1 - umurQr / 0.28))));
            g2.fillRect(100, 144, 400, 400);
        }
        gambarHitungMundur(g2, kartu);
        gambarPetunjuk(g2);
    }

    /**
     * Garis biru di tepi kartu memendek selama satu masa tampil kode. Garisnya berawal di tengah atas
     * dan berjalan searah jarum jam, jadi ujungnya mundur seperti jarum jam yang berputar balik.
     */
    private void gambarHitungMundur(Graphics2D g2, RoundRectangle2D kartu) {
        long lama = tampilan.getLamaKodeMs();
        long sisaMs = lama - System.currentTimeMillis() % lama;
        double sisa = sisaMs / (double) lama;
        double r = kartu.getArcWidth() / 2;
        double keliling = 2 * (kartu.getWidth() + kartu.getHeight()) - 8 * r + 2 * Math.PI * r;
        float tampak = (float) Math.max(0.01, keliling * sisa);
        g2.setColor(Tema.BIRU);
        g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                new float[] {tampak, (float) keliling + 20}, 0f));
        g2.draw(tepiSearahJarumJam(kartu, r));
        // angka sisa detik di pojok kanan bawah kartu, untuk yang ingin tahu persis kapan kode berganti
        tulisKanan(g2, (sisaMs + 999) / 1000 + " dtk", Tema.huruf(true, 15), Tema.BIRU, (int) kartu.getMaxX() - 18, (int) kartu.getMaxY() - 16);
    }

    private static Path2D tepiSearahJarumJam(RoundRectangle2D kartu, double r) {
        double x = kartu.getX();
        double y = kartu.getY();
        double kanan = x + kartu.getWidth();
        double bawah = y + kartu.getHeight();
        Path2D tepi = new Path2D.Double();
        tepi.moveTo(x + kartu.getWidth() / 2, y);
        tepi.lineTo(kanan - r, y);
        tepi.quadTo(kanan, y, kanan, y + r);
        tepi.lineTo(kanan, bawah - r);
        tepi.quadTo(kanan, bawah, kanan - r, bawah);
        tepi.lineTo(x + r, bawah);
        tepi.quadTo(x, bawah, x, bawah - r);
        tepi.lineTo(x, y + r);
        tepi.quadTo(x, y, x + r, y);
        tepi.closePath();
        return tepi;
    }

    private void gambarPetunjuk(Graphics2D g2) {
        if (tampilan.isDitutup()) {
            return;
        }
        tulis(g2, "Pindai dengan kamera HP", Tema.huruf(true, 25), Tema.TINTA, 64, 626);
        tulis(g2, "Kode berganti setiap " + tampilan.getLamaKodeMs() / 1000 + " detik.", Tema.huruf(false, 17), Tema.REDUP, 64, 656);
        tulis(g2, tampilan.getPetunjukJaringan(), Tema.huruf(false, 17), Tema.REDUP, 64, 680);
    }

    private void gambarKelas(Graphics2D g2) {
        Font huruf = Tema.huruf(true, 40);
        // nama mata kuliah yang panjang diperkecil dulu, baru dipotong jika masih tidak muat
        while (huruf.getSize2D() > 28 && g2.getFontMetrics(huruf).stringWidth(tampilan.getNamaKelas()) > 616) {
            huruf = huruf.deriveFont(huruf.getSize2D() - 1);
        }
        tulis(g2, potong(g2, tampilan.getNamaKelas(), huruf, 616), huruf, Tema.TINTA, 600, 146);
        tulis(g2, potong(g2, tampilan.getInfoPertemuan(), Tema.huruf(false, 22), 616), Tema.huruf(false, 22), Tema.REDUP, 600, 184);
    }

    private void gambarHitungan(Graphics2D g2) {
        int hadir = tampilan.getJumlahTepatWaktu() + tampilan.getJumlahTerlambat();
        String angka = String.valueOf(hadir);
        Font besar = Tema.huruf(true, 148);
        tulis(g2, angka, besar, Tema.TINTA, 592, 334);
        int lebarAngka = g2.getFontMetrics(besar).stringWidth(angka);
        tulis(g2, "dari " + tampilan.getJumlahPeserta() + " mahasiswa hadir", Tema.huruf(false, 26), Tema.REDUP, 608 + lebarAngka, 332);
        int peserta = Math.max(1, tampilan.getJumlahPeserta());
        int lebarTepat = (int) Math.round(616.0 * tampilan.getJumlahTepatWaktu() / peserta);
        int lebarTelat = (int) Math.round(616.0 * tampilan.getJumlahTerlambat() / peserta);
        g2.setColor(Tema.GARIS_HALUS);
        g2.fillRoundRect(600, 358, 616, 12, 12, 12);
        g2.setClip(new RoundRectangle2D.Double(600, 358, 616, 12, 12, 12));
        g2.setColor(Tema.HIJAU);
        g2.fillRect(600, 358, lebarTepat, 12);
        g2.setColor(Tema.ORANYE);
        g2.fillRect(600 + lebarTepat, 358, lebarTelat, 12);
        g2.setClip(null);
        tulis(g2, tampilan.getJumlahTepatWaktu() + " tepat waktu, " + tampilan.getJumlahTerlambat() + " terlambat",
                Tema.huruf(false, 18), Tema.REDUP, 600, 398);
    }

    private void gambarKabar(Graphics2D g2) {
        tulis(g2, "Baru saja", Tema.huruf(true, 20), Tema.TINTA, 600, 452);
        List<KabarKedatangan> daftar = tampilan.salinDaftarKabar();
        if (daftar.isEmpty()) {
            tulis(g2, "Belum ada yang presensi.", Tema.huruf(false, 19), Tema.REDUP, 600, 496);
            return;
        }
        double umurGeser = (System.nanoTime() - waktuKabarTerakhir) / 1e9;
        // seluruh daftar bergeser turun satu baris dalam 0,3 detik saat ada kedatangan baru
        double geser = umurGeser < 0.3 ? -TINGGI_BARIS * Math.pow(1 - umurGeser / 0.3, 3) : 0;
        g2.setClip(590, 466, 640, TINGGI_BARIS * TampilanSesi.JUMLAH_KABAR + 4);
        for (int i = 0; i < daftar.size(); i++) {
            gambarSatuKabar(g2, daftar.get(i), 470 + (int) Math.round(geser) + i * TINGGI_BARIS);
        }
        g2.setClip(null);
    }

    private void gambarSatuKabar(Graphics2D g2, KabarKedatangan kabar, int y) {
        Color[] warna = warnaUntuk(kabar.getJenis());
        double umur = kabar.getUmurDetik();
        if (umur < 1.8) {
            // sorotan warna yang memudar dalam 1,8 detik menandai baris yang baru masuk
            g2.setColor(Tema.campur(warna[1], Tema.LATAR, umur / 1.8));
            g2.fillRoundRect(592, y, 632, TINGGI_BARIS - 6, 14, 14);
        }
        g2.setColor(warna[1]);
        g2.fillOval(604, y + 6, 36, 36);
        tulisTengah(g2, kabar.getInisial(), Tema.huruf(true, 15), warna[0], 622, y + 30);
        Font hurufNama = Tema.huruf(true, 20);
        tulis(g2, potong(g2, kabar.getJudul(), hurufNama, 300), hurufNama, Tema.TINTA, 654, y + 31);
        gambarLabelStatus(g2, kabar, warna, y);
    }

    private void gambarLabelStatus(Graphics2D g2, KabarKedatangan kabar, Color[] warna, int y) {
        Font hurufLabel = Tema.huruf(true, 15);
        FontMetrics ukuran = g2.getFontMetrics(hurufLabel);
        int lebarLabel = ukuran.stringWidth(kabar.getKeterangan()) + 24;
        int xLabel = 1212 - lebarLabel;
        g2.setColor(warna[1]);
        g2.fillRoundRect(xLabel, y + 10, lebarLabel, 28, 28, 28);
        tulis(g2, kabar.getKeterangan(), hurufLabel, warna[0], xLabel + 12, y + 29);
        tulisKanan(g2, kabar.getJam(), Tema.huruf(false, 18), Tema.REDUP, xLabel - 14, y + 31);
    }

    private static Color[] warnaUntuk(KabarKedatangan.Jenis jenis) {
        switch (jenis) {
            case TERLAMBAT:
                return new Color[] {Tema.ORANYE, Tema.ORANYE_MUDA};
            case DITOLAK:
                return new Color[] {Tema.MERAH, Tema.MERAH_MUDA};
            default:
                return new Color[] {Tema.HIJAU, Tema.HIJAU_MUDA};
        }
    }

    private static void tulis(Graphics2D g2, String teks, Font huruf, Color warna, int x, int y) {
        g2.setFont(huruf);
        g2.setColor(warna);
        g2.drawString(teks, x, y);
    }

    private static void tulisKanan(Graphics2D g2, String teks, Font huruf, Color warna, int kanan, int y) {
        tulis(g2, teks, huruf, warna, kanan - g2.getFontMetrics(huruf).stringWidth(teks), y);
    }

    private static void tulisTengah(Graphics2D g2, String teks, Font huruf, Color warna, int tengah, int y) {
        tulis(g2, teks, huruf, warna, tengah - g2.getFontMetrics(huruf).stringWidth(teks) / 2, y);
    }

    private static String potong(Graphics2D g2, String teks, Font huruf, int lebarMaksimum) {
        FontMetrics ukuran = g2.getFontMetrics(huruf);
        if (ukuran.stringWidth(teks) <= lebarMaksimum) {
            return teks;
        }
        int panjang = teks.length();
        while (panjang > 0 && ukuran.stringWidth(teks.substring(0, panjang) + "…") > lebarMaksimum) {
            panjang--;
        }
        return teks.substring(0, panjang) + "…";
    }
}
