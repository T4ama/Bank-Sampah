package model;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatUtil {
    public static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final NumberFormat NF = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));

    static {
        NF.setMaximumFractionDigits(2);
    }

    private FormatUtil() { }

    public static String rp(double nilai) {
        return "Rp " + NF.format(nilai);
    }

    public static String kg(double nilai) {
        return NF.format(nilai) + " kg";
    }

    public static String angka(double nilai) {
        return NF.format(nilai);
    }

    public static String satuan(double nilai, String satuan) {
        String s = (satuan == null || satuan.trim().isEmpty()) ? "kg" : satuan.trim();
        return NF.format(nilai) + " " + s;
    }
}
