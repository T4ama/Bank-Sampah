package view;

import exception.SaldoTidakCukupException;
import exception.ValidasiException;
import model.FormatUtil;
import model.ItemSampah;
import model.Mitra;
import model.Sampah;
import model.SetoranSampah;
import model.Warga;
import repository.DataRepository;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SetorPanel extends JPanel {
    private final Mitra mitra;
    private final DataRepository repo;
    private final Runnable onChange;

    private final JComboBox<Warga> cbWarga = new JComboBox<>();
    private final JLabel lblInfoWarga = new JLabel("-");
    private final JPanel panelDaftarBaris = new JPanel();
    private final List<BarisItemSetoran> daftarBaris = new ArrayList<>();

    private final JLabel lblTotalBerat = new JLabel("Total Berat: 0 kg");
    private final JLabel lblTotalSaldo = new JLabel("Total Saldo Diperoleh: Rp 0");
    private final JButton btnProses = new JButton("Konfirmasi & Simpan Setoran");

    public SetorPanel(Mitra mitra, DataRepository repo, Runnable onChange) {
        this.mitra = mitra;
        this.repo = repo;
        this.onChange = onChange;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formWarga = new JPanel(new GridBagLayout());
        formWarga.setBorder(BorderFactory.createTitledBorder("1. Informasi Warga Penyetor (Warga Terdaftar di Mitra Ini)"));
        UIUtil.addRow(formWarga, 0, "Pilih Warga", cbWarga);
        UIUtil.addRow(formWarga, 1, "Detail Warga", lblInfoWarga);
        cbWarga.addActionListener(e -> perbaruiInfoWarga());

        JPanel panelTengah = new JPanel(new BorderLayout(6, 6));
        panelTengah.setBorder(BorderFactory.createTitledBorder("2. Daftar Item Setoran Sampah"));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambahItem = new JButton("+ Tambah Item Sampah");
        btnTambahItem.addActionListener(e -> tambahBarisItem());
        JButton btnReset = new JButton("Reset Form");
        btnReset.addActionListener(e -> resetForm());
        toolbar.add(btnTambahItem);
        toolbar.add(btnReset);
        JLabel infoDuplikat = new JLabel("Jenis sampah yang sama pada beberapa baris akan digabung otomatis saat disimpan.");
        infoDuplikat.setFont(infoDuplikat.getFont().deriveFont(Font.ITALIC, 11f));
        toolbar.add(infoDuplikat);
        panelTengah.add(toolbar, BorderLayout.NORTH);

        panelDaftarBaris.setLayout(new BoxLayout(panelDaftarBaris, BoxLayout.Y_AXIS));
        JScrollPane scrollBaris = new JScrollPane(panelDaftarBaris);
        scrollBaris.getVerticalScrollBar().setUnitIncrement(16);
        panelTengah.add(scrollBaris, BorderLayout.CENTER);

        lblTotalBerat.setFont(lblTotalBerat.getFont().deriveFont(Font.BOLD, 14f));
        lblTotalSaldo.setFont(lblTotalSaldo.getFont().deriveFont(Font.BOLD, 16f));
        lblTotalSaldo.setForeground(UIUtil.HIJAU);

        JPanel ringkasanKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        ringkasanKiri.add(lblTotalBerat);
        ringkasanKiri.add(lblTotalSaldo);

        btnProses.setBackground(UIUtil.HIJAU);
        btnProses.setForeground(Color.WHITE);
        btnProses.setFont(btnProses.getFont().deriveFont(Font.BOLD, 13f));
        btnProses.addActionListener(e -> simpanSetoran());

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(6, 4, 2, 4));
        bawah.add(ringkasanKiri, BorderLayout.WEST);
        bawah.add(btnProses, BorderLayout.EAST);

        add(formWarga, BorderLayout.NORTH);
        add(panelTengah, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        tambahBarisItem();
        refresh();
    }

    public final void refresh() {
        Object wargaTerpilih = cbWarga.getSelectedItem();
        cbWarga.removeAllItems();
        // Hanya tampilkan warga yang terdaftar pada mitra ini
        for (Warga w : repo.getWargaByMitra(mitra)) {
            cbWarga.addItem(w);
        }
        if (wargaTerpilih != null) {
            cbWarga.setSelectedItem(wargaTerpilih);
        }
        perbaruiInfoWarga();
        for (BarisItemSetoran baris : daftarBaris) {
            baris.muatUlangSampah();
        }
        hitungTotalKeseluruhan();
    }

    private void perbaruiInfoWarga() {
        Warga w = (Warga) cbWarga.getSelectedItem();
        if (w == null) {
            lblInfoWarga.setText("Belum ada warga yang terdaftar pada mitra ini.");
        } else {
            lblInfoWarga.setText("<html>Nama: <b>" + w.getNama() + "</b> | Lokasi: " + w.getWilayah()
                    + " | Saldo Saat Ini: <b>" + FormatUtil.rp(w.getSaldo()) + "</b></html>");
        }
    }

    private void tambahBarisItem() {
        BarisItemSetoran baris = new BarisItemSetoran();
        daftarBaris.add(baris);
        panelDaftarBaris.add(baris);
        panelDaftarBaris.revalidate();
        panelDaftarBaris.repaint();
        hitungTotalKeseluruhan();
    }

    private void hapusBarisItem(BarisItemSetoran baris) {
        if (daftarBaris.size() <= 1) {
            UIUtil.error(this, "Minimal harus terdapat satu item sampah dalam transaksi setoran.");
            return;
        }
        daftarBaris.remove(baris);
        panelDaftarBaris.remove(baris);
        panelDaftarBaris.revalidate();
        panelDaftarBaris.repaint();
        hitungTotalKeseluruhan();
    }

    private void resetForm() {
        daftarBaris.clear();
        panelDaftarBaris.removeAll();
        tambahBarisItem();
        panelDaftarBaris.revalidate();
        panelDaftarBaris.repaint();
    }

    private void hitungTotalKeseluruhan() {
        double totalBerat = 0.0;
        double totalSaldo = 0.0;
        for (BarisItemSetoran baris : daftarBaris) {
            baris.hitungEstimasiBaris();
            totalBerat += baris.getBeratValid();
            totalSaldo += baris.getSubtotalValid();
        }
        lblTotalBerat.setText("Total Berat: " + FormatUtil.kg(totalBerat));
        lblTotalSaldo.setText("Total Saldo Diperoleh: " + FormatUtil.rp(totalSaldo));
    }

    private void simpanSetoran() {
        Warga warga = (Warga) cbWarga.getSelectedItem();
        if (warga == null) {
            UIUtil.error(this, "Tidak ada warga terdaftar di mitra ini untuk disetorkan.");
            return;
        }

        List<ItemSampah> daftarInput = new ArrayList<>();
        try {
            for (int i = 0; i < daftarBaris.size(); i++) {
                BarisItemSetoran baris = daftarBaris.get(i);
                Sampah s = (Sampah) baris.cbSampah.getSelectedItem();
                if (s == null) {
                    throw new ValidasiException("Silakan pilih jenis sampah terlebih dahulu (baris #" + (i + 1) + ").");
                }
                double berat = FormatUtil.parseDouble(baris.tfBerat.getText(), "Berat sampah baris #" + (i + 1));
                daftarInput.add(new ItemSampah(s, berat));
            }

            SetoranSampah setoran = repo.prosesSetoranMultiItem(mitra, warga, daftarInput);
            resetForm();
            onChange.run();
            UIUtil.showStruk(this, setoran.cetakStruk());
        } catch (SaldoTidakCukupException | ValidasiException ex) {
            UIUtil.error(this, ex.getMessage());
        }
    }

    private class BarisItemSetoran extends JPanel {
        final JComboBox<Sampah> cbSampah = new JComboBox<>();
        final JTextField tfBerat = new JTextField(7);
        final JLabel lblHarga = new JLabel("Harga: Rp 0/kg");
        final JLabel lblSubtotal = new JLabel("Subtotal: Rp 0");

        BarisItemSetoran() {
            setLayout(new FlowLayout(FlowLayout.LEFT, 8, 5));
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 225, 225)));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

            muatUlangSampah();
            hitungEstimasiBaris();

            cbSampah.addActionListener(e -> hitungTotalKeseluruhan());
            tfBerat.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    hitungTotalKeseluruhan();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    hitungTotalKeseluruhan();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    hitungTotalKeseluruhan();
                }
            });

            JButton btnHapus = new JButton("Hapus");
            btnHapus.addActionListener(e -> hapusBarisItem(this));

            lblSubtotal.setFont(lblSubtotal.getFont().deriveFont(Font.BOLD));
            lblSubtotal.setForeground(UIUtil.HIJAU);

            add(new JLabel("Jenis:"));
            add(cbSampah);
            add(new JLabel("Berat (kg):"));
            add(tfBerat);
            add(lblHarga);
            add(new JLabel("|"));
            add(lblSubtotal);
            add(btnHapus);
        }

        void muatUlangSampah() {
            Object sel = cbSampah.getSelectedItem();
            cbSampah.removeAllItems();
            for (Sampah s : mitra.getDaftarSampah()) cbSampah.addItem(s);
            if (sel != null) cbSampah.setSelectedItem(sel);
        }

        void hitungEstimasiBaris() {
            Sampah s = (Sampah) cbSampah.getSelectedItem();
            if (s == null) {
                lblHarga.setText("Harga: -");
                lblSubtotal.setText("Subtotal: Rp 0");
                return;
            }
            lblHarga.setText("Harga: " + FormatUtil.rp(s.getHargaPerKg()) + "/" + s.getSatuan());
            double b = getBeratValid();
            double sub = (b > 0) ? s.getHargaPerKg() * b : 0.0;
            lblSubtotal.setText("Subtotal: " + FormatUtil.rp(sub));
        }

        double getBeratValid() {
            try {
                String t = tfBerat.getText().trim().replace(',', '.');
                if (t.isEmpty()) return 0.0;
                double v = Double.parseDouble(t);
                return (v > 0) ? v : 0.0;
            } catch (NumberFormatException ex) {
                return 0.0;
            }
        }

        double getSubtotalValid() {
            Sampah s = (Sampah) cbSampah.getSelectedItem();
            double b = getBeratValid();
            return (s != null && b > 0) ? s.getHargaPerKg() * b : 0.0;
        }
    }
}
