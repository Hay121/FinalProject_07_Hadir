package hadir.galat;

/**
 * Pada mode internet, HP tidak keluar ke internet lewat jaringan yang sama dengan laptop dosen,
 * misalnya memakai data seluler, VPN, atau WiFi rumah. Alamat HP ikut dibawa supaya dosen bisa
 * melihatnya dan, jika HP itu memang di kampus, menerima jaringannya.
 */
public class LuarJaringanException extends PresensiDitolakException {

    private final String alamatHp;

    public LuarJaringanException(String alamatHp) {
        super("Di luar jaringan kelas", "HP ini keluar ke internet lewat jaringan lain (alamat " + alamatHp + "), bukan jaringan "
                + "yang sama dengan laptop dosen. Pastikan HP sudah login ke WiFi kampus, matikan data seluler dan VPN, "
                + "lalu pindai ulang kode di layar kelas.", false);
        this.alamatHp = alamatHp;
    }

    public String getAlamatHp() {
        return alamatHp;
    }
}
