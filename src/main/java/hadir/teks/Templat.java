package hadir.teks;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Mengisi templat HTML: setiap {{nama}} diganti nilainya yang sudah diamankan untuk HTML,
 * supaya nama kelas atau topik berisi tanda < tidak bisa menyisipkan kode ke halaman HP.
 */
public final class Templat {

    private static final Pattern PENANDA = Pattern.compile("\\{\\{(\\w+)\\}\\}");

    private Templat() {
    }

    public static String isi(String templat, Map<String, String> nilai) {
        Matcher pencocok = PENANDA.matcher(templat);
        StringBuilder hasil = new StringBuilder();
        while (pencocok.find()) {
            String kunci = pencocok.group(1);
            if (!nilai.containsKey(kunci)) {
                throw new IllegalArgumentException("Templat butuh nilai untuk {{" + kunci + "}}.");
            }
            pencocok.appendReplacement(hasil, Matcher.quoteReplacement(amankanHtml(nilai.get(kunci))));
        }
        pencocok.appendTail(hasil);
        return hasil.toString();
    }

    public static String amankanHtml(String teks) {
        return teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
