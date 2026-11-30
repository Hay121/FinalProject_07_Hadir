package hadir.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.EnumMap;
import java.util.Map;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

/**
 * Mengubah alamat presensi menjadi pola QR memakai library ZXing. Koreksi galat tingkat M
 * membuat QR tetap terbaca walau sebagian tertutup bayangan atau pantulan proyektor.
 */
public final class KodeQr {

    private KodeQr() {
    }

    /** @return pola kotak hitam-putih tanpa tepi; tepi putih digambar sendiri oleh penggambarnya */
    public static BitMatrix buat(String isi) {
        Map<EncodeHintType, Object> petunjuk = new EnumMap<>(EncodeHintType.class);
        petunjuk.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        petunjuk.put(EncodeHintType.MARGIN, 0);
        try {
            return new QRCodeWriter().encode(isi, BarcodeFormat.QR_CODE, 0, 0, petunjuk);
        } catch (WriterException e) {
            throw new IllegalArgumentException("Alamat terlalu panjang untuk kode QR.", e);
        }
    }

    /** Menggambar pola QR di kotak persegi, dengan ukuran setiap titik dibulatkan supaya tajam. */
    public static void gambar(Graphics2D g2, BitMatrix pola, int x, int y, int sisi, Color warna) {
        int jumlah = pola.getWidth();
        int titik = Math.max(1, sisi / jumlah);
        int geser = (sisi - titik * jumlah) / 2;
        g2.setColor(warna);
        for (int baris = 0; baris < jumlah; baris++) {
            for (int kolom = 0; kolom < jumlah; kolom++) {
                if (pola.get(kolom, baris)) {
                    g2.fillRect(x + geser + kolom * titik, y + geser + baris * titik, titik, titik);
                }
            }
        }
    }
}
