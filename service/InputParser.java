package service;

import exception.ValidasiException;

public final class InputParser {
    private InputParser() { }

    public static String wajibIsi(String teks, String namaField) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new ValidasiException(namaField + " wajib diisi.");
        }
        return teks.trim();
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
