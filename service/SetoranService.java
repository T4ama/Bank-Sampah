package service;

import exception.ValidasiException;
import model.ItemSampah;
import model.Mitra;
import model.Sampah;
import model.SetoranSampah;
import model.Warga;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SetoranService {
    private final DataRepository repo;

    public SetoranService(DataRepository repo) {
        this.repo = repo;
    }

    public SetoranSampah prosesMultiItem(Mitra mitra, Warga warga, List<ItemSampah> daftarItem) {
        if (mitra == null) throw new ValidasiException("Mitra wajib diisi.");
        if (warga == null) throw new ValidasiException("Pilih warga penyetor terlebih dahulu.");
        if (daftarItem == null || daftarItem.isEmpty()) {
            throw new ValidasiException("Minimal harus terdapat satu item sampah.");
        }

        Map<Sampah, Double> keranjang = new LinkedHashMap<>();
        for (ItemSampah item : daftarItem) {
            if (item == null || item.getSampah() == null) {
                throw new ValidasiException("Silakan pilih jenis sampah terlebih dahulu.");
            }
            if (item.getJumlah() <= 0) {
                throw new ValidasiException("Berat sampah harus lebih besar dari 0.");
            }
            keranjang.merge(item.getSampah(), item.getJumlah(), Double::sum);
        }
        return proses(mitra, warga, keranjang);
    }

    public SetoranSampah proses(Mitra mitra, Warga warga, Map<Sampah, Double> keranjang) {
        SetoranSampah setoran = new SetoranSampah(repo.nextSetoranId(), mitra, warga, keranjang);
        mitra.inputSetoran(setoran);
        return setoran;
    }

    public double hitungSubtotalItem(Sampah sampah, double berat) {
        if (sampah == null || berat <= 0) return 0.0;
        return sampah.getHargaPerKg() * berat;
    }
}
