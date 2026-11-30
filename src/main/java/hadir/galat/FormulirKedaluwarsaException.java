package hadir.galat;

/**
 * Formulir presensi hanya berlaku dua menit sejak dibuka, dan hanya dari HP yang membukanya.
 */
public class FormulirKedaluwarsaException extends PresensiDitolakException {

    public FormulirKedaluwarsaException() {
        super("Formulir kedaluwarsa", "Formulir presensi hanya berlaku 2 menit. Pindai ulang kode di layar kelas.", false);
    }
}
