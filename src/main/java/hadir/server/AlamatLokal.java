package hadir.server;

/**
 * Satu alamat IPv4 laptop di jaringan lokal beserta nama adaptornya, misalnya 192.168.1.7 di Wi-Fi.
 */
public final class AlamatLokal {

    private static final String TANDA_INTERNET = "internet";

    private final String alamat;
    private final String namaAdaptor;
    private final int peringkat;

    public AlamatLokal(String alamat, String namaAdaptor, int peringkat) {
        this.alamat = alamat;
        this.namaAdaptor = namaAdaptor;
        this.peringkat = peringkat;
    }

    public String getAlamat() {
        return alamat;
    }

    /** Semakin kecil semakin mungkin dipakai HP: hotspot laptop, lalu Wi-Fi, kabel, dan terakhir adaptor virtual. */
    public int getPeringkat() {
        return peringkat;
    }

    /** Pilihan khusus: presensi dilewatkan internet, bukan langsung ke alamat laptop di jaringan. */
    public static AlamatLokal lewatInternet() {
        return new AlamatLokal(TANDA_INTERNET, "untuk WiFi kampus atau SSO", 8);
    }

    public boolean isLewatInternet() {
        return alamat.equals(TANDA_INTERNET);
    }

    @Override
    public String toString() {
        return (isLewatInternet() ? "Lewat internet" : alamat) + "  (" + namaAdaptor + ")";
    }
}
