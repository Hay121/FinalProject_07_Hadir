package hadir.ui;

import java.io.IOException;
import java.util.Locale;

/**
 * Jalan pintas ke pengaturan Windows yang dibutuhkan presensi, yaitu halaman hotspot seluler.
 * Di sistem lain tombolnya tidak ditampilkan, karena alamat pengaturannya berbeda-beda.
 */
public final class PengaturanSistem {

    private PengaturanSistem() {
    }

    public static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    /** @return false jika halaman pengaturan tidak bisa dibuka */
    public static boolean bukaHotspot() {
        try {
            new ProcessBuilder("cmd", "/c", "start", "ms-settings:network-mobilehotspot").start();
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
