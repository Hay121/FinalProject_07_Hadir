package hadir.presensi;

/**
 * Izin mengisi formulir presensi yang diberikan saat kode QR yang masih berlaku dibuka.
 * Terikat pada satu HP dan berlaku dua menit, supaya mahasiswa tidak terburu-buru mengetik NIM.
 */
public final class TiketFormulir {

    private final String id;
    private final String perangkat;
    private final long berlakuSampai;

    public TiketFormulir(String id, String perangkat, long berlakuSampai) {
        this.id = id;
        this.perangkat = perangkat;
        this.berlakuSampai = berlakuSampai;
    }

    public boolean isBerlakuUntuk(String perangkatPengirim, long waktuMilis) {
        return perangkat.equals(perangkatPengirim) && waktuMilis <= berlakuSampai;
    }

    public boolean isKedaluwarsa(long waktuMilis) {
        return waktuMilis > berlakuSampai;
    }

    public String getPerangkat() {
        return perangkat;
    }

    public String getId() {
        return id;
    }
}
