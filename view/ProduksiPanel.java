package view;

import exception.StokTidakCukupException;
import exception.ValidasiException;
import model.BahanBlueprint;
import model.BlueprintKerajinan;
import model.CatatanProduksi;
import model.FormatUtil;
import model.ItemSampah;
import model.Mitra;
import model.Sampah;
import repository.DataRepository;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProduksiPanel extends JPanel {
    private final Mitra mitra;
    private final DataRepository repo;
    private final Runnable onChange;

    private final JComboBox<BlueprintKerajinan> cbBlueprint = new JComboBox<>();
    private final JLabel lblInfoBlueprint = new JLabel("-");
    private final JLabel lblEstimasiHasil = new JLabel("0 unit");
    private final JLabel lblStatusKeseluruhan = new JLabel("-");
    private final JTextField tfJumlahBatch = new JTextField("1", 6);

    private final DefaultTableModel modelResep = UIUtil.readOnlyModel(
            "Sumber", "Bahan Baku", "Kebutuhan/Unit", "Total Butuh", "Stok Tersedia", "Status Stok");
    private final JTable tabelResep = UIUtil.table(modelResep);

    private final JPanel panelBarisTambahan = new JPanel();
    private final List<BarisBahanTambahan> daftarBarisTambahan = new ArrayList<>();
    private final JButton btnProduksi = new JButton("Jalankan Produksi");

    public ProduksiPanel(Mitra mitra, DataRepository repo, Runnable onChange) {
        this.mitra = mitra;
        this.repo = repo;
        this.onChange = onChange;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formAtas = new JPanel(new GridBagLayout());
        formAtas.setBorder(BorderFactory.createTitledBorder("1. Pilih Blueprint & Jumlah Produksi"));

        JPanel panelPilihBp = new JPanel(new BorderLayout(6, 0));
        panelPilihBp.add(cbBlueprint, BorderLayout.CENTER);

        JPanel panelTombolBp = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        JButton btnBpBaru = new JButton("+ Blueprint Baru");
        btnBpBaru.addActionListener(e -> bukaDialogBlueprintBaru());
        JButton btnHapusBp = new JButton("Hapus Blueprint");
        btnHapusBp.addActionListener(e -> hapusBlueprintTerpilih());
        panelTombolBp.add(btnBpBaru);
        panelTombolBp.add(btnHapusBp);
        panelPilihBp.add(panelTombolBp, BorderLayout.EAST);

        UIUtil.addRow(formAtas, 0, "Blueprint Kerajinan", panelPilihBp);
        UIUtil.addRow(formAtas, 1, "Detail Produk", lblInfoBlueprint);
        UIUtil.addRow(formAtas, 2, "Jumlah Batch Produksi", tfJumlahBatch);
        lblEstimasiHasil.setFont(lblEstimasiHasil.getFont().deriveFont(Font.BOLD));
        lblEstimasiHasil.setForeground(UIUtil.HIJAU);
        UIUtil.addRow(formAtas, 3, "Estimasi Hasil Produksi", lblEstimasiHasil);
        UIUtil.addRow(formAtas, 4, "Status Kesiapan Stok", lblStatusKeseluruhan);

        JPanel panelBahanTambahanWrapper = new JPanel(new BorderLayout(4, 4));
        panelBahanTambahanWrapper.setBorder(BorderFactory.createTitledBorder("3. Bahan Baku Tambahan (Opsional)"));
        JPanel headerTambahan = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambahBahan = new JButton("+ Tambah Bahan Baku");
        btnTambahBahan.addActionListener(e -> tambahBarisBahan());
        headerTambahan.add(btnTambahBahan);
        JLabel hint = new JLabel("Bahan tambahan akan digabung otomatis dengan resep blueprint.");
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 11f));
        headerTambahan.add(hint);
        panelBahanTambahanWrapper.add(headerTambahan, BorderLayout.NORTH);

        panelBarisTambahan.setLayout(new BoxLayout(panelBarisTambahan, BoxLayout.Y_AXIS));
        JScrollPane scrollTambahan = new JScrollPane(panelBarisTambahan);
        scrollTambahan.setPreferredSize(new Dimension(0, 130));
        panelBahanTambahanWrapper.add(scrollTambahan, BorderLayout.CENTER);

        JSplitPane splitTengah = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                UIUtil.titled("2. Ringkasan Kebutuhan Bahan Baku (Resep Utama + Tambahan)", new JScrollPane(tabelResep)),
                panelBahanTambahanWrapper);
        splitTengah.setResizeWeight(0.58);

        add(formAtas, BorderLayout.NORTH);
        add(splitTengah, BorderLayout.CENTER);

        btnProduksi.setBackground(UIUtil.HIJAU);
        btnProduksi.setForeground(Color.WHITE);
        btnProduksi.setFont(btnProduksi.getFont().deriveFont(Font.BOLD, 13f));
        btnProduksi.addActionListener(e -> jalankanProduksi());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(btnProduksi);
        add(bawah, BorderLayout.SOUTH);

        cbBlueprint.addActionListener(e -> perbaruiSimulasi());
        tfJumlahBatch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                perbaruiSimulasi();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                perbaruiSimulasi();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                perbaruiSimulasi();
            }
        });

        refresh();
    }

    public final void refresh() {
        BlueprintKerajinan terpilih = (BlueprintKerajinan) cbBlueprint.getSelectedItem();
        cbBlueprint.removeAllItems();
        for (BlueprintKerajinan bp : repo.getSemuaBlueprint()) {
            cbBlueprint.addItem(bp);
        }
        if (terpilih != null) {
            for (int i = 0; i < cbBlueprint.getItemCount(); i++) {
                if (cbBlueprint.getItemAt(i).getIdBlueprint().equals(terpilih.getIdBlueprint())) {
                    cbBlueprint.setSelectedIndex(i);
                    break;
                }
            }
        }
        for (BarisBahanTambahan baris : daftarBarisTambahan) {
            baris.muatUlangSampah();
        }
        perbaruiSimulasi();
    }

    private void hapusBlueprintTerpilih() {
        BlueprintKerajinan bp = (BlueprintKerajinan) cbBlueprint.getSelectedItem();
        if (bp == null) {
            UIUtil.error(this, "Pilih blueprint yang ingin dihapus terlebih dahulu.");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus blueprint '" + bp.getNamaProduk() + "' [" + bp.getIdBlueprint() + "]?",
                "Konfirmasi Hapus Blueprint",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                repo.hapusBlueprint(bp);
                refresh();
                UIUtil.info(this, "Blueprint '" + bp.getNamaProduk() + "' berhasil dihapus.");
            } catch (ValidasiException ex) {
                UIUtil.error(this, ex.getMessage());
            }
        }
    }

    private void tambahBarisBahan() {
        BarisBahanTambahan baris = new BarisBahanTambahan();
        daftarBarisTambahan.add(baris);
        panelBarisTambahan.add(baris);
        panelBarisTambahan.revalidate();
        panelBarisTambahan.repaint();
        perbaruiSimulasi();
    }

    private void hapusBarisBahan(BarisBahanTambahan baris) {
        daftarBarisTambahan.remove(baris);
        panelBarisTambahan.remove(baris);
        panelBarisTambahan.revalidate();
        panelBarisTambahan.repaint();
        perbaruiSimulasi();
    }

    private void perbaruiSimulasi() {
        modelResep.setRowCount(0);
        BlueprintKerajinan bp = (BlueprintKerajinan) cbBlueprint.getSelectedItem();
        if (bp == null) {
            lblInfoBlueprint.setText("Belum ada blueprint tersedia.");
            lblEstimasiHasil.setText("0 unit");
            lblStatusKeseluruhan.setText("Pilih blueprint terlebih dahulu");
            return;
        }

        lblInfoBlueprint.setText("<html><b>" + bp.getNamaProduk() + "</b> | Kategori: " + bp.getKategori()
                + " | Harga Jual: " + FormatUtil.rp(bp.getHargaJual())
                + "<br/><i>" + bp.getDeskripsi() + "</i></html>");

        int batch = 0;
        boolean batchValid = true;
        try {
            batch = Integer.parseInt(tfJumlahBatch.getText().trim());
            if (batch <= 0) batchValid = false;
        } catch (NumberFormatException ex) {
            batchValid = false;
        }

        if (!batchValid) {
            lblEstimasiHasil.setText("Input jumlah produksi tidak valid");
            lblStatusKeseluruhan.setText("<html><font color='red'>Masukkan bilangan bulat positif (> 0)</font></html>");
            return;
        }

        int estimasiUnit = batch * bp.getEstimasiHasilPerBatch();
        lblEstimasiHasil.setText(estimasiUnit + " unit (" + batch + " batch x "
                + bp.getEstimasiHasilPerBatch() + " unit/batch)");

        Map<Sampah, Double> kebutuhanGabungan = new LinkedHashMap<>();
        Map<Sampah, String> sumberLabel = new LinkedHashMap<>();

        for (BahanBlueprint bb : bp.getDaftarBahan()) {
            Sampah s = mitra.cariSampahByNama(bb.getNamaSampah());
            if (s != null) {
                double perUnit = bb.keSatuanStok(s);
                kebutuhanGabungan.merge(s, perUnit, Double::sum);
                sumberLabel.put(s, "Blueprint (" + FormatUtil.satuan(bb.getJumlahPerUnit(), bb.getSatuan()) + ")");
            }
        }

        for (BarisBahanTambahan baris : daftarBarisTambahan) {
            baris.updateInfoStok();
            Sampah s = (Sampah) baris.cbSampah.getSelectedItem();
            if (s == null) continue;
            try {
                String txt = baris.tfJumlah.getText().trim().replace(',', '.');
                if (!txt.isEmpty()) {
                    double qty = Double.parseDouble(txt);
                    if (qty > 0) {
                        kebutuhanGabungan.merge(s, qty, Double::sum);
                        sumberLabel.put(s, sumberLabel.containsKey(s) ? "Blueprint + Tambahan" : "Tambahan");
                    }
                }
            } catch (NumberFormatException ignored) {
            }
        }

        boolean semuaCukup = true;
        for (Map.Entry<Sampah, Double> e : kebutuhanGabungan.entrySet()) {
            Sampah s = e.getKey();
            double perBatch = e.getValue();
            double totalButuh = perBatch * batch;
            boolean cukup = s.getStokTersedia() >= totalButuh;
            if (!cukup) semuaCukup = false;

            modelResep.addRow(new Object[]{
                    sumberLabel.getOrDefault(s, "Blueprint"),
                    s.getNamaSampah(),
                    FormatUtil.satuan(perBatch, s.getSatuan()),
                    FormatUtil.satuan(totalButuh, s.getSatuan()),
                    FormatUtil.satuan(s.getStokTersedia(), s.getSatuan()),
                    cukup ? "CUKUP" : "TIDAK CUKUP"
            });
        }

        if (semuaCukup) {
            lblStatusKeseluruhan.setText("<html><font color='#1E824C'><b>SIAP PRODUKSI (Seluruh stok mencukupi)</b></font></html>");
        } else {
            lblStatusKeseluruhan.setText("<html><font color='#C0392B'><b>STOK TIDAK MENCUKUPI (Produksi akan ditolak)</b></font></html>");
        }
    }

    private void jalankanProduksi() {
        BlueprintKerajinan bp = (BlueprintKerajinan) cbBlueprint.getSelectedItem();
        if (bp == null) {
            UIUtil.error(this, "Silakan pilih blueprint terlebih dahulu.");
            return;
        }

        List<ItemSampah> tambahan = new ArrayList<>();
        try {
            for (int i = 0; i < daftarBarisTambahan.size(); i++) {
                BarisBahanTambahan b = daftarBarisTambahan.get(i);
                Sampah s = (Sampah) b.cbSampah.getSelectedItem();
                if (s == null) {
                    throw new ValidasiException("Pilih jenis sampah pada bahan tambahan baris #" + (i + 1) + ".");
                }
                double qty = FormatUtil.parseDouble(b.tfJumlah.getText(),
                        "Jumlah bahan tambahan baris #" + (i + 1));
                tambahan.add(new ItemSampah(s, qty));
            }

            CatatanProduksi catatan = repo.prosesProduksi(
                    mitra, bp, tfJumlahBatch.getText(), tambahan);
            tfJumlahBatch.setText("1");
            daftarBarisTambahan.clear();
            panelBarisTambahan.removeAll();
            panelBarisTambahan.revalidate();
            panelBarisTambahan.repaint();
            onChange.run();
            UIUtil.showStruk(this, catatan.cetakStruk());
        } catch (StokTidakCukupException | ValidasiException ex) {
            UIUtil.error(this, ex.getMessage());
        }
    }

    private void bukaDialogBlueprintBaru() {
        JTextField tfNama = new JTextField(18);
        JTextField tfKategori = new JTextField("Kerajinan Daur Ulang", 18);
        JTextField tfDeskripsi = new JTextField(18);
        JTextField tfEstimasi = new JTextField("1", 6);
        JTextField tfHarga = new JTextField("25000", 10);

        JComboBox<Sampah> cbBahan = new JComboBox<>();
        for (Sampah s : mitra.getDaftarSampah()) cbBahan.addItem(s);
        JTextField tfQtyBahan = new JTextField("1.0", 6);
        JComboBox<String> cbSatuan = new JComboBox<>(new String[]{"kg", "gram", "unit"});

        List<BahanBlueprint> resepSementara = new ArrayList<>();
        DefaultTableModel mTemp = UIUtil.readOnlyModel("Bahan Baku", "Kebutuhan/Unit", "Satuan");
        JTable tTemp = UIUtil.table(mTemp);

        JButton btnAddItem = new JButton("+ Tambah ke Resep");
        btnAddItem.addActionListener(e -> {
            try {
                Sampah s = (Sampah) cbBahan.getSelectedItem();
                if (s == null) throw new ValidasiException("Pilih bahan baku terlebih dahulu.");
                double q = FormatUtil.parseDouble(tfQtyBahan.getText(), "Kebutuhan bahan");
                String sat = (String) cbSatuan.getSelectedItem();
                resepSementara.add(new BahanBlueprint(s.getNamaSampah(), q, sat));
                mTemp.addRow(new Object[]{s.getNamaSampah(), FormatUtil.angka(q), sat});
                tfQtyBahan.setText("");
            } catch (ValidasiException ex) {
                UIUtil.error(this, ex.getMessage());
            }
        });

        JPanel panelForm = new JPanel(new GridBagLayout());
        int r = 0;
        UIUtil.addRow(panelForm, r++, "Nama Produk", tfNama);
        UIUtil.addRow(panelForm, r++, "Kategori", tfKategori);
        UIUtil.addRow(panelForm, r++, "Deskripsi", tfDeskripsi);
        UIUtil.addRow(panelForm, r++, "Estimasi Hasil/Batch", tfEstimasi);
        UIUtil.addRow(panelForm, r++, "Harga Jual (Rp)", tfHarga);

        JPanel barisResep = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barisResep.add(cbBahan);
        barisResep.add(tfQtyBahan);
        barisResep.add(cbSatuan);
        barisResep.add(btnAddItem);
        UIUtil.addRow(panelForm, r++, "Tambah Bahan Resep", barisResep);

        JPanel dialogRoot = new JPanel(new BorderLayout(8, 8));
        dialogRoot.add(panelForm, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(tTemp);
        sp.setPreferredSize(new Dimension(480, 130));
        dialogRoot.add(UIUtil.titled("Daftar Bahan Blueprint", sp), BorderLayout.CENTER);

        int res = JOptionPane.showConfirmDialog(this, dialogRoot,
                "Buat Blueprint Kerajinan Baru", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                BlueprintKerajinan baru = repo.buatBlueprintBaru(
                        tfNama.getText(), tfKategori.getText(), tfDeskripsi.getText(),
                        tfEstimasi.getText(), tfHarga.getText(), resepSementara);
                refresh();
                cbBlueprint.setSelectedItem(baru);
                UIUtil.info(this, "Blueprint '" + baru.getNamaProduk() + "' berhasil disimpan.");
            } catch (ValidasiException ex) {
                UIUtil.error(this, ex.getMessage());
            }
        }
    }

    private class BarisBahanTambahan extends JPanel {
        final JComboBox<Sampah> cbSampah = new JComboBox<>();
        final JTextField tfJumlah = new JTextField(7);
        final JLabel lblStok = new JLabel();

        BarisBahanTambahan() {
            setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            muatUlangSampah();
            updateInfoStok();

            cbSampah.addActionListener(e -> {
                updateInfoStok();
                perbaruiSimulasi();
            });
            tfJumlah.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    perbaruiSimulasi();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    perbaruiSimulasi();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    perbaruiSimulasi();
                }
            });

            JButton btnHapus = new JButton("Hapus");
            btnHapus.addActionListener(e -> hapusBarisBahan(this));

            add(new JLabel("Bahan:"));
            add(cbSampah);
            add(new JLabel("Kebutuhan/Batch (kg):"));
            add(tfJumlah);
            add(lblStok);
            add(btnHapus);
        }

        void muatUlangSampah() {
            Object sel = cbSampah.getSelectedItem();
            cbSampah.removeAllItems();
            for (Sampah s : mitra.getDaftarSampah()) cbSampah.addItem(s);
            if (sel != null) cbSampah.setSelectedItem(sel);
        }

        void updateInfoStok() {
            Sampah s = (Sampah) cbSampah.getSelectedItem();
            if (s != null) {
                lblStok.setText("| Stok: " + FormatUtil.satuan(s.getStokTersedia(), s.getSatuan()));
            } else {
                lblStok.setText("| Stok: -");
            }
        }
    }
}
