package view;

import model.Mitra;
import service.ServiceContext;

import javax.swing.*;
import java.awt.*;

public class MitraDashboardFrame extends JFrame {
    private final Mitra mitra;
    private final ServiceContext ctx;
    private final JPanel header = new JPanel(new BorderLayout());
    private final SetorPanel setorPanel;
    private final ProduksiPanel produksiPanel;
    private final PenjualanPanel penjualanPanel;
    private final InventarisPanel inventarisPanel;

    public MitraDashboardFrame(Mitra mitra, ServiceContext ctx) {
        super("Dashboard Mitra - " + mitra.getNama());
        this.mitra = mitra;
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Runnable semua = this::refreshSemua;
        setorPanel = new SetorPanel(mitra, ctx, semua);
        produksiPanel = new ProduksiPanel(mitra, ctx, semua);
        penjualanPanel = new PenjualanPanel(mitra, ctx, semua);
        inventarisPanel = new InventarisPanel(mitra, ctx);

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());
        header.add(UIUtil.header("Dashboard Mitra", ""), BorderLayout.CENTER);
        JPanel kanan = new JPanel(new FlowLayout());
        kanan.setBackground(UIUtil.HIJAU);
        kanan.add(btnLogout);
        header.add(kanan, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Setor Sampah", setorPanel);
        tabs.addTab("Produksi Daur Ulang", produksiPanel);
        tabs.addTab("Penjualan Produk", penjualanPanel);
        tabs.addTab("Inventaris & Ringkasan", inventarisPanel);
        tabs.addChangeListener(e -> refreshSemua());
        add(tabs, BorderLayout.CENTER);
        refreshHeader();
    }

    private void refreshHeader() {
        header.removeAll();
        JPanel judul = UIUtil.header("Dashboard Mitra - " + mitra.getNama(), mitra.tampilkanDashboard());
        header.add(judul, BorderLayout.CENTER);
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());
        JPanel kanan = new JPanel(new FlowLayout());
        kanan.setBackground(UIUtil.HIJAU);
        kanan.add(btnLogout);
        header.add(kanan, BorderLayout.EAST);
        header.revalidate();
        header.repaint();
    }

    private void refreshSemua() {
        setorPanel.refresh();
        produksiPanel.refresh();
        penjualanPanel.refresh();
        inventarisPanel.refresh();
        refreshHeader();
    }

    private void logout() {
        mitra.logout();
        dispose();
        new LoginFrame(ctx).setVisible(true);
    }
}
