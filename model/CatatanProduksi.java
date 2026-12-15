package model;

import exception.ValidasiException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CatatanProduksi implements Transaksi {
    public static class DetailBahanTerpakai {
        private final Sampah sampah;
        private final double jumlahPerUnit;
        private final double totalTerpakai;

        public DetailBahanTerpakai(Sampah sampah, double jumlahPerUnit, double totalTerpakai) {
            this.sampah = sampah;
            this.jumlahPerUnit = jumlahPerUnit;
            this.totalTerpakai = totalTerpakai;
        }

        public Sampah getSampah() {
            return sampah;
        }
        public double getJumlahPerUnit() {
            return jumlahPerUnit;
        }
        public double getTotalTerpakai() {
            return totalTerpakai;
        }
    }

    private final int idProduksi;
    private final LocalDateTime waktuProduksi;
    private final Mitra mitra;
    private final String idBlueprint;
    private final ProdukDaurUlang produk;
    private final int jumlahDihasilkan;
    private final double hargaSatuanProduk;
    private final List<DetailBahanTerpakai> daftarBahanTerpakai;

    public CatatanProduksi(int idProduksi, Mitra mitra, String idBlueprint, ProdukDaurUlang produk,
                           int jumlahDihasilkan, List<DetailBahanTerpakai> daftarBahanTerpakai) {
        if (mitra == null || produk == null) throw new ValidasiException("Mitra dan produk wajib diisi.");
        if (jumlahDihasilkan <= 0) throw new ValidasiException("Jumlah produksi harus lebih dari 0.");
        if (daftarBahanTerpakai == null || daftarBahanTerpakai.isEmpty()) {
            throw new ValidasiException("Daftar bahan terpakai tidak boleh kosong.");
        }
        this.idProduksi = idProduksi;
        this.waktuProduksi = LocalDateTime.now();
        this.mitra = mitra;
        this.idBlueprint = idBlueprint;
        this.produk = produk;
        this.jumlahDihasilkan = jumlahDihasilkan;
        this.hargaSatuanProduk = produk.getHargaJual();
        this.daftarBahanTerpakai = new ArrayList<>(daftarBahanTerpakai);
    }

    public int getIdProduksi() {
        return idProduksi;
    }
    public ProdukDaurUlang getProduk() {
        return produk;
    }
    public int getJumlahDihasilkan() {
        return jumlahDihasilkan;
    }
    public List<DetailBahanTerpakai> getDaftarBahanTerpakai() {
        return Collections.unmodifiableList(daftarBahanTerpakai);
    }

    @Override
    public double hitungTotalNominal() {
        return hargaSatuanProduk * jumlahDihasilkan;
    }

    @Override
    public String cetakStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("======= CATATAN PRODUKSI KERAJINAN =======\n");
        sb.append(String.format("No. Produksi : #%d%n", idProduksi));
        sb.append(String.format("Blueprint    : %s%n", idBlueprint));
        sb.append(String.format("Tanggal      : %s%n", waktuProduksi.format(FormatUtil.TANGGAL)));
        sb.append(String.format("Mitra        : %s%n", mitra.getNama()));
        sb.append(String.format("Produk       : %s (%d unit)%n", produk.getNamaKerajinan(), jumlahDihasilkan));
        sb.append("------------------------------------------\n");
        sb.append("Bahan Baku Terpakai:\n");
        for (DetailBahanTerpakai d : daftarBahanTerpakai) {
            sb.append(String.format("- %-15s : %s (%s/unit)%n",
                    d.getSampah().getNamaSampah(),
                    FormatUtil.satuan(d.getTotalTerpakai(), d.getSampah().getSatuan()),
                    FormatUtil.satuan(d.getJumlahPerUnit(), d.getSampah().getSatuan())));
        }
        sb.append("------------------------------------------\n");
        sb.append(String.format("Est. Nilai   : %s%n", FormatUtil.rp(hitungTotalNominal())));
        sb.append("==========================================");
        return sb.toString();
    }

    @Override
    public String history() {
        return String.format("[PRODUKSI #%d] %s | %s x%d | Bahan: %d jenis",
                idProduksi, waktuProduksi.format(FormatUtil.TANGGAL),
                produk.getNamaKerajinan(), jumlahDihasilkan, daftarBahanTerpakai.size());
    }
}
