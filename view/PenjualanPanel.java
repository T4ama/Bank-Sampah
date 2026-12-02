package view;

import exception.StokTidakCukupException;
import exception.ValidasiException;
import model.Mitra;
import model.PenjualanProduk;
import model.ProdukDaurUlang;
import repository.DataRepository;

import javax.swing.*;
import java.awt.*;

public class PenjualanPanel extends JPanel {
    private final Mitra mitra;
    private final DataRepository repo;
    private final Runnable onChange;
    private final JComboBox<ProdukDaurUlang> cbProduk = new JComboBox<>();
    private final JTextField tfMarketplace = new JTextField(18);
    private final JTextField tfJumlah = new JTextField(6);

    public PenjualanPanel(Mitra mitra, DataRepository repo, Runnable onChange) {
        this.mitra = mitra;
        this.repo = repo;
        this.onChange = onChange;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Data Penjualan"));
        UIUtil.addRow(form, 0, "Produk tersedia", cbProduk);
        UIUtil.addRow(form, 1, "Nama marketplace", tfMarketplace);
        UIUtil.addRow(form, 2, "Jumlah terjual", tfJumlah);
        JButton btn = new JButton("Proses Penjualan");
        btn.addActionListener(e -> jual());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 1;
        g.gridy = 3;
        g.anchor = GridBagConstraints.EAST;
        g.insets = new Insets(8, 8, 8, 8);
        form.add(btn, g);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.NORTH);
        add(atas, BorderLayout.CENTER);
        refresh();
    }

    public final void refresh() {
        Object sel = cbProduk.getSelectedItem();
        cbProduk.removeAllItems();
        for (ProdukDaurUlang p : mitra.getDaftarKerajinan()) {
            if (p.getStok() > 0) cbProduk.addItem(p);
        }
        if (sel != null) cbProduk.setSelectedItem(sel);
    }

    private void jual() {
        try {
            PenjualanProduk p = repo.prosesPenjualan(mitra, (ProdukDaurUlang) cbProduk.getSelectedItem(),
                    tfMarketplace.getText(), tfJumlah.getText());
            tfMarketplace.setText("");
            tfJumlah.setText("");
            onChange.run();
            UIUtil.showStruk(this, p.cetakStruk());
        } catch (StokTidakCukupException | ValidasiException ex) {
            UIUtil.error(this, ex.getMessage());
        }
    }
}
