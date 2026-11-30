package hadir.galat;

/**
 * Mahasiswa ini sudah tercatat hadir di pertemuan yang sama.
 */
public class SudahHadirException extends PresensiDitolakException {

    public SudahHadirException(String nama, String jam) {
        super("Sudah tercatat", nama + " sudah tercatat hadir pukul " + jam + ". Tidak perlu presensi lagi.", false);
    }
}
