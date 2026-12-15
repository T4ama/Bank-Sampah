package model;

import exception.ValidasiException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BlueprintKerajinan {
    private final String idBlueprint;
    private final String namaProduk;
    private final String kategori;
    private final String deskripsi;
    private final List<BahanBlueprint> daftarBahan = new ArrayList<>();
    private final int estimasiHasilPerBatch;
    private final double hargaJual;

    public BlueprintKerajinan(String idBlueprint, String namaProduk, String kategori,
                              String deskripsi, int estimasiHasilPerBatch, double hargaJual,
                              List<BahanBlueprint> bahanAwal) {
        if (idBlueprint == null || idBlueprint.trim().isEmpty()) throw new ValidasiException("ID Blueprint wajib diisi.");
        if (namaProduk == null || namaProduk.trim().isEmpty()) throw new ValidasiException("Nama produk wajib diisi.");
        if (estimasiHasilPerBatch <= 0) throw new ValidasiException("Estimasi hasil harus lebih dari 0.");
        if (hargaJual <= 0) throw new ValidasiException("Harga jual harus lebih dari 0.");
        if (bahanAwal == null || bahanAwal.isEmpty()) throw new ValidasiException("Minimal satu bahan baku.");
        this.idBlueprint = idBlueprint.trim();
        this.namaProduk = namaProduk.trim();
        this.kategori = (kategori == null || kategori.trim().isEmpty()) ? "Kerajinan Umum" : kategori.trim();
        this.deskripsi = (deskripsi == null) ? "" : deskripsi.trim();
        this.estimasiHasilPerBatch = estimasiHasilPerBatch;
        this.hargaJual = hargaJual;
        this.daftarBahan.addAll(bahanAwal);
    }

    public String getIdBlueprint() {
        return idBlueprint;
    }
    public String getNamaProduk() {
        return namaProduk;
    }
    public String getKategori() {
        return kategori;
    }
    public String getDeskripsi() {
        return deskripsi;
    }
    public int getEstimasiHasilPerBatch() {
        return estimasiHasilPerBatch;
    }
    public double getHargaJual() {
        return hargaJual;
    }
    public List<BahanBlueprint> getDaftarBahan() {
        return Collections.unmodifiableList(daftarBahan);
    }

    @Override
    public String toString() {
        return "[" + idBlueprint + "] " + namaProduk + " (" + daftarBahan.size() + " bahan)";
    }
}
