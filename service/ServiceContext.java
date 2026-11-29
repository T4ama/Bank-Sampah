package service;

public class ServiceContext {
    public final DataRepository repo = new DataRepository();
    public final AuthService authService = new AuthService(repo);
    public final WargaService wargaService = new WargaService(repo);
    public final SetoranService setoranService = new SetoranService(repo);
    public final ProduksiService produksiService = new ProduksiService(repo);
    public final PenjualanService penjualanService = new PenjualanService(repo);
    public final LaporanService laporanService = new LaporanService();
}
