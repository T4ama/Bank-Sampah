package view;

import exception.SaldoTidakCukupException;
import exception.ValidasiException;
import model.FormatUtil;
import model.PenarikanSaldo;
import model.SetoranSampah;
import model.Transaksi;
import model.Warga;
import repository.DataRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class WargaDashboardFrame extends JFrame {
    private final Warga warga;
    private final DataRepository repo;
    private final JLabel lblSaldo = new JLabel();
    private final JLabel lblRingkasan = new JLabel();
    private final JTextField tfNominal = new JTextField(14);

    private final DefaultTableModel modelSetoran = UIUtil.readOnlyModel(
            "ID", "Tanggal", "Mitra", "Total Berat", "Total Nominal");
    private final JTable tabelSetoran = UIUtil.table(modelSetoran);

    private final DefaultTableModel modelPenarikan = UIUtil.readOnlyModel(
            "ID", "Tanggal", "Nominal Penarikan", "Saldo Sebelum", "Saldo Sesudah");
    private final JTable tabelPenarikan = UIUtil.table(modelPenarikan);

    private final JTabbedPane tabRiwayat = new JTabbedPane();
    private final JTextArea areaStruk = new JTextArea(8, 30);

    public WargaDashboardFrame(Warga warga, DataRepository repo) {
        super("Dashboard Warga - " + warga.getNama());
        this.warga = warga;
        this.repo = repo;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 660);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        add(UIUtil.header("Dashboard Warga - " + warga.getNama(), warga.tampilkanDashboard()), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);
        refresh();
    }

    private JComponent buatKonten() {
        JPanel kiri = new JPanel(new GridBagLayout());
        kiri.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 6));
        int r = 0;
        UIUtil.addRow(kiri, r++, "Nama", new JLabel(warga.getNama()));
        UIUtil.addRow(kiri, r++, "Username", new JLabel(warga.getUsername()));
        UIUtil.addRow(kiri, r++, "Peran", new JLabel(warga.getPeran()));
        UIUtil.addRow(kiri, r++, "Lokasi Lengkap", new JLabel("<html>" + warga.getLokasiLengkap() + "</html>"));
        lblSaldo.setFont(lblSaldo.getFont().deriveFont(Font.BOLD, 22f));
        lblSaldo.setForeground(UIUtil.HIJAU);
        UIUtil.addRow(kiri, r++, "Saldo", lblSaldo);
        UIUtil.addRow(kiri, r++, "Ringkasan", lblRingkasan);

        JPanel tarik = new JPanel(new GridBagLayout());
        tarik.setBorder(BorderFactory.createTitledBorder("Tarik Tunai"));
        UIUtil.addRow(tarik, 0, "Nominal (Rp)", tfNominal);
        JButton btnTarik = new JButton("Tarik Tunai");
        btnTarik.setBackground(UIUtil.HIJAU);
        btnTarik.setForeground(Color.WHITE);
        btnTarik.addActionListener(e -> tarikTunai());
        tfNominal.addActionListener(e -> tarikTunai());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 1;
        g.gridy = 1;
        g.anchor = GridBagConstraints.EAST;
        g.insets = new Insets(5, 8, 8, 8);
        tarik.add(btnTarik, g);

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());

        JPanel kolomKiri = new JPanel(new BorderLayout(0, 10));
        kolomKiri.add(kiri, BorderLayout.NORTH);
        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.add(tarik, BorderLayout.NORTH);
        kolomKiri.add(tengah, BorderLayout.CENTER);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(btnLogout);
        kolomKiri.add(bawah, BorderLayout.SOUTH);
        kolomKiri.setPreferredSize(new Dimension(360, 0));

        tabelSetoran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tabelPenarikan.clearSelection();
                tampilkanStrukSetoran();
            }
        });
        tabelPenarikan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tabelSetoran.clearSelection();
                tampilkanStrukPenarikan();
            }
        });

        tabRiwayat.addTab("Riwayat Setoran", new JScrollPane(tabelSetoran));
        tabRiwayat.addTab("Riwayat Penarikan Saldo", new JScrollPane(tabelPenarikan));
        tabRiwayat.addChangeListener(e -> areaStruk.setText(""));

        areaStruk.setEditable(false);
        areaStruk.setFont(UIUtil.FONT_MONO);
        JSplitPane kanan = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                UIUtil.titled("Riwayat Transaksi Warga", tabRiwayat),
                UIUtil.titled("Detail Struk (pilih baris transaksi)", new JScrollPane(areaStruk)));
        kanan.setResizeWeight(0.6);

        JPanel root = new JPanel(new BorderLayout(10, 0));
        root.setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 12));
        root.add(kolomKiri, BorderLayout.WEST);
        root.add(kanan, BorderLayout.CENTER);
        return root;
    }

    private void tarikTunai() {
        try {
            PenarikanSaldo catatan = repo.prosesTarikTunai(warga, tfNominal.getText());
            tfNominal.setText("");
            refresh();
            tabRiwayat.setSelectedIndex(1);
            areaStruk.setText(catatan.cetakStruk());
            areaStruk.setCaretPosition(0);
            UIUtil.info(this, "Penarikan " + FormatUtil.rp(catatan.getNominal()) + " berhasil.");
        } catch (SaldoTidakCukupException | ValidasiException ex) {
            UIUtil.error(this, ex.getMessage());
        }
    }

    private void refresh() {
        lblSaldo.setText(FormatUtil.rp(warga.getSaldo()));
        lblRingkasan.setText("<html>" + warga.getDaftarSetoran().size() + "x setoran | "
                + warga.getDaftarPenarikan().size() + "x penarikan<br/>"
                + "Total ditarik: <b>" + FormatUtil.rp(warga.getTotalPenarikan()) + "</b></html>");

        modelSetoran.setRowCount(0);
        for (SetoranSampah s : warga.getDaftarSetoran()) {
            Transaksi t = s;
            modelSetoran.addRow(new Object[]{
                    "#" + s.getIdSetoran(),
                    s.getTanggalSetoran().format(FormatUtil.TANGGAL),
                    s.getMitra().getNama(),
                    FormatUtil.kg(s.getTotalBerat()),
                    FormatUtil.rp(t.hitungTotalNominal())
            });
        }

        modelPenarikan.setRowCount(0);
        for (PenarikanSaldo p : warga.getDaftarPenarikan()) {
            modelPenarikan.addRow(new Object[]{
                    "#" + p.getIdPenarikan(),
                    p.getTanggalPenarikan().format(FormatUtil.TANGGAL),
                    FormatUtil.rp(p.getNominal()),
                    FormatUtil.rp(p.getSaldoSebelum()),
                    FormatUtil.rp(p.getSaldoSesudah())
            });
        }
        areaStruk.setText("");
    }

    private void tampilkanStrukSetoran() {
        int row = tabelSetoran.getSelectedRow();
        if (row < 0 || row >= warga.getDaftarSetoran().size()) return;
        Transaksi t = warga.getDaftarSetoran().get(row);
        areaStruk.setText(t.cetakStruk());
        areaStruk.setCaretPosition(0);
    }

    private void tampilkanStrukPenarikan() {
        int row = tabelPenarikan.getSelectedRow();
        if (row < 0 || row >= warga.getDaftarPenarikan().size()) return;
        Transaksi t = warga.getDaftarPenarikan().get(row);
        areaStruk.setText(t.cetakStruk());
        areaStruk.setCaretPosition(0);
    }

    private void logout() {
        warga.logout();
        dispose();
        new LoginFrame(repo).setVisible(true);
    }
}
