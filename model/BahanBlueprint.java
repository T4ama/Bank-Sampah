package model;

import exception.ValidasiException;

public class BahanBlueprint {
    private final String namaSampah;
    private final double jumlahPerUnit;
    private final String satuan;

    public BahanBlueprint(String namaSampah, double jumlahPerUnit, String satuan) {
        if (namaSampah == null || namaSampah.trim().isEmpty()) {
            throw new ValidasiException("Nama bahan baku blueprint wajib diisi.");
        }
        if (jumlahPerUnit <= 0) {
            throw new ValidasiException("Jumlah kebutuhan bahan baku harus lebih dari 0.");
        }
        this.namaSampah = namaSampah.trim();
        this.jumlahPerUnit = jumlahPerUnit;
        this.satuan = (satuan == null || satuan.trim().isEmpty()) ? "kg" : satuan.trim().toLowerCase();
    }

    public String getNamaSampah() {
        return namaSampah;
    }
    public double getJumlahPerUnit() {
        return jumlahPerUnit;
    }
    public String getSatuan() {
        return satuan;
    }

    public double keSatuanStok(Sampah sampah) {
        String satuanStok = (sampah != null && sampah.getSatuan() != null) ? sampah.getSatuan().toLowerCase() : "kg";
        if ("gram".equals(satuan) && "kg".equals(satuanStok)) return jumlahPerUnit / 1000.0;
        if ("kg".equals(satuan) && "gram".equals(satuanStok)) return jumlahPerUnit * 1000.0;
        return jumlahPerUnit;
    }
}
