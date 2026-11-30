package hadir.galat;

/**
 * NIM yang diketik tidak ada di daftar peserta kelas. Biasanya salah ketik, jadi boleh dicoba lagi.
 */
public class NimTidakTerdaftarException extends PresensiDitolakException {

    public NimTidakTerdaftarException(String nimMasukan, String namaKelas) {
        super("NIM tidak terdaftar", "NIM " + nimMasukan.trim() + " tidak ada di kelas " + namaKelas
                + ". Periksa kembali NIM kamu, atau hubungi dosen jika kamu peserta kelas ini.", true);
    }
}
