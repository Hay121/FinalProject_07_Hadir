package hadir.presensi;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pada mode internet, memeriksa apakah HP keluar ke internet lewat jaringan yang sama dengan laptop dosen.
 * Kampus bisa memakai beberapa blok alamat yang angkanya sama sekali berbeda (UNS memakai 103.23.224.x
 * dan 203.6.148.x), jadi pembanding utamanya adalah pemilik jaringan (nomor AS), bukan kemiripan alamat.
 * Blok yang sudah lolos diingat, sehingga HP berikutnya dari blok yang sama tidak perlu diperiksa lagi.
 */
public final class PenyaringAsal {

    private final PencariPemilik pencari;
    private final List<String> ringkasanLaptop = new ArrayList<>();
    private final Set<String> pemilikLaptop = new LinkedHashSet<>();
    private final Set<String> daftarBlok = ConcurrentHashMap.newKeySet();

    /**
     * Memeriksa pemilik setiap alamat laptop lewat jaringan, jadi dibuat di thread latar.
     *
     * @throws IllegalArgumentException jika tidak satu pun alamat laptop berupa alamat IP yang sah
     */
    public PenyaringAsal(Collection<String> alamatLaptop, PencariPemilik pencari) {
        this.pencari = pencari;
        for (String alamat : alamatLaptop) {
            String blok = blokJaringan(alamat);
            if (blok == null) {
                continue;
            }
            daftarBlok.add(blok);
            String nomor = pencari.nomorAs(alamat.trim());
            if (nomor != null && !nomor.isEmpty()) {
                pemilikLaptop.add(nomor);
            }
            ringkasanLaptop.add(alamat.trim() + (nomor == null || nomor.isEmpty() ? "" : " (AS" + nomor + ")"));
        }
        if (daftarBlok.isEmpty()) {
            throw new IllegalArgumentException("Alamat internet laptop tidak dikenali: " + alamatLaptop);
        }
    }

    /**
     * Tidak synchronized: pemeriksaan pemilik bisa butuh beberapa detik, dan HP lain tidak boleh ikut menunggu.
     * Kumpulan blok aman dibaca dan ditambah dari banyak thread sekaligus.
     */
    public boolean sejaringan(String alamatHp) {
        String blok = blokJaringan(alamatHp);
        if (blok == null) {
            return false;
        }
        if (daftarBlok.contains(blok)) {
            return true;
        }
        String nomor = pencari.nomorAs(alamatHp.trim());
        if (nomor != null && pemilikLaptop.contains(nomor)) {
            daftarBlok.add(blok);
            return true;
        }
        return false;
    }

    /** @return blok yang diterima dosen, misalnya "114.125.0.0/16", atau null jika alamatnya bukan alamat IP */
    public String terima(String alamatHp) {
        String blok = blokJaringan(alamatHp);
        if (blok != null) {
            daftarBlok.add(blok);
        }
        return blok;
    }

    /** Untuk ditampilkan di laptop, misalnya "103.23.224.198 (AS55684)". */
    public List<String> getRingkasanLaptop() {
        return new ArrayList<>(ringkasanLaptop);
    }

    public boolean isPemilikDiketahui() {
        return !pemilikLaptop.isEmpty();
    }

    /** @return blok jaringan sebuah alamat IP dalam bentuk teks, atau null jika teksnya bukan alamat IP */
    static String blokJaringan(String alamat) {
        // hanya angka, huruf heksa, titik, dan titik dua yang diterima, supaya teks lain tidak dicari sebagai nama situs
        if (alamat == null || !alamat.trim().matches("[0-9a-fA-F.:]{2,45}")) {
            return null;
        }
        try {
            byte[] isi = InetAddress.getByName(alamat.trim()).getAddress();
            int panjangAwalan = isi.length == 4 ? 2 : 6;
            byte[] awalan = new byte[isi.length];
            System.arraycopy(isi, 0, awalan, 0, panjangAwalan);
            String teks = InetAddress.getByAddress(awalan).getHostAddress();
            // 2001:df0:2a80:0:0:0:0:0 diringkas menjadi 2001:df0:2a80::
            return teks.replaceFirst("(:0)+$", "::") + "/" + panjangAwalan * 8;
        } catch (UnknownHostException e) {
            return null;
        }
    }
}
