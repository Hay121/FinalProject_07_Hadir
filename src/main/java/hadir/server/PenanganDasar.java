package hadir.server;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

/**
 * Induk penangan permintaan HTTP dari HP. Menyediakan cara mengirim jawaban, mengenali HP lewat cookie,
 * dan membaca berkas halaman dari dalam aplikasi. Setiap turunan cukup mengisi layani().
 */
public abstract class PenanganDasar implements HttpHandler {

    static final String NAMA_COOKIE = "hadir_hp";
    private static final SecureRandom ACAK = new SecureRandom();
    private static final Map<String, byte[]> SIMPANAN_ASET = new ConcurrentHashMap<>();

    @Override
    public final void handle(HttpExchange pertukaran) throws IOException {
        try {
            layani(pertukaran);
        } catch (RuntimeException e) {
            // galat tak terduga tidak boleh menjatuhkan server; HP mendapat jawaban yang jelas
            e.printStackTrace();
            kirim(pertukaran, 500, "text/plain; charset=utf-8", "Terjadi kesalahan di laptop dosen.".getBytes(StandardCharsets.UTF_8));
        } finally {
            pertukaran.close();
        }
    }

    protected abstract void layani(HttpExchange pertukaran) throws IOException;

    protected static void kirim(HttpExchange pertukaran, int kode, String jenis, byte[] isi) throws IOException {
        pertukaran.getResponseHeaders().set("Content-Type", jenis);
        pertukaran.getResponseHeaders().set("Cache-Control", "no-store");
        pertukaran.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        pertukaran.getResponseHeaders().set("Referrer-Policy", "no-referrer");
        pertukaran.sendResponseHeaders(kode, isi.length == 0 ? -1 : isi.length);
        if (isi.length > 0) {
            try (OutputStream keluaran = pertukaran.getResponseBody()) {
                keluaran.write(isi);
            }
        }
    }

    protected static void kirimHtml(HttpExchange pertukaran, int kode, String html) throws IOException {
        kirim(pertukaran, kode, "text/html; charset=utf-8", html.getBytes(StandardCharsets.UTF_8));
    }

    protected static void kirimJson(HttpExchange pertukaran, int kode, String json) throws IOException {
        kirim(pertukaran, kode, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Setiap HP diberi tanda acak dalam cookie saat pertama kali membuka halaman. Tanda ini yang
     * dipakai aturan "satu HP satu NIM"; HP tanpa cookie yang sah mendapat tanda baru.
     */
    protected static String kenaliPerangkat(HttpExchange pertukaran) {
        List<String> daftarCookie = pertukaran.getRequestHeaders().get("Cookie");
        if (daftarCookie != null) {
            for (String baris : daftarCookie) {
                for (String bagian : baris.split("[;,]")) {
                    String[] pasangan = bagian.trim().split("=", 2);
                    // standar cookie membolehkan nilai bertanda kutip, dan sebagian klien mengirimnya begitu
                    String nilai = pasangan.length == 2 ? pasangan[1].replace("\"", "") : "";
                    if (pasangan[0].equals(NAMA_COOKIE) && nilai.matches("[A-Za-z0-9_-]{22}")) {
                        return nilai;
                    }
                }
            }
        }
        byte[] isi = new byte[16];
        ACAK.nextBytes(isi);
        String tanda = Base64.getUrlEncoder().withoutPadding().encodeToString(isi);
        pertukaran.getResponseHeaders().add("Set-Cookie", NAMA_COOKIE + "=" + tanda + "; Path=/; Max-Age=86400; HttpOnly; SameSite=Lax");
        return tanda;
    }

    /**
     * Alamat internet pengirim. Pada mode internet semua permintaan datang dari program terowongan di laptop
     * ini sendiri, dan alamat HP yang sebenarnya dititipkan Cloudflare di header CF-Connecting-IP. Header itu
     * hanya dipercaya jika pengirim langsungnya memang laptop ini, supaya tidak bisa dipalsukan dari jaringan.
     */
    protected static String asalPermintaan(HttpExchange pertukaran) {
        if (lewatTerowongan(pertukaran)) {
            return pertukaran.getRequestHeaders().getFirst("CF-Connecting-IP").trim();
        }
        return pertukaran.getRemoteAddress().getAddress().getHostAddress();
    }

    protected static boolean lewatTerowongan(HttpExchange pertukaran) {
        InetAddress pengirim = pertukaran.getRemoteAddress().getAddress();
        return pengirim.isLoopbackAddress() && pertukaran.getRequestHeaders().getFirst("CF-Connecting-IP") != null;
    }

    /** Membaca isi kiriman HP, paling banyak sejumlah byte tertentu. @return null jika terlalu besar */
    protected static String bacaIsi(HttpExchange pertukaran, int batasByte) throws IOException {
        ByteArrayOutputStream penampung = new ByteArrayOutputStream();
        try (InputStream masukan = pertukaran.getRequestBody()) {
            byte[] potongan = new byte[1024];
            int dibaca;
            while ((dibaca = masukan.read(potongan)) != -1) {
                penampung.write(potongan, 0, dibaca);
                if (penampung.size() > batasByte) {
                    return null;
                }
            }
        }
        return penampung.toString(StandardCharsets.UTF_8);
    }

    /**
     * Berkas dibaca sekali dari dalam aplikasi lalu disimpan di memori. Jalurnya relatif terhadap
     * folder hadir di resources, misalnya "web/gaya.css", tanpa ".." karena isi JAR tidak mengenalnya.
     */
    protected static byte[] aset(String jalur) throws IOException {
        byte[] isi = SIMPANAN_ASET.get(jalur);
        if (isi == null) {
            try (InputStream masukan = PenanganDasar.class.getResourceAsStream("/hadir/" + jalur)) {
                if (masukan == null) {
                    throw new IOException("Berkas halaman tidak ditemukan: " + jalur);
                }
                isi = masukan.readAllBytes();
            }
            SIMPANAN_ASET.put(jalur, isi);
        }
        return isi;
    }

    protected static String asetTeks(String jalur) throws IOException {
        return new String(aset(jalur), StandardCharsets.UTF_8);
    }
}
