package hadir.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Membuka jalur dari internet ke server presensi di laptop memakai Cloudflare Tunnel (program cloudflared),
 * supaya HP bisa menjangkau laptop walaupun WiFi kampus memisahkan antarperangkat. Program dijalankan sebagai
 * proses terpisah; keluarannya dibaca untuk mengetahui alamat publik dan kapan jalurnya benar-benar tersambung.
 */
public class Terowongan {

    private static final String SUMBER_UNDUHAN = "https://github.com/cloudflare/cloudflared/releases/latest/download/";
    private static final Pattern POLA_ALAMAT = Pattern.compile("https://[a-z0-9-]+\\.trycloudflare\\.com");
    private static final String TANDA_TERSAMBUNG = "Registered tunnel connection";
    private static final long SATU_MB = 1024 * 1024;

    private final Path folderAlat;
    private final long batasTungguMs;
    private Process proses;
    private volatile String alamatPublik;
    private volatile boolean tersambung;

    public Terowongan(Path folderAlat) {
        this(folderAlat, Long.getLong("hadir.terowongan.tunggu.detik", 45) * 1000);
    }

    Terowongan(Path folderAlat, long batasTungguMs) {
        this.folderAlat = folderAlat;
        this.batasTungguMs = batasTungguMs;
    }

    /**
     * Membuka jalur dan menunggu sampai tersambung. Memblokir, jadi dipanggil dari thread latar.
     *
     * @return alamat publik, misalnya https://kata-kata-acak.trycloudflare.com
     * @throws IOException jika alat tidak bisa diunduh atau jalur tidak tersambung dalam batas waktu
     */
    public String buka(int portLokal, Consumer<String> kabar) throws IOException, InterruptedException {
        String program = siapkanProgram(kabar);
        kabar.accept("Membuka jalur internet…");
        Process berjalan = jalankan(program, portLokal);
        long batas = System.currentTimeMillis() + batasTungguMs;
        try {
            // alamat sudah dicetak sebelum jalurnya tersambung, jadi yang ditunggu adalah tanda tersambungnya
            while (!tersambung || alamatPublik == null) {
                if (!berjalan.isAlive() || System.currentTimeMillis() > batas) {
                    throw new IOException("Jalur internet tidak tersambung dalam " + batasTungguMs / 1000 + " detik. Jaringan ini mungkin "
                            + "memblokir Cloudflare Tunnel, atau internet laptop sedang putus. Sebagai gantinya, pakai hotspot laptop.");
                }
                Thread.sleep(200);
            }
            return alamatPublik;
        } catch (IOException | InterruptedException e) {
            tutup();
            throw e;
        }
    }

    private synchronized Process jalankan(String program, int portLokal) throws IOException {
        alamatPublik = null;
        tersambung = false;
        proses = new ProcessBuilder(program, "tunnel", "--no-autoupdate", "--url", "http://127.0.0.1:" + portLokal)
                .redirectErrorStream(true).start();
        Process berjalan = proses;
        Thread pembaca = new Thread(() -> bacaKeluaran(berjalan), "pembaca-terowongan");
        pembaca.setDaemon(true);
        pembaca.start();
        return berjalan;
    }

    private void bacaKeluaran(Process berjalan) {
        try (BufferedReader pembaca = new BufferedReader(new InputStreamReader(berjalan.getInputStream(), StandardCharsets.UTF_8))) {
            String baris;
            while ((baris = pembaca.readLine()) != null) {
                Matcher pencocok = POLA_ALAMAT.matcher(baris);
                if (pencocok.find()) {
                    alamatPublik = pencocok.group();
                }
                if (baris.contains(TANDA_TERSAMBUNG)) {
                    tersambung = true;
                }
            }
        } catch (IOException e) {
            // aliran keluaran tertutup karena prosesnya dihentikan; tidak ada yang perlu dilakukan
        }
    }

    public synchronized void tutup() {
        if (proses == null) {
            return;
        }
        proses.destroy();
        try {
            if (!proses.waitFor(2, TimeUnit.SECONDS)) {
                proses.destroyForcibly();
            }
        } catch (InterruptedException e) {
            proses.destroyForcibly();
            Thread.currentThread().interrupt();
        }
        proses = null;
    }

    /** Memakai cloudflared di folder alat, lalu yang terpasang di sistem, dan baru mengunduh jika keduanya tidak ada. */
    private String siapkanProgram(Consumer<String> kabar) throws IOException, InterruptedException {
        Path lokal = folderAlat.resolve(isWindows() ? "cloudflared.exe" : "cloudflared");
        if (Files.isRegularFile(lokal)) {
            return lokal.toString();
        }
        if (adaDiSistem()) {
            return "cloudflared";
        }
        unduh(SUMBER_UNDUHAN + namaBerkasUnduhan(), lokal, kabar);
        if (!isWindows() && !lokal.toFile().setExecutable(true)) {
            throw new IOException("Alat terowongan tidak bisa dijadikan program yang bisa dijalankan: " + lokal);
        }
        return lokal.toString();
    }

    private static boolean adaDiSistem() throws InterruptedException {
        try {
            Process percobaan = new ProcessBuilder("cloudflared", "--version").redirectErrorStream(true).start();
            percobaan.getInputStream().readAllBytes();
            return percobaan.waitFor(5, TimeUnit.SECONDS) && percobaan.exitValue() == 0;
        } catch (IOException e) {
            return false;
        }
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    /** Nama berkas di halaman rilis resmi cloudflared untuk sistem dan prosesor laptop ini. */
    static String namaBerkasUnduhan() throws IOException {
        String sistem = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String prosesor = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        boolean arm = prosesor.contains("aarch64") || prosesor.contains("arm64");
        if (sistem.contains("win")) {
            return prosesor.contains("64") ? "cloudflared-windows-amd64.exe" : "cloudflared-windows-386.exe";
        }
        if (sistem.contains("linux")) {
            return arm ? "cloudflared-linux-arm64" : "cloudflared-linux-amd64";
        }
        throw new IOException("Di sistem ini alat terowongan perlu dipasang sendiri lebih dulu, misalnya di macOS dengan "
                + "perintah: brew install cloudflared. Setelah itu mulai presensi lagi.");
    }

    /** Mengunduh ke berkas .part lalu mengganti namanya, supaya unduhan yang terputus tidak dikira program utuh. */
    void unduh(String alamat, Path tujuan, Consumer<String> kabar) throws IOException, InterruptedException {
        Files.createDirectories(tujuan.getParent());
        Path sementara = tujuan.resolveSibling(tujuan.getFileName() + ".part");
        HttpClient klien = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS).connectTimeout(Duration.ofSeconds(15)).build();
        try {
            HttpResponse<InputStream> jawaban = klien.send(HttpRequest.newBuilder(URI.create(alamat)).build(),
                    HttpResponse.BodyHandlers.ofInputStream());
            if (jawaban.statusCode() != 200) {
                jawaban.body().close();
                throw new IOException("server menjawab kode " + jawaban.statusCode());
            }
            salin(jawaban.body(), sementara, jawaban.headers().firstValueAsLong("Content-Length").orElse(-1), kabar);
            Files.move(sementara, tujuan, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Files.deleteIfExists(sementara);
            throw new IOException("Alat terowongan tidak bisa diunduh (" + e.getMessage() + "). Periksa internet laptop, "
                    + "atau pakai hotspot laptop sebagai gantinya.", e);
        }
    }

    private static void salin(InputStream sumber, Path tujuan, long total, Consumer<String> kabar) throws IOException {
        try (InputStream masukan = sumber; OutputStream keluaran = Files.newOutputStream(tujuan)) {
            byte[] penampung = new byte[64 * 1024];
            long diterima = 0;
            long kabarTerakhir = 0;
            int dibaca;
            while ((dibaca = masukan.read(penampung)) != -1) {
                keluaran.write(penampung, 0, dibaca);
                diterima += dibaca;
                if (diterima - kabarTerakhir >= 2 * SATU_MB) {
                    kabarTerakhir = diterima;
                    kabar.accept("Mengunduh alat terowongan, " + diterima / SATU_MB + (total > 0 ? " dari " + total / SATU_MB : "") + " MB…");
                }
            }
        }
    }
}
