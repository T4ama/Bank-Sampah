package model;

import exception.StokTidakCukupException;
import exception.ValidasiException;

import java.time.LocalDateTime;

public class PenjualanProduk implements Transaksi {
    private final int idPenjualan;
    private final String namaMarketplace;
    private final LocalDateTime tanggalPenjualan;
    private final int jumlahTerjual;
    private final double totalPenjualan;
    private final ProdukDaurUlang kerajinan;
    private final Mitra mitra;
    private final double hargaSatuan;
    private boolean sudahDiproses;

    public PenjualanProduk(int idPenjualan, String namaMarketplace, ProdukDaurUlang kerajinan,
                           int jumlahTerjual, Mitra mitra) {
        if (kerajinan == null) throw new ValidasiException("Produk wajib dipilih.");
        if (jumlahTerjual <= 0) throw new ValidasiException("Jumlah terjual harus lebih dari 0.");
        this.idPenjualan = idPenjualan;
        this.namaMarketplace = namaMarketplace;
        this.kerajinan = kerajinan;
        this.jumlahTerjual = jumlahTerjual;
        this.mitra = mitra;
        this.hargaSatuan = kerajinan.getHargaJual();
        this.tanggalPenjualan = LocalDateTime.now();
        this.totalPenjualan = hargaSatuan * jumlahTerjual;
    }

    public int getIdPenjualan() {
        return idPenjualan;
    }
    public String getNamaMarketplace() {
        return namaMarketplace;
    }
    public ProdukDaurUlang getKerajinan() {
        return kerajinan;
    }
    public int getJumlahTerjual() {
        return jumlahTerjual;
    }

    public void prosesPenjualan() throws StokTidakCukupException {
        if (sudahDiproses) throw new ValidasiException("Penjualan #" + idPenjualan + " sudah diproses.");
        kerajinan.kurangiStok(jumlahTerjual);
        mitra.tambahSaldo(totalPenjualan);
        sudahDiproses = true;
    }

    @Override
    public double hitungTotalNominal() {
        return totalPenjualan;
    }

    @Override
    public String cetakStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("======= STRUK PENJUALAN PRODUK =======\n");
        sb.append(String.format("No. Penjualan : #%d%n", idPenjualan));
        sb.append(String.format("Tanggal       : %s%n", tanggalPenjualan.format(FormatUtil.TANGGAL)));
        sb.append(String.format("Mitra         : %s%n", mitra.getNama()));
        sb.append(String.format("Marketplace   : %s%n", namaMarketplace));
        sb.append("--------------------------------------\n");
        sb.append(String.format("%s: %d x %s%n", kerajinan.getNamaKerajinan(), jumlahTerjual, FormatUtil.rp(hargaSatuan)));
        sb.append("--------------------------------------\n");
        sb.append(String.format("Total         : %s%n", FormatUtil.rp(totalPenjualan)));
        sb.append("======================================\n");
        return sb.toString();
    }

    @Override
    public String history() {
        return String.format("[PENJUALAN #%d] %s | %s | %s x%d | %s",
                idPenjualan, tanggalPenjualan.format(FormatUtil.TANGGAL), namaMarketplace,
                kerajinan.getNamaKerajinan(), jumlahTerjual, FormatUtil.rp(totalPenjualan));
    }
}
