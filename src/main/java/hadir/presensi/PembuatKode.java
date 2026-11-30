package hadir.presensi;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import hadir.galat.KodeKedaluwarsaException;
import hadir.galat.KodeTidakSahException;

/**
 * Membuat dan memeriksa kode QR yang berganti berkala (bawaan 30 detik). Kode berisi nomor slot waktu
 * dan tanda tangan HMAC-SHA256 dengan kunci rahasia sesi, jadi tidak bisa ditebak atau diubah.
 */
public final class PembuatKode {

    /** Kode yang baru saja berganti masih diterima selama tenggang ini, untuk yang memindai di detik terakhir. */
    public static final long TENGGANG_MS = 10_000;
    private static final String ALGORITMA = "HmacSHA256";

    private final String idSesi;
    private final byte[] rahasia;
    private final long lamaSlotMs;

    public PembuatKode(String idSesi, int lamaKodeDetik) {
        if (lamaKodeDetik < 10 || lamaKodeDetik > 120) {
            throw new IllegalArgumentException("Lama kode QR harus 10 sampai 120 detik.");
        }
        this.idSesi = idSesi;
        this.lamaSlotMs = lamaKodeDetik * 1000L;
        this.rahasia = new byte[32];
        new SecureRandom().nextBytes(rahasia);
    }

    public long getLamaSlotMs() {
        return lamaSlotMs;
    }

    private long slotUntuk(long waktuMilis) {
        return waktuMilis / lamaSlotMs;
    }

    /** Contoh kode: "1x2kq9w-Hk3vA0bZ_qLm8PtE"; bagian depan nomor slot dalam basis 36. */
    public String kodeUntuk(long waktuMilis) {
        long slot = slotUntuk(waktuMilis);
        return Long.toString(slot, 36) + "-" + tanda(slot);
    }

    /** Kode berlaku selama slotnya, ditambah tenggang 10 detik setelah kode berikutnya muncul. */
    public void periksa(String kode, long waktuMilis) throws KodeTidakSahException, KodeKedaluwarsaException {
        int pemisah = kode == null ? -1 : kode.indexOf('-');
        if (pemisah <= 0 || kode.length() > 64) {
            throw new KodeTidakSahException();
        }
        long slot;
        try {
            slot = Long.parseLong(kode.substring(0, pemisah), 36);
        } catch (NumberFormatException e) {
            throw new KodeTidakSahException();
        }
        byte[] tandaBenar = tanda(slot).getBytes(StandardCharsets.US_ASCII);
        byte[] tandaKode = kode.substring(pemisah + 1).getBytes(StandardCharsets.US_ASCII);
        // pembanding waktu-tetap, supaya tanda tangan tidak bisa ditebak dari lamanya jawaban
        if (!MessageDigest.isEqual(tandaBenar, tandaKode)) {
            throw new KodeTidakSahException();
        }
        long selisih = slotUntuk(waktuMilis) - slot;
        if (selisih < 0) {
            throw new KodeTidakSahException();
        }
        boolean dalamTenggang = selisih == 1 && waktuMilis % lamaSlotMs < TENGGANG_MS;
        if (selisih > 0 && !dalamTenggang) {
            throw new KodeKedaluwarsaException();
        }
    }

    private String tanda(long slot) {
        try {
            Mac mac = Mac.getInstance(ALGORITMA);
            mac.init(new SecretKeySpec(rahasia, ALGORITMA));
            byte[] hasil = mac.doFinal((idSesi + ":" + slot).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(Arrays.copyOf(hasil, 12));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 tidak tersedia di Java ini.", e);
        }
    }
}
