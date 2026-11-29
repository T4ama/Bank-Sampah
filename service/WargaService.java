package service;

import exception.SaldoTidakCukupException;
import exception.ValidasiException;
import model.PenarikanSaldo;
import model.Warga;

public class WargaService {
    private final DataRepository repo;

    public WargaService(DataRepository repo) {
        this.repo = repo;
    }

    public PenarikanSaldo prosesTarikTunai(Warga warga, String nominalTeks) throws SaldoTidakCukupException {
        if (warga == null) throw new ValidasiException("Data warga tidak ditemukan.");
        double nominal = InputParser.parseDouble(nominalTeks, "Nominal penarikan");
        double saldoSebelum = warga.getSaldo();
        warga.tarikTunai(nominal);
        double saldoSesudah = warga.getSaldo();
        PenarikanSaldo catatan = new PenarikanSaldo(repo.nextPenarikanId(), warga, nominal, saldoSebelum, saldoSesudah);
        warga.catatPenarikan(catatan);
        return catatan;
    }
}
