package hadir.teks;

/**
 * Penyusun objek JSON kecil untuk jawaban server ke HP. Cukup untuk teks dan nilai benar/salah,
 * jadi tidak perlu library JSON tambahan.
 */
public final class Json {

    private final StringBuilder isi = new StringBuilder("{");

    public Json tambah(String kunci, String nilai) {
        pisahkan();
        isi.append('"').append(kunci).append("\":\"").append(amankan(nilai == null ? "" : nilai)).append('"');
        return this;
    }

    public Json tambah(String kunci, boolean nilai) {
        pisahkan();
        isi.append('"').append(kunci).append("\":").append(nilai);
        return this;
    }

    public String selesai() {
        return isi + "}";
    }

    private void pisahkan() {
        if (isi.length() > 1) {
            isi.append(',');
        }
    }

    /** Tanda < juga diubah, supaya teks JSON aman walaupun disisipkan ke halaman HTML. */
    static String amankan(String teks) {
        StringBuilder hasil = new StringBuilder();
        for (char huruf : teks.toCharArray()) {
            if (huruf == '"' || huruf == '\\') {
                hasil.append('\\').append(huruf);
            } else if (huruf < 0x20 || huruf == '<' || huruf == '>' || huruf == '&') {
                hasil.append(String.format("\\u%04x", (int) huruf));
            } else {
                hasil.append(huruf);
            }
        }
        return hasil.toString();
    }
}
