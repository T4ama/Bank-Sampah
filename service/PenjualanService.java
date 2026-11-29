package service;

import exception.StokTidakCukupException;
import exception.ValidasiException;
import model.Mitra;
import model.PenjualanProduk;
import model.ProdukDaurUlang;

public class PenjualanService {
    private final DataRepository repo;

    public PenjualanService(DataRepository repo) {
        this.repo = repo;
    }

    public PenjualanProduk jual(Mitra mitra, ProdukDaurUlang produk, String marketplace, String jumlahTeks)
            throws StokTidakCukupException {
        if (produk == null) throw new ValidasiException("Pilih produk terlebih dahulu.");
        String mp = InputParser.wajibIsi(marketplace, "Nama marketplace");
        int jumlah = InputParser.parseInt(jumlahTeks, "Jumlah terjual");
        PenjualanProduk p = new PenjualanProduk(repo.nextPenjualanId(), mp, produk, jumlah, mitra);
        mitra.inputPenjualan(p);
        return p;
    }
}
