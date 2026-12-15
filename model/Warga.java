package model;

import exception.SaldoTidakCukupException;
import exception.ValidasiException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Warga extends User {
    private double saldo;
    private Mitra mitraTerdaftar;
    private final List<SetoranSampah> daftarSetoran = new ArrayList<>();
    private final List<PenarikanSaldo> daftarPenarikan = new ArrayList<>();

    public Warga(int idUser, String nama, Wilayah wilayah, String username, String password) {
        this(idUser, nama, wilayah, username, password, null);
    }

    public Warga(int idUser, String nama, Wilayah wilayah, String username, String password, Mitra mitraTerdaftar) {
        super(idUser, nama, wilayah, username, password);
        this.saldo = 0;
        setMitraTerdaftar(mitraTerdaftar);
    }

    public double getSaldo() {
        return saldo;
    }
    public Mitra getMitraTerdaftar() {
        return mitraTerdaftar;
    }
    public List<SetoranSampah> getDaftarSetoran() {
        return Collections.unmodifiableList(daftarSetoran);
    }
    public List<PenarikanSaldo> getDaftarPenarikan() {
        return Collections.unmodifiableList(daftarPenarikan);
    }

    public void setMitraTerdaftar(Mitra mitra) {
        this.mitraTerdaftar = mitra;
        if (mitra != null) {
            mitra.tambahWarga(this);
        }
    }

    public void tambahSaldo(double jumlah) {
        if (jumlah <= 0) throw new ValidasiException("Jumlah saldo harus lebih dari 0.");
        saldo += jumlah;
    }

    public void tarikTunai(double nominal) throws SaldoTidakCukupException {
        if (nominal <= 0) throw new ValidasiException("Nominal penarikan harus lebih dari 0.");
        if (nominal > saldo) {
            throw new SaldoTidakCukupException("Saldo tidak mencukupi (saldo: "
                    + FormatUtil.rp(saldo) + ", diminta: " + FormatUtil.rp(nominal) + ").");
        }
        saldo -= nominal;
    }

    public void catatSetoran(SetoranSampah setoran) {
        if (setoran != null) daftarSetoran.add(setoran);
    }

    public void catatPenarikan(PenarikanSaldo penarikan) {
        if (penarikan != null) daftarPenarikan.add(penarikan);
    }

    public double getTotalPenarikan() {
        double total = 0;
        for (PenarikanSaldo p : daftarPenarikan) total += p.getNominal();
        return total;
    }

    @Override
    public String getLokasiLengkap() {
        String lokasi = getWilayah().toString();
        if (mitraTerdaftar != null) {
            return lokasi + " (Mitra: " + mitraTerdaftar.getNama() + " - " + mitraTerdaftar.getAlamat() + ")";
        }
        return lokasi;
    }

    @Override
    public String tampilkanDashboard() {
        return "Lokasi: " + getLokasiLengkap() + " | Saldo " + FormatUtil.rp(saldo);
    }

    @Override
    public String getPeran() {
        return "WARGA";
    }
}
