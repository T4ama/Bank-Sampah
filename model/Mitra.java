package model;

import exception.SaldoTidakCukupException;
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
    private final List<Warga> daftarWarga = new ArrayList<>();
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

    public String getAlamat() {
        return alamat;
    }
    public double getSaldo() {
        return saldo;
    }
    public List<Wilayah> getDaftarWilayah() {
        return Collections.unmodifiableList(daftarWilayah);
    }
    public List<Warga> getDaftarWarga() {
        return Collections.unmodifiableList(daftarWarga);
    }
    public List<Sampah> getDaftarSampah() {
        return Collections.unmodifiableList(daftarSampah);
    }
    public List<ProdukDaurUlang> getDaftarKerajinan() {
        return Collections.unmodifiableList(daftarKerajinan);
    }
    public List<SetoranSampah> getDaftarSetoran() {
        return Collections.unmodifiableList(daftarSetoran);
    }
    public List<CatatanProduksi> getDaftarProduksi() {
        return Collections.unmodifiableList(daftarProduksi);
    }
    public List<PenjualanProduk> getDaftarPenjualan() {
        return Collections.unmodifiableList(daftarPenjualan);
    }

    public void tambahWilayah(Wilayah w) {
        if (w != null && !daftarWilayah.contains(w)) daftarWilayah.add(w);
    }

    public void tambahWarga(Warga w) {
        if (w != null && !daftarWarga.contains(w)) daftarWarga.add(w);
    }

    public boolean memilikiWarga(Warga w) {
        if (w == null) return false;
        return daftarWarga.contains(w) || w.getMitraTerdaftar() == this;
    }

    public void tambahSampah(Sampah s) {
        daftarSampah.add(s);
    }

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

    public void inputSetoran(SetoranSampah setoran) throws SaldoTidakCukupException {
        if (setoran.getMitra() != this) throw new ValidasiException("Setoran bukan milik mitra ini.");
        if (!memilikiWarga(setoran.getWarga())) {
            throw new ValidasiException("Warga " + setoran.getWarga().getNama() + " tidak terdaftar pada mitra ini.");
        }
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

    public void kurangiSaldo(double jumlah) throws SaldoTidakCukupException {
        if (jumlah <= 0) throw new ValidasiException("Jumlah pengurangan saldo harus lebih dari 0.");
        if (jumlah > saldo) {
            throw new SaldoTidakCukupException("Saldo mitra tidak mencukupi untuk membayar setoran warga (saldo mitra: "
                    + FormatUtil.rp(saldo) + ", total setoran: " + FormatUtil.rp(jumlah) + ").");
        }
        saldo -= jumlah;
    }

    public List<Transaksi> getSemuaTransaksi() {
        List<Transaksi> hasil = new ArrayList<>();
        hasil.addAll(daftarSetoran);
        hasil.addAll(daftarProduksi);
        hasil.addAll(daftarPenjualan);
        return hasil;
    }

    public List<Transaksi> filterTransaksi(String jenisFilter, String kataKunci) {
        List<Transaksi> hasil = new ArrayList<>();
        String kw = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        String jenis = (jenisFilter == null) ? "SEMUA" : jenisFilter.trim().toUpperCase();

        for (Transaksi t : getSemuaTransaksi()) {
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

    public double getTotalPendapatanPenjualan() {
        double total = 0;
        for (Transaksi t : daftarPenjualan) total += t.hitungTotalNominal();
        return total;
    }

    public double getTotalPembayaranSetoran() {
        double total = 0;
        for (Transaksi t : daftarSetoran) total += t.hitungTotalNominal();
        return total;
    }

    public double getTotalBeratSampahTerkumpul() {
        double total = 0;
        for (SetoranSampah s : daftarSetoran) total += s.getTotalBerat();
        return total;
    }

    public int getTotalUnitProdukDaurUlang() {
        int total = 0;
        for (ProdukDaurUlang p : daftarKerajinan) total += p.getStok();
        return total;
    }

    @Override
    public String getLokasiLengkap() {
        return alamat + ", " + getWilayah();
    }

    @Override
    public String tampilkanDashboard() {
        return "Lokasi: " + getLokasiLengkap() + " | Saldo " + FormatUtil.rp(saldo)
                + " | " + daftarSetoran.size() + " setoran, "
                + daftarProduksi.size() + " produksi, " + daftarPenjualan.size() + " penjualan";
    }

    @Override
    public String getPeran() {
        return "MITRA";
    }

    @Override
    public String toString() {
        return getNama() + " - " + getLokasiLengkap();
    }
}
