package model;

import exception.ValidasiException;

import java.time.LocalDateTime;

public class PenarikanSaldo implements Transaksi {
    private final int idPenarikan;
    private final LocalDateTime tanggalPenarikan;
    private final Warga warga;
    private final double nominal;
    private final double saldoSebelum;
    private final double saldoSesudah;

    public PenarikanSaldo(int idPenarikan, Warga warga, double nominal,
                          double saldoSebelum, double saldoSesudah) {
        if (warga == null) throw new ValidasiException("Data warga wajib diisi.");
        if (nominal <= 0) throw new ValidasiException("Nominal penarikan harus lebih dari 0.");
        this.idPenarikan = idPenarikan;
        this.tanggalPenarikan = LocalDateTime.now();
        this.warga = warga;
        this.nominal = nominal;
        this.saldoSebelum = saldoSebelum;
        this.saldoSesudah = saldoSesudah;
    }

    public int getIdPenarikan() {
        return idPenarikan;
    }
    public LocalDateTime getTanggalPenarikan() {
        return tanggalPenarikan;
    }
    public Warga getWarga() {
        return warga;
    }
    public double getNominal() {
        return nominal;
    }
    public double getSaldoSebelum() {
        return saldoSebelum;
    }
    public double getSaldoSesudah() {
        return saldoSesudah;
    }

    @Override
    public double hitungTotalNominal() {
        return nominal;
    }

    @Override
    public String cetakStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("======= STRUK PENARIKAN SALDO =======\n");
        sb.append(String.format("No. Penarikan : #%d%n", idPenarikan));
        sb.append(String.format("Tanggal       : %s%n", tanggalPenarikan.format(FormatUtil.TANGGAL)));
        sb.append(String.format("Warga         : %s%n", warga.getNama()));
        sb.append("-------------------------------------\n");
        sb.append(String.format("Saldo Awal    : %s%n", FormatUtil.rp(saldoSebelum)));
        sb.append(String.format("Jumlah Tarik  : %s%n", FormatUtil.rp(nominal)));
        sb.append(String.format("Saldo Akhir   : %s%n", FormatUtil.rp(saldoSesudah)));
        sb.append("=====================================");
        return sb.toString();
    }

    @Override
    public String history() {
        return String.format("[TARIK SALDO #%d] %s | Tarik: %s | Sisa Saldo: %s",
                idPenarikan, tanggalPenarikan.format(FormatUtil.TANGGAL),
                FormatUtil.rp(nominal), FormatUtil.rp(saldoSesudah));
    }
}
