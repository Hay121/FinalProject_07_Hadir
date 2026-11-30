package hadir.penyimpanan;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import hadir.galat.DataRusakException;
import hadir.model.Kelas;
import hadir.model.Mahasiswa;

/**
 * Memasukkan banyak mahasiswa sekaligus, dari berkas CSV atau dari teks yang ditempel (misalnya dua kolom
 * yang disalin dari Excel). Jika baris pertama berisi judul seperti "NIM" dan "Nama", kolomnya dicari
 * berdasarkan judul itu; jika tidak, kolom pertama dianggap NIM dan kolom kedua nama.
 */
public final class ImporMahasiswa {

    private ImporMahasiswa() {
    }

    public static HasilImpor impor(Path berkas, Kelas kelas) throws IOException, DataRusakException {
        return imporIsi(Files.readAllBytes(berkas), berkas.getFileName().toString(), kelas);
    }

    public static HasilImpor imporTeks(String teks, Kelas kelas) throws DataRusakException {
        return imporIsi(teks.getBytes(StandardCharsets.UTF_8), "Teks yang ditempel", kelas);
    }

    private static HasilImpor imporIsi(byte[] isi, String namaSumber, Kelas kelas) throws DataRusakException {
        List<List<String>> baris = PembacaCsv.baca(isi);
        for (int i = 0; i < baris.size(); i++) {
            baris.set(i, pisahJikaSatuKolom(baris.get(i)));
        }
        int pertama = barisBerisiPertama(baris, namaSumber);
        int[] kolom = cariKolom(baris.get(pertama));
        boolean adaJudul = kolom != null;
        if (!adaJudul) {
            kolom = new int[] {0, 1};
        }
        HasilImpor hasil = new HasilImpor();
        for (int i = adaJudul ? pertama + 1 : pertama; i < baris.size(); i++) {
            bacaSatuBaris(baris.get(i), i + 1, kolom, kelas, hasil);
        }
        if (hasil.getJumlahDitambah() == 0 && hasil.getJumlahGanda() == 0) {
            throw new DataRusakException(namaSumber, pertama + 1,
                    "tidak ada baris berisi NIM dan nama. Setiap baris harus berisi NIM, lalu nama.");
        }
        return hasil;
    }

    /** Baris tanpa pemisah seperti "2305121001 Rina Aprilia" dipecah di spasi pertama: NIM, lalu nama. */
    private static List<String> pisahJikaSatuKolom(List<String> isi) {
        if (isi.size() == 1 && isi.get(0).trim().matches("\\S+\\s+\\S.*")) {
            return Arrays.asList(isi.get(0).trim().split("\\s+", 2));
        }
        return isi;
    }

    private static int barisBerisiPertama(List<List<String>> baris, String namaSumber) throws DataRusakException {
        for (int i = 0; i < baris.size(); i++) {
            if (!String.join("", baris.get(i)).isBlank()) {
                return i;
            }
        }
        throw new DataRusakException(namaSumber, 1, "isinya kosong.");
    }

    /** @return indeks kolom NIM dan nama, atau null jika baris ini bukan baris judul */
    private static int[] cariKolom(List<String> judul) {
        int nim = -1;
        int nama = -1;
        for (int i = 0; i < judul.size(); i++) {
            String teks = judul.get(i).toLowerCase(Locale.ROOT);
            if (nim < 0 && (teks.equals("nim") || teks.contains("nomor induk"))) {
                nim = i;
            } else if (nama < 0 && teks.startsWith("nama")) {
                nama = i;
            }
        }
        return nim >= 0 && nama >= 0 ? new int[] {nim, nama} : null;
    }

    private static void bacaSatuBaris(List<String> isi, int nomorBaris, int[] kolom, Kelas kelas, HasilImpor hasil) {
        if (String.join("", isi).isBlank()) {
            return;
        }
        String nim = kolom[0] < isi.size() ? isi.get(kolom[0]) : "";
        String nama = kolom[1] < isi.size() ? isi.get(kolom[1]) : "";
        try {
            if (kelas.tambahMahasiswa(new Mahasiswa(nim, nama))) {
                hasil.tambahBerhasil();
            } else {
                hasil.tambahGanda();
            }
        } catch (IllegalArgumentException e) {
            hasil.tambahMasalah(nomorBaris, e.getMessage());
        }
    }
}
