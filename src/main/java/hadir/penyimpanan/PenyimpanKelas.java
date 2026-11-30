package hadir.penyimpanan;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import hadir.galat.DataRusakException;
import hadir.model.CaraPencatatan;
import hadir.model.Kehadiran;
import hadir.model.Kelas;
import hadir.model.Mahasiswa;
import hadir.model.Pertemuan;
import hadir.model.StatusKehadiran;

/**
 * Menyimpan setiap kelas ke satu berkas teks bertab di folder data/kelas. Berkas ditulis ke berkas
 * sementara lalu diganti sekaligus, jadi listrik padam saat menyimpan tidak merusak data lama.
 */
public class PenyimpanKelas {

    private final Path folder;
    private final List<String> daftarPeringatan = new ArrayList<>();

    public PenyimpanKelas(Path folderData) {
        this.folder = folderData.resolve("kelas");
    }

    public synchronized void simpan(Kelas kelas) throws IOException {
        Files.createDirectories(folder);
        Path tujuan = folder.resolve(kelas.getKode() + ".txt");
        Path sementara = folder.resolve(kelas.getKode() + ".txt.tmp");
        try (BufferedWriter penulis = Files.newBufferedWriter(sementara, StandardCharsets.UTF_8)) {
            penulis.write("# Data kelas aplikasi Hadir. Berkas teks bertab; sebaiknya tidak diubah dengan tangan.\n");
            penulis.write(gabung("KELAS", kelas.getKode(), kelas.getNama()));
            for (Mahasiswa mahasiswa : kelas.salinDaftarMahasiswa()) {
                penulis.write(gabung("MAHASISWA", mahasiswa.getNim(), mahasiswa.getNama()));
            }
            for (Pertemuan pertemuan : kelas.salinDaftarPertemuan()) {
                tulisPertemuan(penulis, pertemuan);
            }
        }
        Files.move(sementara, tujuan, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    private static void tulisPertemuan(BufferedWriter penulis, Pertemuan pertemuan) throws IOException {
        String nomor = String.valueOf(pertemuan.getNomor());
        penulis.write(gabung("PERTEMUAN", nomor, pertemuan.getTanggal().toString(), pertemuan.getJamMulai().toString(),
                String.valueOf(pertemuan.getBatasTerlambatMenit()), pertemuan.getTopik()));
        for (Kehadiran kehadiran : pertemuan.salinDaftarKehadiran()) {
            penulis.write(gabung("KEHADIRAN", nomor, kehadiran.getKunciNim(), kehadiran.getStatus().name(),
                    kehadiran.getWaktu().toString(), kehadiran.getCara().name()));
        }
    }

    /** Tab dan baris baru di dalam isian diganti spasi, supaya tidak merusak susunan kolom. */
    private static String gabung(String... kolom) {
        StringBuilder baris = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            baris.append(i == 0 ? "" : "\t").append(kolom[i].replaceAll("[\\t\\r\\n]+", " "));
        }
        return baris.append('\n').toString();
    }

    /** Dipakai saat kelas dihapus, atau kodenya diganti sehingga berkas lamanya tidak dipakai lagi. */
    public synchronized void hapusBerkas(String kodeKelas) throws IOException {
        Files.deleteIfExists(folder.resolve(kodeKelas + ".txt"));
    }

    /** Berkas yang rusak diganti nama menjadi .rusak dan dilaporkan, kelas lain tetap dimuat. */
    public synchronized List<Kelas> muatSemua() throws IOException {
        daftarPeringatan.clear();
        List<Kelas> hasil = new ArrayList<>();
        if (!Files.isDirectory(folder)) {
            return hasil;
        }
        try (DirectoryStream<Path> isiFolder = Files.newDirectoryStream(folder, "*.txt")) {
            for (Path berkas : isiFolder) {
                try {
                    hasil.add(baca(berkas));
                } catch (DataRusakException e) {
                    Path cadangan = berkas.resolveSibling(berkas.getFileName() + ".rusak");
                    Files.move(berkas, cadangan, StandardCopyOption.REPLACE_EXISTING);
                    daftarPeringatan.add(e.getMessage() + " Berkasnya disimpan sebagai " + cadangan.getFileName() + ".");
                }
            }
        }
        hasil.sort((a, b) -> a.getNama().compareToIgnoreCase(b.getNama()));
        return hasil;
    }

    public synchronized List<String> getDaftarPeringatan() {
        return new ArrayList<>(daftarPeringatan);
    }

    static Kelas baca(Path berkas) throws IOException, DataRusakException {
        List<String> baris = Files.readAllLines(berkas, StandardCharsets.UTF_8);
        String nama = berkas.getFileName().toString();
        Kelas kelas = null;
        for (int i = 0; i < baris.size(); i++) {
            if (baris.get(i).isBlank() || baris.get(i).startsWith("#")) {
                continue;
            }
            try {
                kelas = bacaBaris(baris.get(i).split("\t", -1), kelas);
            } catch (IllegalArgumentException | DateTimeParseException | IndexOutOfBoundsException e) {
                throw new DataRusakException(nama, i + 1, e.getMessage());
            }
        }
        if (kelas == null) {
            throw new DataRusakException(nama, 1, "tidak ada baris KELAS.");
        }
        return kelas;
    }

    private static Kelas bacaBaris(String[] kolom, Kelas kelas) {
        if (kolom[0].equals("KELAS")) {
            return new Kelas(kolom[1], kolom[2]);
        }
        if (kelas == null) {
            throw new IllegalArgumentException("baris " + kolom[0] + " muncul sebelum baris KELAS.");
        }
        switch (kolom[0]) {
            case "MAHASISWA":
                kelas.tambahMahasiswa(new Mahasiswa(kolom[1], kolom[2]));
                break;
            case "PERTEMUAN":
                kelas.tambahPertemuan(new Pertemuan(angka(kolom[1]), LocalDate.parse(kolom[2]), LocalTime.parse(kolom[3]),
                        kolom[5], angka(kolom[4])));
                break;
            case "KEHADIRAN":
                bacaKehadiran(kolom, kelas);
                break;
            default:
                throw new IllegalArgumentException("jenis baris \"" + kolom[0] + "\" tidak dikenal.");
        }
        return kelas;
    }

    private static void bacaKehadiran(String[] kolom, Kelas kelas) {
        List<Pertemuan> daftar = kelas.salinDaftarPertemuan();
        int nomor = angka(kolom[1]);
        if (nomor < 1 || nomor > daftar.size()) {
            throw new IllegalArgumentException("kehadiran untuk pertemuan ke-" + nomor + " yang tidak ada.");
        }
        Kehadiran kehadiran = new Kehadiran(kolom[2], StatusKehadiran.valueOf(kolom[3]), LocalDateTime.parse(kolom[4]),
                CaraPencatatan.valueOf(kolom[5]));
        daftar.get(nomor - 1).catat(kehadiran);
    }

    private static int angka(String teks) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + teks + "\" seharusnya bilangan bulat.");
        }
    }
}
