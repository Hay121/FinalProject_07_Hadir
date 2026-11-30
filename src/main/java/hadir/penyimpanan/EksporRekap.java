package hadir.penyimpanan;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import hadir.model.Kehadiran;
import hadir.model.Kelas;
import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;
import hadir.teks.FormatWaktu;

/**
 * Menulis rekap kehadiran ke CSV yang langsung terbuka rapi di Excel: pemisah titik koma
 * dan tanda BOM, supaya nama berhuruf khusus terbaca benar.
 */
public final class EksporRekap {

    private EksporRekap() {
    }

    public static void tulis(Kelas kelas, Path tujuan) throws IOException {
        List<Pertemuan> daftarPertemuan = kelas.salinDaftarPertemuan();
        StringBuilder isi = new StringBuilder("\uFEFF");
        isi.append("NIM;Nama");
        for (Pertemuan pertemuan : daftarPertemuan) {
            isi.append(";P").append(pertemuan.getNomor()).append(' ').append(FormatWaktu.tanggalPendek(pertemuan.getTanggal()));
        }
        isi.append(";Hadir;Persentase\r\n");
        for (Mahasiswa mahasiswa : kelas.salinDaftarMahasiswa()) {
            isi.append(kutip(mahasiswa.getNim())).append(';').append(kutip(mahasiswa.getNama()));
            int hadir = 0;
            for (Pertemuan pertemuan : daftarPertemuan) {
                Kehadiran kehadiran = pertemuan.getKehadiran(mahasiswa.getKunci());
                isi.append(';').append(kehadiran == null ? "A" : kehadiran.getStatus().getSingkatan());
                hadir += kehadiran != null && kehadiran.getStatus().isDihitungHadir() ? 1 : 0;
            }
            isi.append(';').append(hadir).append(';')
                    .append(String.format(Locale.forLanguageTag("id-ID"), "%.0f%%", kelas.persenKehadiran(mahasiswa) * 100)).append("\r\n");
        }
        Files.writeString(tujuan, isi.toString(), StandardCharsets.UTF_8);
    }

    /** Nama yang berisi titik koma tetap utuh di satu kolom saat dibuka di Excel. */
    private static String kutip(String teks) {
        return "\"" + teks.replace("\"", "\"\"") + "\"";
    }
}
