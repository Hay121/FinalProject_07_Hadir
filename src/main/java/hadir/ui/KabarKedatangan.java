package hadir.ui;

/**
 * Satu baris di daftar "Baru saja" layar proyektor: mahasiswa yang tercatat, atau presensi yang ditolak.
 */
public final class KabarKedatangan {

    public enum Jenis { TEPAT_WAKTU, TERLAMBAT, DITOLAK }

    private final Jenis jenis;
    private final String inisial;
    private final String judul;
    private final String jam;
    private final String keterangan;
    private final long waktuMuncul = System.nanoTime();

    public KabarKedatangan(Jenis jenis, String inisial, String judul, String jam, String keterangan) {
        this.jenis = jenis;
        this.inisial = inisial;
        this.judul = judul;
        this.jam = jam;
        this.keterangan = keterangan;
    }

    public Jenis getJenis() {
        return jenis;
    }

    public String getInisial() {
        return inisial;
    }

    public String getJudul() {
        return judul;
    }

    public String getJam() {
        return jam;
    }

    public String getKeterangan() {
        return keterangan;
    }

    /** Detik sejak baris ini muncul, untuk sorotan yang memudar. */
    public double getUmurDetik() {
        return (System.nanoTime() - waktuMuncul) / 1e9;
    }
}
