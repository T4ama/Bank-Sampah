package model;

public class ItemSampah {
    private final Sampah sampah;
    private final double jumlah;

    public ItemSampah(Sampah sampah, double jumlah) {
        this.sampah = sampah;
        this.jumlah = jumlah;
    }

    public Sampah getSampah() {
        return sampah;
    }
    public double getJumlah() {
        return jumlah;
    }
}
