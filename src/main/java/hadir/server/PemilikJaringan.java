package hadir.server;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import hadir.presensi.PencariPemilik;

/**
 * Mencari pemilik jaringan (nomor AS) sebuah alamat internet lewat RIPEstat, layanan data publik registri
 * internet yang tidak butuh akun. Hasil disimpan per blok /24 (IPv4) atau /48 (IPv6), jadi satu kelas
 * dengan 40 HP dari WiFi kampus hanya butuh satu atau dua pemeriksaan.
 */
public class PemilikJaringan implements PencariPemilik {

    private static final String ALAMAT_LAYANAN = "https://stat.ripe.net/data/network-info/data.json?resource=";
    private static final Pattern POLA_NOMOR = Pattern.compile("\"asns\"\\s*:\\s*\\[\\s*\"?(\\d+)");
    private static final Pattern POLA_KOSONG = Pattern.compile("\"asns\"\\s*:\\s*\\[\\s*\\]");

    private final HttpClient klien = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    private final Map<String, String> simpanan = new ConcurrentHashMap<>();

    @Override
    public String nomorAs(String alamat) {
        String kunci = kunciSimpanan(alamat);
        String tersimpan = simpanan.get(kunci);
        if (tersimpan != null) {
            return tersimpan;
        }
        String nomor = periksa(alamat);
        // kegagalan (null) tidak disimpan, supaya HP berikutnya mencoba lagi
        if (nomor != null) {
            simpanan.put(kunci, nomor);
        }
        return nomor;
    }

    private String periksa(String alamat) {
        try {
            HttpRequest permintaan = HttpRequest.newBuilder(URI.create(ALAMAT_LAYANAN + URLEncoder.encode(alamat, StandardCharsets.UTF_8)))
                    .timeout(Duration.ofSeconds(5)).build();
            HttpResponse<String> jawaban = klien.send(permintaan, HttpResponse.BodyHandlers.ofString());
            return jawaban.statusCode() == 200 ? bacaNomor(jawaban.body()) : null;
        } catch (IOException e) {
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    /** @return nomor AS pertama, teks kosong jika daftarnya kosong, atau null jika jawabannya tidak dikenali */
    static String bacaNomor(String json) {
        Matcher pencocok = POLA_NOMOR.matcher(json);
        if (pencocok.find()) {
            return pencocok.group(1);
        }
        return POLA_KOSONG.matcher(json).find() ? "" : null;
    }

    /** 203.6.148.197 dan 203.6.148.20 berbagi simpanan; alamat IPv6 dipotong di bagian keempat (48 bit). */
    private static String kunciSimpanan(String alamat) {
        if (alamat.contains(":")) {
            String[] bagian = alamat.split(":", -1);
            return bagian.length > 3 ? bagian[0] + ":" + bagian[1] + ":" + bagian[2] : alamat;
        }
        int titikTerakhir = alamat.lastIndexOf('.');
        return titikTerakhir > 0 ? alamat.substring(0, titikTerakhir) : alamat;
    }
}
