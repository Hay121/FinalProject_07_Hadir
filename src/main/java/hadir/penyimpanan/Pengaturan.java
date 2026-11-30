package hadir.penyimpanan;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import hadir.server.ServerPresensi;

/**
 * Pengaturan aplikasi di data/pengaturan.properties. Nilai yang rusak atau di luar batas
 * diganti nilai bawaan dan dilaporkan, supaya aplikasi tetap bisa dibuka.
 */
public class Pengaturan {

    private static final String PORT = "server.port";
    private static final String BATAS_TERLAMBAT = "presensi.batas.terlambat.menit";
    private static final String LAMA_KODE = "presensi.kode.detik";
    private static final String SUARA = "suara.aktif";
    private static final String ALAMAT = "jaringan.alamat";
    private static final String BATASI_JARINGAN = "internet.batasi.jaringan";

    private final Path berkas;
    private final List<String> daftarPeringatan = new ArrayList<>();
    private int port = ServerPresensi.PORT_BAWAAN;
    private int batasTerlambatMenit = 15;
    private int lamaKodeDetik = 30;
    private boolean suaraAktif = true;
    private String alamatTerpilih = "";
    private boolean batasiJaringan = true;

    public Pengaturan(Path folderData) {
        this.berkas = folderData.resolve("pengaturan.properties");
    }

    public void muat() throws IOException {
        daftarPeringatan.clear();
        if (!Files.exists(berkas)) {
            return;
        }
        Properties nilai = new Properties();
        try (Reader pembaca = Files.newBufferedReader(berkas, StandardCharsets.UTF_8)) {
            nilai.load(pembaca);
        }
        port = bacaAngka(nilai, PORT, port, 1024, 65535);
        batasTerlambatMenit = bacaAngka(nilai, BATAS_TERLAMBAT, batasTerlambatMenit, 0, 180);
        lamaKodeDetik = bacaAngka(nilai, LAMA_KODE, lamaKodeDetik, 10, 120);
        suaraAktif = !"false".equalsIgnoreCase(nilai.getProperty(SUARA, "true").trim());
        alamatTerpilih = nilai.getProperty(ALAMAT, "").trim();
        batasiJaringan = !"false".equalsIgnoreCase(nilai.getProperty(BATASI_JARINGAN, "true").trim());
    }

    private int bacaAngka(Properties nilai, String kunci, int bawaan, int terkecil, int terbesar) {
        String teks = nilai.getProperty(kunci);
        if (teks == null) {
            return bawaan;
        }
        try {
            int angka = Integer.parseInt(teks.trim());
            if (angka >= terkecil && angka <= terbesar) {
                return angka;
            }
        } catch (NumberFormatException e) {
            // dilaporkan di bawah bersama nilai di luar batas
        }
        daftarPeringatan.add("Pengaturan " + kunci + "=" + teks + " tidak sah (harus " + terkecil + " sampai " + terbesar
                + "), jadi dipakai nilai bawaan " + bawaan + ".");
        return bawaan;
    }

    public void simpan() throws IOException {
        Files.createDirectories(berkas.getParent());
        Properties nilai = new Properties();
        nilai.setProperty(PORT, String.valueOf(port));
        nilai.setProperty(BATAS_TERLAMBAT, String.valueOf(batasTerlambatMenit));
        nilai.setProperty(LAMA_KODE, String.valueOf(lamaKodeDetik));
        nilai.setProperty(SUARA, String.valueOf(suaraAktif));
        nilai.setProperty(ALAMAT, alamatTerpilih);
        nilai.setProperty(BATASI_JARINGAN, String.valueOf(batasiJaringan));
        try (Writer penulis = Files.newBufferedWriter(berkas, StandardCharsets.UTF_8)) {
            nilai.store(penulis, "Pengaturan aplikasi Hadir");
        }
    }

    public List<String> getDaftarPeringatan() {
        return new ArrayList<>(daftarPeringatan);
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public int getBatasTerlambatMenit() {
        return batasTerlambatMenit;
    }

    public void setBatasTerlambatMenit(int batasTerlambatMenit) {
        this.batasTerlambatMenit = batasTerlambatMenit;
    }

    public int getLamaKodeDetik() {
        return lamaKodeDetik;
    }

    public void setLamaKodeDetik(int lamaKodeDetik) {
        this.lamaKodeDetik = lamaKodeDetik;
    }

    public boolean isSuaraAktif() {
        return suaraAktif;
    }

    public void setSuaraAktif(boolean suaraAktif) {
        this.suaraAktif = suaraAktif;
    }

    /** Pada mode internet: hanya terima HP yang keluar ke internet lewat jaringan yang sama dengan laptop. */
    public boolean isBatasiJaringan() {
        return batasiJaringan;
    }

    public void setBatasiJaringan(boolean batasiJaringan) {
        this.batasiJaringan = batasiJaringan;
    }

    public String getAlamatTerpilih() {
        return alamatTerpilih;
    }

    public void setAlamatTerpilih(String alamatTerpilih) {
        this.alamatTerpilih = alamatTerpilih == null ? "" : alamatTerpilih;
    }
}
