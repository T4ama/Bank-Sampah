package model;

import exception.ValidasiException;

public class DetailSetoran {
    private final Sampah sampah;
    private final double berat;
    private final double hargaSatuan;
    private final double subtotal;

    public DetailSetoran(Sampah sampah, double berat) {
        if (sampah == null) throw new ValidasiException("Jenis sampah wajib dipilih.");
        if (berat <= 0) throw new ValidasiException("Berat sampah harus lebih dari 0.");
        this.sampah = sampah;
        this.berat = berat;
        this.hargaSatuan = sampah.getHargaPerKg();
        this.subtotal = hargaSatuan * berat;
    }

    public Sampah getSampah() {
        return sampah;
    }
    public double getBerat() {
        return berat;
    }
    public double getHargaSatuan() {
        return hargaSatuan;
    }
    public double getSubtotal() {
        return subtotal;
    }
}
