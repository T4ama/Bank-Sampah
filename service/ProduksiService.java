package service;

import exception.StokTidakCukupException;
import exception.ValidasiException;
import model.BahanBlueprint;
import model.BlueprintKerajinan;
import model.CatatanProduksi;
import model.FormatUtil;
import model.ItemSampah;
import model.Mitra;
import model.ProdukDaurUlang;
import model.Sampah;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProduksiService {
    private final DataRepository repo;

    public ProduksiService(DataRepository repo) {
        this.repo = repo;
    }

    public List<BlueprintKerajinan> getDaftarBlueprint() {
        return repo.getSemuaBlueprint();
    }

    public BlueprintKerajinan buatBlueprintBaru(String namaProduk, String kategori, String deskripsi,
                                                String estimasiHasilTeks, String hargaJualTeks,
                                                List<BahanBlueprint> daftarBahan) {
        String nama = InputParser.wajibIsi(namaProduk, "Nama produk blueprint");
        String kat = InputParser.wajibIsi(kategori, "Kategori produk");
        int estimasi = InputParser.parseInt(estimasiHasilTeks, "Estimasi hasil produksi");
        double harga = InputParser.parseDouble(hargaJualTeks, "Harga jual produk");
        if (daftarBahan == null || daftarBahan.isEmpty()) {
            throw new ValidasiException("Blueprint wajib memiliki minimal satu bahan baku.");
        }

        Map<String, BahanBlueprint> gabungan = new LinkedHashMap<>();
        for (BahanBlueprint b : daftarBahan) {
            String key = b.getNamaSampah().toLowerCase();
            if (gabungan.containsKey(key)) {
                BahanBlueprint lama = gabungan.get(key);
                gabungan.put(key, new BahanBlueprint(lama.getNamaSampah(),
                        lama.getJumlahPerUnit() + b.getJumlahPerUnit(), lama.getSatuan()));
            } else {
                gabungan.put(key, b);
            }
        }
        BlueprintKerajinan bp = new BlueprintKerajinan(
                repo.nextBlueprintId(), nama, kat, deskripsi, estimasi, harga,
                new ArrayList<>(gabungan.values()));
        repo.simpanBlueprint(bp);
        return bp;
    }

    public CatatanProduksi produksiDariBlueprint(Mitra mitra, BlueprintKerajinan blueprint,
                                                 String jumlahBatchTeks, List<ItemSampah> bahanTambahan)
            throws StokTidakCukupException {
        if (mitra == null) throw new ValidasiException("Mitra wajib diisi.");
        if (blueprint == null) throw new ValidasiException("Pilih blueprint terlebih dahulu.");
        int jumlahBatch = InputParser.parseInt(jumlahBatchTeks, "Jumlah produksi");

        Map<Sampah, Double> kebutuhanPerBatch = new LinkedHashMap<>();
        for (BahanBlueprint bb : blueprint.getDaftarBahan()) {
            Sampah s = mitra.cariSampahByNama(bb.getNamaSampah());
            if (s == null) {
                throw new ValidasiException("Bahan baku '" + bb.getNamaSampah() + "' tidak ditemukan di stok mitra.");
            }
            kebutuhanPerBatch.merge(s, bb.keSatuanStok(s), Double::sum);
        }

        if (bahanTambahan != null) {
            for (ItemSampah item : bahanTambahan) {
                if (item == null || item.getSampah() == null) {
                    throw new ValidasiException("Pilih jenis sampah pada bahan tambahan.");
                }
                if (item.getJumlah() <= 0) {
                    throw new ValidasiException("Jumlah bahan tambahan harus lebih dari 0.");
                }
                kebutuhanPerBatch.merge(item.getSampah(), item.getJumlah(), Double::sum);
            }
        }

        // Cek seluruh stok bahan baku terlebih dahulu sebelum dikurangi
        for (Map.Entry<Sampah, Double> entry : kebutuhanPerBatch.entrySet()) {
            Sampah s = entry.getKey();
            double totalButuh = entry.getValue() * jumlahBatch;
            if (s.getStokTersedia() < totalButuh) {
                throw new StokTidakCukupException("Stok " + s.getNamaSampah() + " tidak mencukupi! Butuh "
                        + FormatUtil.satuan(totalButuh, s.getSatuan())
                        + ", tersedia " + FormatUtil.satuan(s.getStokTersedia(), s.getSatuan()) + ".");
            }
        }

        List<CatatanProduksi.DetailBahanTerpakai> detailTerpakai = new ArrayList<>();
        for (Map.Entry<Sampah, Double> entry : kebutuhanPerBatch.entrySet()) {
            Sampah s = entry.getKey();
            double totalButuh = entry.getValue() * jumlahBatch;
            s.kurangStok(totalButuh);
            detailTerpakai.add(new CatatanProduksi.DetailBahanTerpakai(s, entry.getValue(), totalButuh));
        }

        int totalUnitHasil = jumlahBatch * blueprint.getEstimasiHasilPerBatch();
        ProdukDaurUlang produk = mitra.cariAtauBuatProduk(
                repo.nextProdukId(), blueprint.getIdBlueprint(), blueprint.getNamaProduk(),
                blueprint.getKategori(), blueprint.getDeskripsi(), kebutuhanPerBatch, blueprint.getHargaJual());
        produk.tambahStok(totalUnitHasil);

        CatatanProduksi catatan = new CatatanProduksi(
                repo.nextProduksiId(), mitra, blueprint.getIdBlueprint(), produk, totalUnitHasil, detailTerpakai);
        mitra.catatProduksi(catatan);
        return catatan;
    }
}
