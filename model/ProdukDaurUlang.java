package model;

import exception.StokTidakCukupException;
import exception.ValidasiException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProdukDaurUlang {
    private final int idKerajinan;
    private final String idBlueprint;
    private final String namaKerajinan;
    private final String kategori;
    private final String deskripsi;
    private final Map<Sampah, Double> daftarBahan;
    private double hargaJual;
    private int stok;
    private final Mitra mitra;

    public ProdukDaurUlang(int idKerajinan, String idBlueprint, String namaKerajinan, String kategori,
                           String deskripsi, Map<Sampah, Double> daftarBahan, double hargaJual, Mitra mitra) {
        if (daftarBahan == null || daftarBahan.isEmpty()) {
            throw new ValidasiException("Pilih minimal satu bahan sampah.");
        }
        this.idKerajinan = idKerajinan;
        this.idBlueprint = (idBlueprint == null || idBlueprint.isEmpty()) ? "CUSTOM" : idBlueprint;
        this.namaKerajinan = namaKerajinan;
        this.kategori = kategori;
        this.deskripsi = (deskripsi == null) ? "" : deskripsi;
        this.daftarBahan = new LinkedHashMap<>(daftarBahan);
        this.hargaJual = hargaJual;
        this.mitra = mitra;
        this.stok = 0;
    }

    public int getIdKerajinan() {
        return idKerajinan;
    }
    public String getIdBlueprint() {
        return idBlueprint;
    }
    public String getNamaKerajinan() {
        return namaKerajinan;
    }
    public String getKategori() {
        return kategori;
    }
    public String getDeskripsi() {
        return deskripsi;
    }
    public Map<Sampah, Double> getDaftarBahan() {
        return Collections.unmodifiableMap(daftarBahan);
    }
    public double getHargaJual() {
        return hargaJual;
    }
    public void setHargaJual(double hargaJual) {
        this.hargaJual = hargaJual;
    }
    public int getStok() {
        return stok;
    }
    public Mitra getMitra() {
        return mitra;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) throw new ValidasiException("Jumlah penambahan stok harus lebih dari 0.");
        this.stok += jumlah;
    }

    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if (jumlah <= 0) throw new ValidasiException("Jumlah harus lebih dari 0.");
        if (jumlah > stok) {
            throw new StokTidakCukupException("Stok produk " + namaKerajinan + " tidak cukup (tersedia "
                    + stok + ", diminta " + jumlah + ").");
        }
        stok -= jumlah;
    }

    public String ringkasBahan() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Sampah, Double> e : daftarBahan.entrySet()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(e.getKey().getNamaSampah()).append(" ")
              .append(FormatUtil.satuan(e.getValue(), e.getKey().getSatuan()));
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return namaKerajinan + " (stok " + stok + ", " + FormatUtil.rp(hargaJual) + ")";
    }
}
