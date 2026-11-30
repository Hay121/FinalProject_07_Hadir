package hadir.galat;

/**
 * Kode QR yang dibuka sudah berganti dan tenggangnya habis, misalnya foto QR yang dikirim lewat grup.
 */
public class KodeKedaluwarsaException extends PresensiDitolakException {

    public KodeKedaluwarsaException() {
        super("Kode QR sudah berganti", "Kode yang kamu buka sudah tidak berlaku. Pindai ulang kode yang sekarang tampil di layar kelas.", false);
    }
}
