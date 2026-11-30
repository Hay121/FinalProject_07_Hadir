package hadir.teks;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Format tanggal dan jam gaya Indonesia: "Senin, 16 November 2026" dan "07.42".
 */
public final class FormatWaktu {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TANGGAL_PANJANG = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", INDONESIA);
    private static final DateTimeFormatter TANGGAL_PENDEK = DateTimeFormatter.ofPattern("d MMM", INDONESIA);
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH.mm");

    private FormatWaktu() {
    }

    public static String tanggalPanjang(LocalDate tanggal) {
        return TANGGAL_PANJANG.format(tanggal);
    }

    public static String tanggalPendek(LocalDate tanggal) {
        return TANGGAL_PENDEK.format(tanggal);
    }

    public static String jam(LocalTime waktu) {
        return JAM.format(waktu);
    }

    public static String jam(LocalDateTime waktu) {
        return JAM.format(waktu);
    }
}
