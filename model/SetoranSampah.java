package model;

import exception.SaldoTidakCukupException;
import exception.ValidasiException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class SetoranSampah implements Transaksi {
    private final int idSetoran;
    private final LocalDateTime tanggalSetoran;
    private final List<DetailSetoran> daftarDetail = new ArrayList<>();
    private final double totalBerat;
    private final double totalHarga;
    private final Mitra mitra;
    private final Warga warga;
    private boolean sudahDiproses;

    public SetoranSampah(int idSetoran, Mitra mitra, Warga warga, Map<Sampah, Double> daftarSampah) {
        if (mitra == null || warga == null) throw new ValidasiException("Mitra dan warga wajib diisi.");
        if (!mitra.memilikiWarga(warga)) {
            throw new ValidasiException("Warga " + warga.getNama() + " tidak terdaftar pada mitra " + mitra.getNama() + ".");
        }
        if (daftarSampah == null || daftarSampah.isEmpty()) {
            throw new ValidasiException("Minimal harus terdapat satu item sampah.");
        }
        this.idSetoran = idSetoran;
        this.mitra = mitra;
        this.warga = warga;
        this.tanggalSetoran = LocalDateTime.now();

        double beratAkumulasi = 0;
        double hargaAkumulasi = 0;
        for (Map.Entry<Sampah, Double> e : daftarSampah.entrySet()) {
            DetailSetoran detail = new DetailSetoran(e.getKey(), e.getValue());
            daftarDetail.add(detail);
            beratAkumulasi += detail.getBerat();
            hargaAkumulasi += detail.getSubtotal();
        }
        this.totalBerat = beratAkumulasi;
        this.totalHarga = hargaAkumulasi;
    }

    public int getIdSetoran() {
        return idSetoran;
    }
    public LocalDateTime getTanggalSetoran() {
        return tanggalSetoran;
    }
    public List<DetailSetoran> getDaftarDetail() {
        return Collections.unmodifiableList(daftarDetail);
    }
    public double getTotalBerat() {
        return totalBerat;
    }
    public double getTotalHarga() {
        return totalHarga;
    }
    public Mitra getMitra() {
        return mitra;
    }
    public Warga getWarga() {
        return warga;
    }

    public void prosesSetoran() throws SaldoTidakCukupException {
        if (sudahDiproses) throw new ValidasiException("Setoran #" + idSetoran + " sudah diproses.");
        mitra.kurangiSaldo(totalHarga);
        for (DetailSetoran d : daftarDetail) {
            d.getSampah().tambahStok(d.getBerat());
        }
        warga.tambahSaldo(totalHarga);
        warga.catatSetoran(this);
        sudahDiproses = true;
    }

    @Override
    public double hitungTotalNominal() {
        return totalHarga;
    }

    @Override
    public String cetakStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("======= STRUK SETORAN SAMPAH =======\n");
        sb.append(String.format("No. Setoran : #%d%n", idSetoran));
        sb.append(String.format("Tanggal     : %s%n", tanggalSetoran.format(FormatUtil.TANGGAL)));
        sb.append(String.format("Mitra       : %s%n", mitra.getNama()));
        sb.append(String.format("Warga       : %s%n", warga.getNama()));
        sb.append("------------------------------------\n");
        for (DetailSetoran d : daftarDetail) {
            sb.append(String.format("%-14s %s x %s = %s%n",
                    d.getSampah().getNamaSampah(),
                    FormatUtil.satuan(d.getBerat(), d.getSampah().getSatuan()),
                    FormatUtil.rp(d.getHargaSatuan()),
                    FormatUtil.rp(d.getSubtotal())));
        }
        sb.append("------------------------------------\n");
        sb.append(String.format("Total Berat : %s%n", FormatUtil.kg(totalBerat)));
        sb.append(String.format("Total Saldo : %s%n", FormatUtil.rp(totalHarga)));
        sb.append("====================================\n");
        return sb.toString();
    }

    @Override
    public String history() {
        return String.format("[SETORAN #%d] %s | Warga: %s | %d item (%s) | %s",
                idSetoran, tanggalSetoran.format(FormatUtil.TANGGAL), warga.getNama(),
                daftarDetail.size(), FormatUtil.kg(totalBerat), FormatUtil.rp(totalHarga));
    }
}
