package hadir.teks;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Membaca isi formulir yang dikirim HP dalam bentuk "tiket=abc&nim=23%2E0512".
 */
public final class Formulir {

    private Formulir() {
    }

    /** @throws IllegalArgumentException jika ada penulisan persen yang rusak, misalnya "%G1" */
    public static Map<String, String> baca(String isi) {
        Map<String, String> hasil = new HashMap<>();
        if (isi == null || isi.isEmpty()) {
            return hasil;
        }
        for (String pasangan : isi.split("&")) {
            int sama = pasangan.indexOf('=');
            String kunci = sama < 0 ? pasangan : pasangan.substring(0, sama);
            String nilai = sama < 0 ? "" : pasangan.substring(sama + 1);
            hasil.put(URLDecoder.decode(kunci, StandardCharsets.UTF_8), URLDecoder.decode(nilai, StandardCharsets.UTF_8));
        }
        return hasil;
    }
}
