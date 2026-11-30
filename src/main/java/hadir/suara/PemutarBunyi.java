package hadir.suara;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/**
 * Membunyikan nada konfirmasi di laptop: dua nada naik saat presensi tercatat, dua nada rendah saat ditolak.
 * Nada dibuat dengan rumus gelombang sinus, jadi tidak perlu berkas suara. Satu thread khusus memutarnya
 * bergiliran; antreannya hanya tiga, sehingga 30 mahasiswa serentak tidak membuat laptop berbunyi 10 detik.
 */
public class PemutarBunyi {

    private static final float LAJU_SAMPEL = 44_100f;
    private static final AudioFormat FORMAT = new AudioFormat(LAJU_SAMPEL, 16, 1, true, false);

    private final byte[] bunyiBerhasil = susunNada(new double[][] {{880, 0.11}, {1318.5, 0.24}});
    private final byte[] bunyiDitolak = susunNada(new double[][] {{196, 0.15}, {0, 0.05}, {185, 0.22}});
    private final ThreadPoolExecutor pemutar = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(3), tugas -> {
                Thread thread = new Thread(tugas, "pemutar-bunyi");
                thread.setDaemon(true);
                return thread;
            }, new ThreadPoolExecutor.DiscardPolicy());
    private volatile boolean aktif = true;

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public void berhasil() {
        putar(bunyiBerhasil);
    }

    public void ditolak() {
        putar(bunyiDitolak);
    }

    public void tutup() {
        pemutar.shutdownNow();
    }

    private void putar(byte[] sampel) {
        if (aktif && !pemutar.isShutdown()) {
            pemutar.execute(() -> mainkan(sampel));
        }
    }

    private static void mainkan(byte[] sampel) {
        try (SourceDataLine jalur = AudioSystem.getSourceDataLine(FORMAT)) {
            jalur.open(FORMAT);
            jalur.start();
            jalur.write(sampel, 0, sampel.length);
            jalur.drain();
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
            // laptop tanpa perangkat suara: presensi tetap berjalan tanpa bunyi
        }
    }

    /** Setiap nada: frekuensi (0 berarti jeda) dan lama dalam detik, dengan awal lembut dan akhir memudar. */
    static byte[] susunNada(double[][] daftarNada) {
        int total = 0;
        for (double[] nada : daftarNada) {
            total += (int) (nada[1] * LAJU_SAMPEL);
        }
        byte[] hasil = new byte[total * 2];
        int posisi = 0;
        for (double[] nada : daftarNada) {
            int jumlah = (int) (nada[1] * LAJU_SAMPEL);
            for (int i = 0; i < jumlah; i++) {
                double detik = i / LAJU_SAMPEL;
                double selubung = Math.min(1, detik / 0.01) * Math.exp(-4.5 * detik / nada[1]);
                short nilai = (short) (Math.sin(2 * Math.PI * nada[0] * detik) * selubung * 0.32 * Short.MAX_VALUE);
                hasil[posisi++] = (byte) nilai;
                hasil[posisi++] = (byte) (nilai >> 8);
            }
        }
        return hasil;
    }
}
