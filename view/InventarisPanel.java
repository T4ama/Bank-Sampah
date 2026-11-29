package view;

import model.FormatUtil;
import model.Mitra;
import model.ProdukDaurUlang;
import model.Sampah;
import model.Transaksi;
import service.ServiceContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InventarisPanel extends JPanel {
    private final Mitra mitra;
    private final ServiceContext ctx;

    private final JLabel lblRingkasanKpi = new JLabel();
    private final DefaultTableModel mSampah = UIUtil.readOnlyModel(
            "ID", "Jenis Sampah", "Kategori", "Harga/Satuan", "Stok", "Batas Min", "Status Stok");
    private final DefaultTableModel mProduk = UIUtil.readOnlyModel(
            "ID", "Blueprint", "Produk", "Kategori", "Harga Jual", "Stok", "Bahan");
    private final DefaultTableModel mTransaksi = UIUtil.readOnlyModel(
            "Jenis", "Riwayat Transaksi", "Nominal/Nilai");
    private final JTable tTransaksi = UIUtil.table(mTransaksi);

    private final JComboBox<String> cbFilterJenis = new JComboBox<>(
            new String[]{"SEMUA", "SETORAN", "PRODUKSI", "PENJUALAN"});
    private final JTextField tfCari = new JTextField(16);
    private List<Transaksi> daftarTransaksi;

    public InventarisPanel(Mitra mitra, ServiceContext ctx) {
        this.mitra = mitra;
        this.ctx = ctx;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelAtas = new JPanel(new BorderLayout(8, 6));
        panelAtas.setBackground(UIUtil.HIJAU_MUDA);
        panelAtas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtil.HIJAU),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        lblRingkasanKpi.setFont(UIUtil.FONT_BIASA);
        panelAtas.add(lblRingkasanKpi, BorderLayout.CENTER);
        add(panelAtas, BorderLayout.NORTH);

        JTable tSampah = UIUtil.table(mSampah);
        JTable tProduk = UIUtil.table(mProduk);

        JPanel panelRiwayat = new JPanel(new BorderLayout(4, 4));
        JPanel barFilter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barFilter.add(new JLabel("Jenis:"));
        barFilter.add(cbFilterJenis);
        barFilter.add(new JLabel("Cari ID/Nama:"));
        barFilter.add(tfCari);
        JButton btnFilter = new JButton("Filter");
        btnFilter.addActionListener(e -> muatTabelTransaksi());
        tfCari.addActionListener(e -> muatTabelTransaksi());
        cbFilterJenis.addActionListener(e -> muatTabelTransaksi());

        JButton btnDetail = new JButton("Lihat Struk");
        btnDetail.addActionListener(e -> lihatStrukTerpilih());

        barFilter.add(btnFilter);
        barFilter.add(btnDetail);
        panelRiwayat.add(barFilter, BorderLayout.NORTH);
        panelRiwayat.add(new JScrollPane(tTransaksi), BorderLayout.CENTER);

        JPanel grid = new JPanel(new GridLayout(3, 1, 0, 8));
        grid.add(UIUtil.titled("Manajemen Stok Sampah", new JScrollPane(tSampah)));
        grid.add(UIUtil.titled("Stok Produk Daur Ulang", new JScrollPane(tProduk)));
        grid.add(UIUtil.titled("Riwayat Transaksi (Setoran, Produksi & Penjualan)", panelRiwayat));
        add(grid, BorderLayout.CENTER);

        refresh();
    }

    public final void refresh() {
        int totalWarga = ctx.repo.semuaWarga().size();
        int totalMitra = ctx.repo.jumlahMitra();
        double totalSampahKg = ctx.laporanService.totalBeratSampahTerkumpul(mitra);
        int totalProdukUnit = ctx.laporanService.totalUnitProdukDaurUlang(mitra);
        int jmlSetoran = mitra.getDaftarSetoran().size();
        int jmlProduksi = mitra.getDaftarProduksi().size();
        double totalSaldoDiberikan = ctx.laporanService.totalPembayaranSetoran(mitra);

        lblRingkasanKpi.setText("<html><b>Saldo Mitra: " + FormatUtil.rp(mitra.getSaldo()) + "</b>"
                + " | Warga: <b>" + totalWarga + "</b> | Mitra: <b>" + totalMitra + "</b>"
                + " | Sampah Terkumpul: <b>" + FormatUtil.kg(totalSampahKg) + "</b>"
                + " | Stok Produk: <b>" + totalProdukUnit + " unit</b><br/>"
                + "Transaksi Setoran: <b>" + jmlSetoran + "x</b> | Produksi: <b>" + jmlProduksi + "x</b>"
                + " | Total Saldo Diberikan ke Warga: <b>" + FormatUtil.rp(totalSaldoDiberikan) + "</b>"
                + " | Pendapatan Penjualan: <b>" + FormatUtil.rp(ctx.laporanService.totalPendapatanPenjualan(mitra)) + "</b></html>");

        mSampah.setRowCount(0);
        for (Sampah s : mitra.getDaftarSampah()) {
            mSampah.addRow(new Object[]{
                    s.getIdSampah(), s.getNamaSampah(), s.getKategori(),
                    FormatUtil.rp(s.getHargaPerKg()) + "/" + s.getSatuan(),
                    FormatUtil.satuan(s.getStokTersedia(), s.getSatuan()),
                    FormatUtil.satuan(s.getStokMinimum(), s.getSatuan()),
                    s.getStatusStok()
            });
        }

        mProduk.setRowCount(0);
        for (ProdukDaurUlang p : mitra.getDaftarKerajinan()) {
            mProduk.addRow(new Object[]{
                    p.getIdKerajinan(), p.getIdBlueprint(), p.getNamaKerajinan(), p.getKategori(),
                    FormatUtil.rp(p.getHargaJual()), p.getStok() + " unit", p.ringkasBahan()
            });
        }

        muatTabelTransaksi();
    }

    private void muatTabelTransaksi() {
        String jenis = (String) cbFilterJenis.getSelectedItem();
        daftarTransaksi = ctx.laporanService.filterTransaksi(mitra, jenis, tfCari.getText());
        mTransaksi.setRowCount(0);
        for (Transaksi t : daftarTransaksi) {
            mTransaksi.addRow(new Object[]{
                    t.getClass().getSimpleName(),
                    t.history(),
                    FormatUtil.rp(t.hitungTotalNominal())
            });
        }
    }

    private void lihatStrukTerpilih() {
        int row = tTransaksi.getSelectedRow();
        if (row < 0 || daftarTransaksi == null || row >= daftarTransaksi.size()) {
            UIUtil.error(this, "Pilih salah satu baris transaksi terlebih dahulu.");
            return;
        }
        UIUtil.showStruk(this, daftarTransaksi.get(row).cetakStruk());
    }
}
