package repository;

import exception.SaldoTidakCukupException;
import exception.StokTidakCukupException;
import exception.ValidasiException;
import model.BahanBlueprint;
import model.BlueprintKerajinan;
import model.CatatanProduksi;
import model.FormatUtil;
import model.ItemSampah;
import model.Mitra;
import model.PenarikanSaldo;
import model.PenjualanProduk;
import model.ProdukDaurUlang;
import model.Sampah;
import model.SetoranSampah;
import model.User;
import model.Warga;
import model.Wilayah;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DataRepository {
    public static final double MINIMAL_MODAL_AWAL_MITRA = 5_000_000.0;
    private final Map<String, User> users = new LinkedHashMap<>();
    private final List<Wilayah> daftarWilayah = new ArrayList<>();
    private final List<Sampah> katalogSampah = new ArrayList<>();
    private final List<BlueprintKerajinan> daftarBlueprint = new ArrayList<>();

    private int seqUser = 1, seqWilayah = 1, seqSampah = 1, seqSetoran = 1,
            seqProduk = 1, seqPenjualan = 1, seqProduksi = 1, seqBlueprint = 1, seqPenarikan = 1;

    public int nextUserId() {
        return seqUser++;
    }
    public int nextWilayahId() {
        return seqWilayah++;
    }
    public int nextSampahId() {
        return seqSampah++;
    }
    public int nextSetoranId() {
        return seqSetoran++;
    }
    public int nextProdukId() {
        return seqProduk++;
    }
    public int nextPenjualanId() {
        return seqPenjualan++;
    }
    public int nextProduksiId() {
        return seqProduksi++;
    }
    public int nextPenarikanId() {
        return seqPenarikan++;
    }
    public String nextBlueprintId() {
        return String.format("BP-%03d", seqBlueprint++);
    }

    // --- Manajemen User & Autentikasi ---
    public void simpanUser(User u) {
        users.put(u.getUsername().toLowerCase(), u);
    }
    public User cariUser(String username) {
        return users.get(username.toLowerCase());
    }
    public boolean usernameAda(String username) {
        return users.containsKey(username.toLowerCase());
    }

    public User login(String username, String password) {
        String u = FormatUtil.wajibIsi(username, "Username");
        String p = FormatUtil.wajibIsi(password, "Password");
        User user = cariUser(u);
        if (user == null || !user.cekKredensial(u, p)) {
            throw new ValidasiException("Username atau password salah.");
        }
        user.login();
        return user;
    }

    public List<Warga> semuaWarga() {
        List<Warga> hasil = new ArrayList<>();
        for (User u : users.values()) {
            if (u instanceof Warga) hasil.add((Warga) u);
        }
        return hasil;
    }

    public List<Mitra> semuaMitra() {
        List<Mitra> hasil = new ArrayList<>();
        for (User u : users.values()) {
            if (u instanceof Mitra) hasil.add((Mitra) u);
        }
        return hasil;
    }

    public List<String> getProvinsiDenganMitra() {
        Set<String> provinsiSet = new LinkedHashSet<>();
        for (Mitra m : semuaMitra()) {
            if (m.getWilayah() != null && m.getWilayah().getProvinsi() != null) {
                provinsiSet.add(m.getWilayah().getProvinsi());
            }
        }
        return new ArrayList<>(provinsiSet);
    }

    public List<Mitra> getMitraByProvinsi(String provinsi) {
        List<Mitra> hasil = new ArrayList<>();
        if (provinsi == null || provinsi.trim().isEmpty()) return hasil;
        for (Mitra m : semuaMitra()) {
            if (m.getWilayah() != null && m.getWilayah().getProvinsi().equalsIgnoreCase(provinsi.trim())) {
                hasil.add(m);
            }
        }
        return hasil;
    }

    public List<Warga> getWargaByMitra(Mitra mitra) {
        List<Warga> hasil = new ArrayList<>();
        if (mitra == null) return hasil;
        for (Warga w : semuaWarga()) {
            if (mitra.memilikiWarga(w)) {
                hasil.add(w);
            }
        }
        return hasil;
    }

    public Mitra registerMitra(String nama, String username, String password, String alamat,
                               String prov, String kota, String kec, String kel, double modalAwal) {
        validasiAkun(nama, username, password, password);
        FormatUtil.wajibIsi(alamat, "Alamat");
        if (modalAwal <= MINIMAL_MODAL_AWAL_MITRA) {
            throw new ValidasiException("Modal awal harus lebih besar dari " + FormatUtil.rp(MINIMAL_MODAL_AWAL_MITRA));
        }
        Wilayah w = cariAtauBuatWilayah(prov, kota, kec, kel);
        Mitra mitra = new Mitra(nextUserId(), nama.trim(), w, username.trim(), password, alamat.trim());
        mitra.tambahSaldo(modalAwal);
        for (Sampah katalog : katalogSampah) {
            mitra.tambahSampah(new Sampah(katalog.getIdSampah(), katalog.getNamaSampah(),
                    katalog.getKategori(), katalog.getSatuan(), katalog.getHargaPerKg(), 0, katalog.getStokMinimum()));
        }
        simpanUser(mitra);
        return mitra;
    }

    public Mitra registerMitra(String nama, String username, String password, String konfirmasiPassword,
                               String alamat, String prov, String kota, String kec, String kel,
                               String modalAwalTeks) {
        validasiAkun(nama, username, password, konfirmasiPassword);
        FormatUtil.wajibIsi(alamat, "Alamat");
        double modalAwal = FormatUtil.parseDouble(modalAwalTeks, "Modal awal");
        if (modalAwal < MINIMAL_MODAL_AWAL_MITRA) {
            throw new ValidasiException("Modal awal minimal " + FormatUtil.rp(MINIMAL_MODAL_AWAL_MITRA) + ".");
        }
        Wilayah w = cariAtauBuatWilayah(prov, kota, kec, kel);
        Mitra mitra = new Mitra(nextUserId(), nama.trim(), w, username.trim(), password, alamat.trim());
        mitra.tambahSaldo(modalAwal);
        for (Sampah katalog : katalogSampah) {
            mitra.tambahSampah(new Sampah(katalog.getIdSampah(), katalog.getNamaSampah(),
                    katalog.getKategori(), katalog.getSatuan(), katalog.getHargaPerKg(), 0, katalog.getStokMinimum()));
        }
        simpanUser(mitra);
        return mitra;
    }

    public Warga registerWarga(String nama, String username, String password, Mitra mitraDipilih) {
        return registerWarga(nama, username, password, password, mitraDipilih);
    }

    public Warga registerWarga(String nama, String username, String password, String konfirmasiPassword,
                               Mitra mitraDipilih) {
        validasiAkun(nama, username, password, konfirmasiPassword);
        if (mitraDipilih == null) {
            throw new ValidasiException("Silakan pilih wilayah mitra terdekat terlebih dahulu.");
        }
        Warga warga = new Warga(nextUserId(), nama.trim(), mitraDipilih.getWilayah(),
                username.trim(), password, mitraDipilih);
        simpanUser(warga);
        return warga;
    }

    private void validasiAkun(String nama, String username, String password, String konfirmasiPassword) {
        FormatUtil.wajibIsi(nama, "Nama");
        FormatUtil.wajibIsi(username, "Username");
        FormatUtil.wajibIsi(password, "Password");
        FormatUtil.wajibIsi(konfirmasiPassword, "Konfirmasi Password");
        if (password.length() < 3) throw new ValidasiException("Password minimal 3 karakter.");
        if (!password.equals(konfirmasiPassword)) {
            throw new ValidasiException("Password dan Konfirmasi Password tidak sama.");
        }
        if (usernameAda(username.trim())) throw new ValidasiException("Username sudah dipakai.");
    }

    private Wilayah cariAtauBuatWilayah(String prov, String kota, String kec, String kel) {
        prov = FormatUtil.formatNamaWilayah(FormatUtil.wajibIsi(prov, "Provinsi"));
        kota = FormatUtil.formatNamaWilayah(FormatUtil.wajibIsi(kota, "Kota"));
        kec = FormatUtil.formatNamaWilayah(FormatUtil.wajibIsi(kec, "Kecamatan"));
        kel = FormatUtil.formatNamaWilayah(FormatUtil.wajibIsi(kel, "Kelurahan"));
        for (Wilayah w : daftarWilayah) {
            if (w.sama(prov, kota, kec, kel)) return w;
        }
        Wilayah baru = new Wilayah(nextWilayahId(), prov, kota, kec, kel);
        simpanWilayah(baru);
        return baru;
    }

    public void simpanWilayah(Wilayah w) {
        daftarWilayah.add(w);
    }
    public List<Wilayah> getDaftarWilayah() {
        return Collections.unmodifiableList(daftarWilayah);
    }

    public void simpanSampahKatalog(Sampah s) {
        katalogSampah.add(s);
    }
    public List<Sampah> getKatalogSampah() {
        return Collections.unmodifiableList(katalogSampah);
    }

    // --- Manajemen Blueprint ---
    public void simpanBlueprint(BlueprintKerajinan bp) {
        daftarBlueprint.add(bp);
    }
    public List<BlueprintKerajinan> getSemuaBlueprint() {
        return Collections.unmodifiableList(daftarBlueprint);
    }

    public BlueprintKerajinan buatBlueprintBaru(String namaProduk, String kategori, String deskripsi,
                                                String estimasiHasilTeks, String hargaJualTeks,
                                                List<BahanBlueprint> daftarBahan) {
        String nama = FormatUtil.wajibIsi(namaProduk, "Nama produk blueprint");
        String kat = FormatUtil.wajibIsi(kategori, "Kategori produk");
        int estimasi = FormatUtil.parseInt(estimasiHasilTeks, "Estimasi hasil produksi");
        double harga = FormatUtil.parseDouble(hargaJualTeks, "Harga jual produk");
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
                nextBlueprintId(), nama, kat, deskripsi, estimasi, harga,
                new ArrayList<>(gabungan.values()));
        simpanBlueprint(bp);
        return bp;
    }

    public void hapusBlueprint(BlueprintKerajinan blueprint) {
        if (blueprint == null) {
            throw new ValidasiException("Pilih blueprint yang ingin dihapus terlebih dahulu.");
        }
        boolean terhapus = daftarBlueprint.removeIf(
                bp -> bp.getIdBlueprint().equalsIgnoreCase(blueprint.getIdBlueprint()));
        if (!terhapus) {
            throw new ValidasiException("Blueprint tidak ditemukan atau sudah dihapus.");
        }
    }

    // --- Transaksi Setoran, Tarik Tunai, Produksi & Penjualan ---
    public SetoranSampah prosesSetoranMultiItem(Mitra mitra, Warga warga, List<ItemSampah> daftarItem)
            throws SaldoTidakCukupException {
        if (mitra == null) throw new ValidasiException("Mitra wajib diisi.");
        if (warga == null) throw new ValidasiException("Pilih warga penyetor terlebih dahulu.");
        if (!mitra.memilikiWarga(warga)) {
            throw new ValidasiException("Warga " + warga.getNama() + " bukan warga terdaftar pada mitra ini.");
        }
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
        return prosesSetoran(mitra, warga, keranjang);
    }

    public SetoranSampah prosesSetoran(Mitra mitra, Warga warga, Map<Sampah, Double> keranjang)
            throws SaldoTidakCukupException {
        SetoranSampah setoran = new SetoranSampah(nextSetoranId(), mitra, warga, keranjang);
        mitra.inputSetoran(setoran);
        return setoran;
    }

    public PenarikanSaldo prosesTarikTunai(Warga warga, String nominalTeks) throws SaldoTidakCukupException {
        if (warga == null) throw new ValidasiException("Data warga tidak ditemukan.");
        double nominal = FormatUtil.parseDouble(nominalTeks, "Nominal penarikan");
        double saldoSebelum = warga.getSaldo();
        warga.tarikTunai(nominal);
        double saldoSesudah = warga.getSaldo();
        PenarikanSaldo catatan = new PenarikanSaldo(nextPenarikanId(), warga, nominal, saldoSebelum, saldoSesudah);
        warga.catatPenarikan(catatan);
        return catatan;
    }

    public CatatanProduksi prosesProduksi(Mitra mitra, BlueprintKerajinan blueprint,
                                          String jumlahBatchTeks, List<ItemSampah> bahanTambahan)
            throws StokTidakCukupException {
        if (mitra == null) throw new ValidasiException("Mitra wajib diisi.");
        if (blueprint == null) throw new ValidasiException("Pilih blueprint terlebih dahulu.");
        int jumlahBatch = FormatUtil.parseInt(jumlahBatchTeks, "Jumlah produksi");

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
                nextProdukId(), blueprint.getIdBlueprint(), blueprint.getNamaProduk(),
                blueprint.getKategori(), blueprint.getDeskripsi(), kebutuhanPerBatch, blueprint.getHargaJual());
        produk.tambahStok(totalUnitHasil);

        CatatanProduksi catatan = new CatatanProduksi(
                nextProduksiId(), mitra, blueprint.getIdBlueprint(), produk, totalUnitHasil, detailTerpakai);
        mitra.catatProduksi(catatan);
        return catatan;
    }

    public PenjualanProduk prosesPenjualan(Mitra mitra, ProdukDaurUlang produk, String marketplace, String jumlahTeks)
            throws StokTidakCukupException {
        if (produk == null) throw new ValidasiException("Pilih produk terlebih dahulu.");
        String mp = FormatUtil.wajibIsi(marketplace, "Nama marketplace");
        int jumlah = FormatUtil.parseInt(jumlahTeks, "Jumlah terjual");
        PenjualanProduk p = new PenjualanProduk(nextPenjualanId(), mp, produk, jumlah, mitra);
        mitra.inputPenjualan(p);
        return p;
    }

    // --- Seed Data Awal ---
    public void seedDataAwal() {
        simpanSampahKatalog(new Sampah(nextSampahId(), "Plastik PET", "Plastik", "kg", 3000, 0, 5.0));
        simpanSampahKatalog(new Sampah(nextSampahId(), "Kardus", "Kertas & Karton", "kg", 1500, 0, 5.0));
        simpanSampahKatalog(new Sampah(nextSampahId(), "Kaca/Botol", "Kaca", "kg", 800, 0, 3.0));
        simpanSampahKatalog(new Sampah(nextSampahId(), "Kaleng", "Logam", "kg", 5000, 0, 3.0));
        simpanSampahKatalog(new Sampah(nextSampahId(), "Kertas", "Kertas & Karton", "kg", 1200, 0, 5.0));

        BlueprintKerajinan bpPot = buatBlueprintBaru(
                "Pot Bunga Eco-Planter",
                "Dekorasi Rumah",
                "Pot bunga tahan cuaca dari kombinasi botol plastik cacah, serat kertas, dan penguat karton.",
                "1",
                "25000",
                Arrays.asList(
                        new BahanBlueprint("Plastik PET", 1.5, "kg"),
                        new BahanBlueprint("Kertas", 500, "gram"),
                        new BahanBlueprint("Kardus", 0.5, "kg")
                )
        );

        buatBlueprintBaru(
                "Tas Belanja Daur Ulang",
                "Fashion & Aksesori",
                "Tas belanja kuat berbahan plastik kemasan press berlapis karton penopang.",
                "1",
                "35000",
                Arrays.asList(
                        new BahanBlueprint("Plastik PET", 2.0, "kg"),
                        new BahanBlueprint("Kardus", 0.75, "kg")
                )
        );

        buatBlueprintBaru(
                "Organizer Meja Industrial",
                "Alat Tulis",
                "Tempat alat tulis multifungsi dari kaleng logam dan lapisan kertas daur ulang.",
                "2",
                "20000",
                Arrays.asList(
                        new BahanBlueprint("Kaleng", 1.0, "kg"),
                        new BahanBlueprint("Kertas", 300, "gram")
                )
        );

        Mitra mitraBandung = registerMitra("Bank Sampah Hijau", "mitra", "mitra123", "Jl. Dago No. 10",
                "Jawa Barat", "Bandung", "Coblong", "Dago", 10_000_000);
        Mitra mitraJakarta = registerMitra("Bank Sampah Tebet Bersih", "mitra2", "mitra123", "Jl. Tebet Raya No. 25",
                "DKI Jakarta", "Jakarta Selatan", "Tebet", "Tebet Barat", 7_500_000);

        Warga budi = registerWarga("Budi Santoso", "budi", "warga123", mitraBandung);
        registerWarga("Siti Aminah", "siti", "warga123", mitraJakarta);

        Map<Sampah, Double> keranjang = new LinkedHashMap<>();
        keranjang.put(mitraBandung.getDaftarSampah().get(0), 10.0);
        keranjang.put(mitraBandung.getDaftarSampah().get(1), 15.0);
        keranjang.put(mitraBandung.getDaftarSampah().get(2), 8.0);
        keranjang.put(mitraBandung.getDaftarSampah().get(3), 5.0);
        keranjang.put(mitraBandung.getDaftarSampah().get(4), 6.0);

        try {
            prosesSetoran(mitraBandung, budi, keranjang);
            prosesProduksi(mitraBandung, bpPot, "1", new ArrayList<>());
        } catch (SaldoTidakCukupException | StokTidakCukupException ignored) {
        }
    }
}
