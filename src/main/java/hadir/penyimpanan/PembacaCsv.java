package hadir.penyimpanan;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Membaca berkas CSV dari Excel atau Google Sheets. Pemisahnya dikenali sendiri (koma, titik koma,
 * atau tab), isian bertanda kutip boleh berisi pemisah, dan berkas UTF-8 maupun ANSI sama-sama terbaca.
 */
public final class PembacaCsv {

    private PembacaCsv() {
    }

    /** @return setiap baris sebagai daftar kolom; baris kosong tetap ada supaya nomor baris tetap benar */
    public static List<List<String>> baca(byte[] isiBerkas) {
        String teks = keTeks(isiBerkas);
        if (teks.startsWith("\uFEFF")) {
            teks = teks.substring(1);
        }
        String[] baris = teks.split("\r\n|\n|\r", -1);
        char pemisah = tebakPemisah(baris);
        List<List<String>> hasil = new ArrayList<>();
        for (String satuBaris : baris) {
            hasil.add(pisahKolom(satuBaris, pemisah));
        }
        return hasil;
    }

    /** Excel di Windows kadang menyimpan CSV dalam ANSI, bukan UTF-8; dicoba UTF-8 dulu secara ketat. */
    private static String keTeks(byte[] isi) {
        try {
            return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(isi)).toString();
        } catch (CharacterCodingException e) {
            return new String(isi, Charset.forName("windows-1252"));
        }
    }

    /** Pemisah yang paling sering muncul di baris pertama yang berisi; Excel berbahasa Indonesia memakai titik koma. */
    private static char tebakPemisah(String[] baris) {
        for (String satuBaris : baris) {
            if (!satuBaris.isBlank()) {
                long titikKoma = satuBaris.chars().filter(c -> c == ';').count();
                long koma = satuBaris.chars().filter(c -> c == ',').count();
                long tab = satuBaris.chars().filter(c -> c == '\t').count();
                if (tab > koma && tab > titikKoma) {
                    return '\t';
                }
                return titikKoma > koma ? ';' : ',';
            }
        }
        return ',';
    }

    static List<String> pisahKolom(String baris, char pemisah) {
        List<String> kolom = new ArrayList<>();
        StringBuilder isi = new StringBuilder();
        boolean dalamKutip = false;
        for (int i = 0; i < baris.length(); i++) {
            char huruf = baris.charAt(i);
            if (huruf == '"' && dalamKutip && i + 1 < baris.length() && baris.charAt(i + 1) == '"') {
                isi.append('"');
                i++;
            } else if (huruf == '"') {
                dalamKutip = !dalamKutip;
            } else if (huruf == pemisah && !dalamKutip) {
                kolom.add(isi.toString().trim());
                isi.setLength(0);
            } else {
                isi.append(huruf);
            }
        }
        kolom.add(isi.toString().trim());
        return kolom;
    }
}
