package model;

import exception.StokTidakCukupException;
import exception.ValidasiException;

public class Sampah {
    private int idSampah;
    private String namaSampah;
    private String kategori;
    private String satuan;
    private double hargaPerKg;
    private double stokTersedia;
    private double stokMinimum;

    public Sampah(int idSampah, String namaSampah, double hargaPerKg, double stokTersedia) {
        this(idSampah, namaSampah, "Umum", "kg", hargaPerKg, stokTersedia, 5.0);
    }

    public Sampah(int idSampah, String namaSampah, String kategori, String satuan,
                  double hargaPerKg, double stokTersedia, double stokMinimum) {
        this.idSampah = idSampah;
        this.namaSampah = namaSampah;
        this.kategori = (kategori == null || kategori.trim().isEmpty()) ? "Umum" : kategori.trim();
        this.satuan = (satuan == null || satuan.trim().isEmpty()) ? "kg" : satuan.trim();
        this.hargaPerKg = hargaPerKg;
        this.stokTersedia = stokTersedia;
        this.stokMinimum = Math.max(0, stokMinimum);
    }

    public int getIdSampah() {
        return idSampah;
    }
    public String getNamaSampah() {
        return namaSampah;
    }
    public String getKategori() {
        return kategori;
    }
    public String getSatuan() {
        return satuan;
    }
    public double getHargaPerKg() {
        return hargaPerKg;
    }
    public double getStokTersedia() {
        return stokTersedia;
    }
    public double getStokMinimum() {
        return stokMinimum;
    }

    public String getStatusStok() {
        if (stokTersedia <= 0) return "STOK HABIS";
        if (stokTersedia <= stokMinimum) return "STOK MENIPIS";
        return "STOK AMAN";
    }

    public void tambahStok(double jumlah) {
        if (jumlah <= 0) throw new ValidasiException("Jumlah penambahan stok harus lebih dari 0.");
        stokTersedia += jumlah;
    }

    public void kurangStok(double jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) throw new ValidasiException("Jumlah pengurangan stok harus lebih dari 0.");
        if (jumlah > stokTersedia) {
            throw new StokTidakCukupException("Stok " + namaSampah + " tidak cukup (butuh "
                    + FormatUtil.satuan(jumlah, satuan) + ", tersedia " + FormatUtil.satuan(stokTersedia, satuan) + ").");
        }
        stokTersedia -= jumlah;
    }

    @Override
    public String toString() {
        return namaSampah + " (stok " + FormatUtil.satuan(stokTersedia, satuan) + ")";
    }
}
