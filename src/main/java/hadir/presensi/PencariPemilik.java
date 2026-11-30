package hadir.presensi;

/**
 * Sumber informasi pemilik jaringan (nomor AS) sebuah alamat internet. Dipisah sebagai interface supaya
 * PenyaringAsal tidak bergantung pada layanan tertentu, dan bisa diuji dengan pencari tiruan.
 */
public interface PencariPemilik {

    /** @return nomor AS pemilik alamat, misalnya "55684"; teks kosong jika tidak ada; null jika gagal diperiksa */
    String nomorAs(String alamat);
}
