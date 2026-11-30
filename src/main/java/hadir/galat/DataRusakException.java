package hadir.galat;

/**
 * Isi berkas data atau berkas impor tidak bisa dipahami. Pesannya menyebut nama berkas dan nomor baris.
 */
public class DataRusakException extends Exception {

    public DataRusakException(String namaBerkas, int nomorBaris, String alasan) {
        super(namaBerkas + " baris " + nomorBaris + ": " + alasan);
    }
}
