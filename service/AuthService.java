package service;

import exception.ValidasiException;
import model.Mitra;
import model.Sampah;
import model.User;
import model.Warga;
import model.Wilayah;

public class AuthService {
    private final DataRepository repo;

    public AuthService(DataRepository repo) {
        this.repo = repo;
    }

    public User login(String username, String password) {
        String u = InputParser.wajibIsi(username, "Username");
        String p = InputParser.wajibIsi(password, "Password");
        User user = repo.cariUser(u);
        if (user == null || !user.cekKredensial(u, p)) {
            throw new ValidasiException("Username atau password salah.");
        }
        user.login();
        return user;
    }

    public Warga registerWarga(String nama, String username, String password,
                               String prov, String kota, String kec, String kel) {
        validasiAkun(nama, username, password);
        Wilayah w = cariAtauBuatWilayah(prov, kota, kec, kel);
        Warga warga = new Warga(repo.nextUserId(), nama.trim(), w, username.trim(), password);
        repo.simpanUser(warga);
        return warga;
    }

    public Mitra registerMitra(String nama, String username, String password, String alamat,
                               String prov, String kota, String kec, String kel) {
        validasiAkun(nama, username, password);
        InputParser.wajibIsi(alamat, "Alamat");
        Wilayah w = cariAtauBuatWilayah(prov, kota, kec, kel);
        Mitra mitra = new Mitra(repo.nextUserId(), nama.trim(), w, username.trim(), password, alamat.trim());
        for (Sampah katalog : repo.getKatalogSampah()) {
            mitra.tambahSampah(new Sampah(katalog.getIdSampah(), katalog.getNamaSampah(),
                    katalog.getKategori(), katalog.getSatuan(), katalog.getHargaPerKg(), 0, katalog.getStokMinimum()));
        }
        repo.simpanUser(mitra);
        return mitra;
    }

    private void validasiAkun(String nama, String username, String password) {
        InputParser.wajibIsi(nama, "Nama");
        InputParser.wajibIsi(username, "Username");
        InputParser.wajibIsi(password, "Password");
        if (password.length() < 3) throw new ValidasiException("Password minimal 3 karakter.");
        if (repo.usernameAda(username.trim())) throw new ValidasiException("Username sudah dipakai.");
    }

    private Wilayah cariAtauBuatWilayah(String prov, String kota, String kec, String kel) {
        prov = InputParser.wajibIsi(prov, "Provinsi");
        kota = InputParser.wajibIsi(kota, "Kota");
        kec = InputParser.wajibIsi(kec, "Kecamatan");
        kel = InputParser.wajibIsi(kel, "Kelurahan");
        for (Wilayah w : repo.getDaftarWilayah()) {
            if (w.sama(prov, kota, kec, kel)) return w;
        }
        Wilayah baru = new Wilayah(repo.nextWilayahId(), prov, kota, kec, kel);
        repo.simpanWilayah(baru);
        return baru;
    }
}
