package model;

import exception.StokTidakCukupException;
import exception.ValidasiException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Mitra extends User {
    private String alamat;
    private double saldo;
    private final List<Wilayah> daftarWilayah = new ArrayList<>();
    private final List<Sampah> daftarSampah = new ArrayList<>();
    private final List<ProdukDaurUlang> daftarKerajinan = new ArrayList<>();
    private final List<SetoranSampah> daftarSetoran = new ArrayList<>();
    private final List<CatatanProduksi> daftarProduksi = new ArrayList<>();
    private final List<PenjualanProduk> daftarPenjualan = new ArrayList<>();

    public Mitra(int idUser, String nama, Wilayah wilayah, String username, String password, String alamat) {
        super(idUser, nama, wilayah, username, password);
        this.alamat = alamat;
        daftarWilayah.add(wilayah);
    }

    public String getAlamat() { return alamat; }
    public double getSaldo() { return saldo; }
    public List<Wilayah> getDaftarWilayah() { return Collections.unmodifiableList(daftarWilayah); }
    public List<Sampah> getDaftarSampah() { return Collections.unmodifiableList(daftarSampah); }
    public List<ProdukDaurUlang> getDaftarKerajinan() { return Collections.unmodifiableList(daftarKerajinan); }
    public List<SetoranSampah> getDaftarSetoran() { return Collections.unmodifiableList(daftarSetoran); }
    public List<CatatanProduksi> getDaftarProduksi() { return Collections.unmodifiableList(daftarProduksi); }
    public List<PenjualanProduk> getDaftarPenjualan() { return Collections.unmodifiableList(daftarPenjualan); }

    public void tambahWilayah(Wilayah w) { daftarWilayah.add(w); }
    public void tambahSampah(Sampah s) { daftarSampah.add(s); }

    public Sampah cariSampahByNama(String namaSampah) {
        if (namaSampah == null) return null;
        for (Sampah s : daftarSampah) {
            if (s.getNamaSampah().equalsIgnoreCase(namaSampah.trim())) return s;
        }
        return null;
    }

    public ProdukDaurUlang cariAtauBuatProduk(int idBaru, String idBlueprint, String namaProduk,
                                              String kategori, String deskripsi,
                                              Map<Sampah, Double> bahan, double hargaJual) {
        for (ProdukDaurUlang p : daftarKerajinan) {
            if (p.getNamaKerajinan().equalsIgnoreCase(namaProduk.trim())) {
                p.setHargaJual(hargaJual);
                return p;
            }
        }
        ProdukDaurUlang baru = new ProdukDaurUlang(idBaru, idBlueprint, namaProduk, kategori,
                deskripsi, bahan, hargaJual, this);
        daftarKerajinan.add(baru);
        return baru;
    }

    public void inputSetoran(SetoranSampah setoran) {
        if (setoran.getMitra() != this) throw new ValidasiException("Setoran bukan milik mitra ini.");
        setoran.prosesSetoran();
        daftarSetoran.add(setoran);
    }

    public void catatProduksi(CatatanProduksi catatan) {
        if (catatan != null) daftarProduksi.add(catatan);
    }

    public void inputPenjualan(PenjualanProduk penjualan) throws StokTidakCukupException {
        penjualan.prosesPenjualan();
        daftarPenjualan.add(penjualan);
    }

    public void tambahSaldo(double jumlah) {
        if (jumlah <= 0) throw new ValidasiException("Jumlah saldo harus lebih dari 0.");
        saldo += jumlah;
    }

    @Override
    public String tampilkanDashboard() {
        return "Dashboard Mitra: " + getNama() + " | Saldo " + FormatUtil.rp(saldo)
                + " | " + daftarSetoran.size() + " setoran, "
                + daftarProduksi.size() + " produksi, " + daftarPenjualan.size() + " penjualan";
    }

    @Override
    public String getPeran() {
        return "MITRA";
    }
}
