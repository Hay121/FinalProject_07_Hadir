package hadir.server;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Mencari alamat internet laptop untuk mode internet. Laptop bisa keluar lewat IPv4 dan IPv6 sekaligus,
 * dan HP bisa memakai salah satunya, jadi keduanya dicari: lewat pemeriksa alamat Cloudflare untuk
 * masing-masing jenis, dan lewat terowongan sendiri yang menunjukkan jalur yang benar-benar dipakai.
 */
public final class PencariAsalLaptop {

    private static final String[] PEMERIKSA = {"https://1.1.1.1/cdn-cgi/trace", "https://[2606:4700:4700::1111]/cdn-cgi/trace"};
    private static final String POLA_ALAMAT = "[0-9a-fA-F.:]{3,45}";

    private PencariAsalLaptop() {
    }

    /** @return alamat-alamat internet laptop tanpa duplikat; kosong jika tidak satu pun berhasil didapat */
    public static List<String> cari(String alamatTerowongan) throws InterruptedException {
        HttpClient klien = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        Set<String> hasil = new LinkedHashSet<>();
        for (String pemeriksa : PEMERIKSA) {
            String alamat = bacaJejak(ambil(klien, pemeriksa));
            if (alamat != null) {
                hasil.add(alamat);
            }
        }
        // nama alamat terowongan butuh beberapa detik untuk dikenal, jadi dicoba berulang
        int percobaan = hasil.isEmpty() ? 10 : 3;
        for (int i = 0; i < percobaan; i++) {
            String alamat = ambil(klien, alamatTerowongan + "/asal");
            if (alamat != null && alamat.trim().matches(POLA_ALAMAT)) {
                hasil.add(alamat.trim());
                break;
            }
            Thread.sleep(2000);
        }
        return new ArrayList<>(hasil);
    }

    /** Jawaban pemeriksa Cloudflare berupa baris kunci=nilai, salah satunya ip=alamat. */
    static String bacaJejak(String isi) {
        if (isi == null) {
            return null;
        }
        for (String baris : isi.split("\n")) {
            String nilai = baris.startsWith("ip=") ? baris.substring(3).trim() : "";
            if (nilai.matches(POLA_ALAMAT)) {
                return nilai;
            }
        }
        return null;
    }

    /** @return isi jawaban, atau null jika gagal; laptop tanpa IPv6 akan gagal di pemeriksa IPv6, dan itu wajar */
    private static String ambil(HttpClient klien, String alamat) throws InterruptedException {
        try {
            HttpRequest permintaan = HttpRequest.newBuilder(URI.create(alamat)).timeout(Duration.ofSeconds(6)).build();
            HttpResponse<String> jawaban = klien.send(permintaan, HttpResponse.BodyHandlers.ofString());
            return jawaban.statusCode() == 200 ? jawaban.body() : null;
        } catch (IOException e) {
            return null;
        }
    }
}
