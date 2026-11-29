package service;

import model.CatatanProduksi;
import model.Mitra;
import model.PenjualanProduk;
import model.ProdukDaurUlang;
import model.SetoranSampah;
import model.Transaksi;

import java.util.ArrayList;
import java.util.List;

public class LaporanService {

    public List<Transaksi> semuaTransaksi(Mitra mitra) {
        List<Transaksi> hasil = new ArrayList<>();
        hasil.addAll(mitra.getDaftarSetoran());
        hasil.addAll(mitra.getDaftarProduksi());
        hasil.addAll(mitra.getDaftarPenjualan());
        return hasil;
    }

    public List<Transaksi> filterTransaksi(Mitra mitra, String jenisFilter, String kataKunci) {
        List<Transaksi> semua = semuaTransaksi(mitra);
        List<Transaksi> hasil = new ArrayList<>();
        String kw = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        String jenis = (jenisFilter == null) ? "SEMUA" : jenisFilter.trim().toUpperCase();

        for (Transaksi t : semua) {
            boolean cocokJenis = "SEMUA".equals(jenis)
                    || ("SETORAN".equals(jenis) && t instanceof SetoranSampah)
                    || ("PRODUKSI".equals(jenis) && t instanceof CatatanProduksi)
                    || ("PENJUALAN".equals(jenis) && t instanceof PenjualanProduk);

            boolean cocokKata = kw.isEmpty() || t.history().toLowerCase().contains(kw);

            if (cocokJenis && cocokKata) {
                hasil.add(t);
            }
        }
        return hasil;
    }

    public double totalPendapatanPenjualan(Mitra mitra) {
        double total = 0;
        for (Transaksi t : mitra.getDaftarPenjualan()) total += t.hitungTotalNominal();
        return total;
    }

    public double totalPembayaranSetoran(Mitra mitra) {
        double total = 0;
        for (Transaksi t : mitra.getDaftarSetoran()) total += t.hitungTotalNominal();
        return total;
    }

    public double totalBeratSampahTerkumpul(Mitra mitra) {
        double total = 0;
        for (SetoranSampah s : mitra.getDaftarSetoran()) total += s.getTotalBerat();
        return total;
    }

    public int totalUnitProdukDaurUlang(Mitra mitra) {
        int total = 0;
        for (ProdukDaurUlang p : mitra.getDaftarKerajinan()) total += p.getStok();
        return total;
    }
}
