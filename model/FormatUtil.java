package model;

import exception.ValidasiException;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class FormatUtil {
    public static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private static final NumberFormat NF = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
    private static final Set<String> SINGKATAN_WILAYAH = new HashSet<>(Arrays.asList(
            "DKI", "DIY", "DI", "NAD", "NTB", "NTT", "RT", "RW"
    ));

    static {
        NF.setMaximumFractionDigits(2);
    }

    private FormatUtil() {
    }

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

    public static String wajibIsi(String teks, String namaField) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new ValidasiException(namaField + " wajib diisi.");
        }
        return teks.trim();
    }

    public static String formatNamaWilayah(String teks) {
        if (teks == null) return "";
        String bersih = teks.trim().replaceAll("\\s+", " ");
        if (bersih.isEmpty()) return "";

        String[] kataArray = bersih.split(" ");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kataArray.length; i++) {
            if (i > 0) sb.append(' ');
            String kata = kataArray[i];
            String upper = kata.toUpperCase(Locale.ROOT);
            if (SINGKATAN_WILAYAH.contains(upper)) {
                sb.append(upper);
            } else {
                sb.append(kapitalisasiKata(kata));
            }
        }
        return sb.toString();
    }

    private static String kapitalisasiKata(String kata) {
        String[] bagianDash = kata.split("-", -1);
        for (int i = 0; i < bagianDash.length; i++) {
            String part = bagianDash[i];
            if (!part.isEmpty()) {
                bagianDash[i] = part.substring(0, 1).toUpperCase(Locale.ROOT)
                        + part.substring(1).toLowerCase(Locale.ROOT);
            }
        }
        return String.join("-", bagianDash);
    }

    public static double parseDouble(String teks, String namaField) {
        String t = wajibIsi(teks, namaField).replace(',', '.');
        double nilai;
        try {
            nilai = Double.parseDouble(t);
        } catch (NumberFormatException e) {
            throw new ValidasiException(namaField + " harus berupa angka yang valid.");
        }
        if (nilai <= 0) {
            throw new ValidasiException(namaField + " harus lebih besar dari 0.");
        }
        return nilai;
    }

    public static int parseInt(String teks, String namaField) {
        String t = wajibIsi(teks, namaField);
        int nilai;
        try {
            nilai = Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new ValidasiException(namaField + " harus berupa bilangan bulat positif.");
        }
        if (nilai <= 0) {
            throw new ValidasiException(namaField + " harus lebih besar dari 0.");
        }
        return nilai;
    }
}
