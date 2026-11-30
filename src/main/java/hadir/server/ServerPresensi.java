package hadir.server;

import java.io.IOException;
import java.net.BindException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import com.sun.net.httpserver.HttpServer;

/**
 * Server web kecil di laptop dosen yang dibuka HP mahasiswa setelah memindai QR.
 * Permintaan dilayani oleh delapan thread, jadi beberapa HP bisa mengirim pada saat yang sama.
 */
public class ServerPresensi {

    public static final int PORT_BAWAAN = 8787;
    private static final int JUMLAH_THREAD = 8;

    private final PenyediaSesi penyediaSesi;
    private HttpServer server;
    private ExecutorService kolamThread;
    private int port;

    public ServerPresensi(PenyediaSesi penyediaSesi) {
        this.penyediaSesi = penyediaSesi;
    }

    /**
     * @param hanyaLaptop true pada mode internet: server hanya menerima sambungan dari laptop ini sendiri,
     *                    yaitu dari program terowongan, sehingga tidak ada pintu lain dari jaringan
     * @throws IOException dengan pesan yang jelas jika port sedang dipakai aplikasi lain
     */
    public synchronized void nyalakan(int portDiminta, boolean hanyaLaptop) throws IOException {
        if (server != null) {
            return;
        }
        try {
            InetSocketAddress alamat = hanyaLaptop ? new InetSocketAddress(InetAddress.getLoopbackAddress(), portDiminta)
                    : new InetSocketAddress(portDiminta);
            server = HttpServer.create(alamat, 64);
        } catch (BindException e) {
            throw new IOException("Port " + portDiminta + " sedang dipakai aplikasi lain. Ganti port di Pengaturan.", e);
        }
        AtomicInteger nomor = new AtomicInteger();
        // thread daemon, supaya server yang lupa dimatikan tidak menahan Java tetap hidup
        kolamThread = Executors.newFixedThreadPool(JUMLAH_THREAD, tugas -> {
            Thread thread = new Thread(tugas, "server-presensi-" + nomor.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });
        server.setExecutor(kolamThread);
        server.createContext("/", new PenanganHalaman(penyediaSesi));
        server.createContext("/catat", new PenanganCatat(penyediaSesi));
        server.createContext("/aset/", new PenanganAset());
        server.start();
        port = server.getAddress().getPort();
    }

    public synchronized void matikan() {
        if (server != null) {
            server.stop(0);
            kolamThread.shutdownNow();
            server = null;
        }
    }

    public synchronized int getPort() {
        return port;
    }
}
