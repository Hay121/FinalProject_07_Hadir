package hadir.model;

import hadir.teks.Nim;

/**
 * Seorang mahasiswa peserta kelas. NIM disimpan dua kali: seperti yang ditulis
 * (untuk ditampilkan) dan dalam bentuk baku (untuk dicocokkan).
 */
public final class Mahasiswa {

    private final String nim;
    private final String kunci;
    private final String nama;

    public Mahasiswa(String nim, String nama) {
        if (nim == null || Nim.baku(nim).isEmpty()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        this.nim = nim.trim();
        this.kunci = Nim.baku(nim);
        this.nama = nama.trim().replaceAll("\\s+", " ");
    }

    public String getNim() {
        return nim;
    }

    /** NIM tanpa spasi, titik, atau tanda hubung dan dalam huruf besar, dipakai untuk mencocokkan. */
    public String getKunci() {
        return kunci;
    }

    public String getNama() {
        return nama;
    }

    /** Dua huruf untuk lingkaran nama, misalnya "Rina Aprilia" menjadi "RA". */
    public String getInisial() {
        String[] bagian = nama.split(" ");
        String inisial = bagian[0].substring(0, 1);
        if (bagian.length > 1) {
            inisial += bagian[bagian.length - 1].substring(0, 1);
        }
        return inisial.toUpperCase();
    }
}
