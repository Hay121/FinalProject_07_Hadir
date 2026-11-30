package hadir.teks;

import java.util.Locale;

/**
 * Mengubah NIM ke bentuk baku untuk dicocokkan: tanpa spasi, titik, atau tanda hubung, dalam huruf besar.
 * Dengan begitu "23.0512.1001", "23 0512 1001", dan "2305121001" dianggap sama.
 */
public final class Nim {

    private Nim() {
    }

    public static String baku(String nim) {
        if (nim == null) {
            return "";
        }
        return nim.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
    }
}
