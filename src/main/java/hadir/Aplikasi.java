package hadir;

import java.nio.file.Path;
import java.nio.file.Paths;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import hadir.ui.JendelaUtama;
import hadir.ui.Tema;

/**
 * Titik masuk program: memasang tema, membuat jendela dosen di Event Dispatch Thread, lalu memuat data
 * dari folder Hadir di dalam folder pengguna.
 */
public final class Aplikasi {

    private Aplikasi() {
    }

    public static void main(String[] args) {
        boolean assertionAktif = false;
        // baris ini hanya dijalankan Java jika program dijalankan dengan -ea
        assert assertionAktif = true;
        System.out.println(assertionAktif ? "Assertion aktif (-ea)."
                : "Assertion tidak aktif. Jalankan dengan -ea untuk memeriksa invariant internal.");
        Thread.setDefaultUncaughtExceptionHandler((thread, galat) -> laporkanGalatTakTerduga(thread, galat));
        Path folderData = folderData();
        SwingUtilities.invokeLater(() -> {
            Tema.pasang();
            JendelaUtama jendela = new JendelaUtama(folderData);
            jendela.setVisible(true);
            jendela.muat(Paths.get("data"));
        });
    }

    /**
     * Data disimpan di folder Hadir di dalam folder pengguna, jadi tetap sama dari mana pun aplikasi
     * dijalankan. Lokasinya bisa diganti dengan -Dhadir.data=jalur, misalnya untuk pengujian.
     */
    private static Path folderData() {
        String jalurKhusus = System.getProperty("hadir.data");
        return jalurKhusus != null ? Paths.get(jalurKhusus) : Paths.get(System.getProperty("user.home"), "Hadir");
    }

    /** Galat yang lolos dari semua penanganan tetap ditampilkan, tidak hilang diam-diam di konsol. */
    private static void laporkanGalatTakTerduga(Thread thread, Throwable galat) {
        galat.printStackTrace();
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                "Terjadi kesalahan tak terduga di thread \"" + thread.getName() + "\": " + galat
                        + "\nData kelas yang terakhir tersimpan tetap aman di folder data.",
                "Kesalahan", JOptionPane.ERROR_MESSAGE));
    }
}
