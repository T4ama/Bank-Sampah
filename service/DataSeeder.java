package service;

import exception.StokTidakCukupException;
import model.BahanBlueprint;
import model.ItemSampah;
import model.Mitra;
import model.Sampah;
import model.Warga;
import model.Wilayah;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DataSeeder {
    private DataSeeder() { }

    public static void seed(ServiceContext ctx) {
        DataRepository repo = ctx.repo;
        repo.simpanSampahKatalog(new Sampah(repo.nextSampahId(), "Plastik PET", "Plastik", "kg", 3000, 0, 5.0));
        repo.simpanSampahKatalog(new Sampah(repo.nextSampahId(), "Kardus", "Kertas & Karton", "kg", 1500, 0, 5.0));
        repo.simpanSampahKatalog(new Sampah(repo.nextSampahId(), "Kaca/Botol", "Kaca", "kg", 800, 0, 3.0));
        repo.simpanSampahKatalog(new Sampah(repo.nextSampahId(), "Kaleng", "Logam", "kg", 5000, 0, 3.0));
        repo.simpanSampahKatalog(new Sampah(repo.nextSampahId(), "Kertas", "Kertas & Karton", "kg", 1200, 0, 5.0));

        ctx.produksiService.buatBlueprintBaru(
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

        ctx.produksiService.buatBlueprintBaru(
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

        ctx.produksiService.buatBlueprintBaru(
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

        AuthService auth = ctx.authService;
        Warga budi = auth.registerWarga("Budi Santoso", "budi", "warga123",
                "Jawa Barat", "Bandung", "Coblong", "Dago");
        auth.registerWarga("Siti Aminah", "siti", "warga123",
                "DKI Jakarta", "Jakarta Selatan", "Tebet", "Tebet Barat");
        Mitra mitra = auth.registerMitra("Bank Sampah Hijau", "mitra", "mitra123", "Jl. Dago No. 10",
                "Jawa Barat", "Bandung", "Coblong", "Dago");

        for (Wilayah w : repo.getDaftarWilayah()) {
            if (!mitra.getDaftarWilayah().contains(w)) mitra.tambahWilayah(w);
        }

        Map<Sampah, Double> keranjang = new LinkedHashMap<>();
        keranjang.put(mitra.getDaftarSampah().get(0), 10.0);
        keranjang.put(mitra.getDaftarSampah().get(1), 15.0);
        keranjang.put(mitra.getDaftarSampah().get(2), 8.0);
        keranjang.put(mitra.getDaftarSampah().get(3), 5.0);
        keranjang.put(mitra.getDaftarSampah().get(4), 6.0);
        ctx.setoranService.proses(mitra, budi, keranjang);

        try {
            List<ItemSampah> tanpaTambahan = new ArrayList<>();
            ctx.produksiService.produksiDariBlueprint(
                    mitra,
                    ctx.produksiService.getDaftarBlueprint().get(0),
                    "1",
                    tanpaTambahan
            );
        } catch (StokTidakCukupException ignored) {
        }
    }
}
