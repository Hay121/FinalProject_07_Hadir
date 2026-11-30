package hadir.penyimpanan;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Menyalin data dari folder lama (folder "data" di tempat aplikasi dijalankan) ke folder tetap di folder
 * pengguna. Versi awal menyimpan di tempat aplikasi dijalankan, sehingga data seolah hilang saat aplikasi
 * dibuka dari tempat lain. Penyalinan hanya terjadi sekali, saat folder baru belum berisi kelas.
 */
public final class PemindahData {

    private PemindahData() {
    }

    /** @return true jika ada data lama yang disalin */
    public static boolean salinJikaPerlu(Path folderLama, Path folderBaru) throws IOException {
        Path kelasLama = folderLama.resolve("kelas");
        if (!Files.isDirectory(kelasLama) || Files.isDirectory(folderBaru.resolve("kelas"))
                || folderLama.toAbsolutePath().equals(folderBaru.toAbsolutePath())) {
            return false;
        }
        List<Path> daftarBerkas;
        try (Stream<Path> isi = Files.walk(folderLama)) {
            daftarBerkas = isi.filter(Files::isRegularFile).collect(Collectors.toList());
        }
        for (Path berkas : daftarBerkas) {
            Path tujuan = folderBaru.resolve(folderLama.relativize(berkas).toString());
            Files.createDirectories(tujuan.getParent());
            Files.copy(berkas, tujuan, StandardCopyOption.REPLACE_EXISTING);
        }
        return !daftarBerkas.isEmpty();
    }
}
