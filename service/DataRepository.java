package service;

import model.BlueprintKerajinan;
import model.Sampah;
import model.User;
import model.Warga;
import model.Wilayah;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DataRepository {
    private final Map<String, User> users = new LinkedHashMap<>();
    private final List<Wilayah> daftarWilayah = new ArrayList<>();
    private final List<Sampah> katalogSampah = new ArrayList<>();
    private final List<BlueprintKerajinan> daftarBlueprint = new ArrayList<>();

    private int seqUser = 1, seqWilayah = 1, seqSampah = 1, seqSetoran = 1,
            seqProduk = 1, seqPenjualan = 1, seqProduksi = 1, seqBlueprint = 1, seqPenarikan = 1;

    public int nextUserId() { return seqUser++; }
    public int nextWilayahId() { return seqWilayah++; }
    public int nextSampahId() { return seqSampah++; }
    public int nextSetoranId() { return seqSetoran++; }
    public int nextProdukId() { return seqProduk++; }
    public int nextPenjualanId() { return seqPenjualan++; }
    public int nextProduksiId() { return seqProduksi++; }
    public int nextPenarikanId() { return seqPenarikan++; }
    public String nextBlueprintId() { return String.format("BP-%03d", seqBlueprint++); }

    public void simpanUser(User u) { users.put(u.getUsername().toLowerCase(), u); }
    public User cariUser(String username) { return users.get(username.toLowerCase()); }
    public boolean usernameAda(String username) { return users.containsKey(username.toLowerCase()); }

    public List<Warga> semuaWarga() {
        List<Warga> hasil = new ArrayList<>();
        for (User u : users.values()) {
            if (u instanceof Warga) hasil.add((Warga) u);
        }
        return hasil;
    }

    public int jumlahMitra() {
        int count = 0;
        for (User u : users.values()) {
            if ("MITRA".equalsIgnoreCase(u.getPeran())) count++;
        }
        return count;
    }

    public void simpanWilayah(Wilayah w) { daftarWilayah.add(w); }
    public List<Wilayah> getDaftarWilayah() { return Collections.unmodifiableList(daftarWilayah); }

    public void simpanSampahKatalog(Sampah s) { katalogSampah.add(s); }
    public List<Sampah> getKatalogSampah() { return Collections.unmodifiableList(katalogSampah); }

    public void simpanBlueprint(BlueprintKerajinan bp) { daftarBlueprint.add(bp); }
    public List<BlueprintKerajinan> getSemuaBlueprint() { return Collections.unmodifiableList(daftarBlueprint); }
}
