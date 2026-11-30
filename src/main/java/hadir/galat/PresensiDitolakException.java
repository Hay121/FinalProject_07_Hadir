package hadir.galat;

/**
 * Induk semua alasan presensi ditolak. Setiap alasan punya judul singkat dan penjelasan
 * yang langsung ditampilkan di HP mahasiswa, jadi kalimatnya ditulis untuk mereka.
 */
public abstract class PresensiDitolakException extends Exception {

    private final String judul;
    private final boolean bisaDicobaLagi;

    protected PresensiDitolakException(String judul, String penjelasan, boolean bisaDicobaLagi) {
        super(penjelasan);
        this.judul = judul;
        this.bisaDicobaLagi = bisaDicobaLagi;
    }

    public String getJudul() {
        return judul;
    }

    /** Benar jika mahasiswa cukup memperbaiki isian; salah jika harus memindai ulang atau berhenti. */
    public boolean isBisaDicobaLagi() {
        return bisaDicobaLagi;
    }
}
