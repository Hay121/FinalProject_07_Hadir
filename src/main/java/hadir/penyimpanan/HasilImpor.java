package hadir.penyimpanan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ringkasan impor daftar mahasiswa: berapa yang masuk, berapa yang sudah ada, dan baris mana yang bermasalah.
 */
public final class HasilImpor {

    private int jumlahDitambah;
    private int jumlahGanda;
    private final List<String> daftarMasalah = new ArrayList<>();

    void tambahBerhasil() {
        jumlahDitambah++;
    }

    void tambahGanda() {
        jumlahGanda++;
    }

    void tambahMasalah(int nomorBaris, String alasan) {
        daftarMasalah.add("Baris " + nomorBaris + ": " + alasan);
    }

    public int getJumlahDitambah() {
        return jumlahDitambah;
    }

    public int getJumlahGanda() {
        return jumlahGanda;
    }

    public List<String> getDaftarMasalah() {
        return Collections.unmodifiableList(daftarMasalah);
    }
}
