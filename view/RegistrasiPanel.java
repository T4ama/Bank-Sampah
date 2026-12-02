package view;

import exception.ValidasiException;
import model.Mitra;
import model.Wilayah;
import repository.DataRepository;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RegistrasiPanel extends JPanel {
    private final DataRepository repo;
    private final boolean modeMitra;
    private final JTextField tfNama = new JTextField(20);
    private final JTextField tfUsername = new JTextField(20);
    private final JPasswordField pfPassword = new JPasswordField(20);
    private final JPasswordField pfKonfirmasiPassword = new JPasswordField(20);

    // Field khusus Mitra (pengisian manual tanpa dropdown wilayah)
    private final JTextField tfAlamat = new JTextField(20);
    private final JTextField tfProv = new JTextField(20);
    private final JTextField tfKota = new JTextField(20);
    private final JTextField tfKec = new JTextField(20);
    private final JTextField tfKel = new JTextField(20);
    private final JTextField tfModalAwal = new JTextField(20);

    // Field khusus Warga (dropdown provinsi mitra terdaftar -> dropdown mitra terdekat)
    private final JComboBox<String> cbProvinsi = new JComboBox<>();
    private final JComboBox<Mitra> cbMitraTerdekat = new JComboBox<>();
    private final JLabel lblAlamatMitra = new JLabel("-");

    public RegistrasiPanel(DataRepository repo, boolean modeMitra) {
        this.repo = repo;
        this.modeMitra = modeMitra;
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        int r = 0;
        UIUtil.addRow(this, r++, modeMitra ? "Nama Bank Sampah/Mitra" : "Nama Lengkap", tfNama);
        UIUtil.addRow(this, r++, "Username", tfUsername);
        UIUtil.addRow(this, r++, "Password", pfPassword);
        UIUtil.addRow(this, r++, "Konfirmasi Password", pfKonfirmasiPassword);

        if (modeMitra) {
            UIUtil.addRow(this, r++, "Alamat Lengkap", tfAlamat);
            UIUtil.addRow(this, r++, "Provinsi", tfProv);
            UIUtil.addRow(this, r++, "Kota/Kabupaten", tfKota);
            UIUtil.addRow(this, r++, "Kecamatan", tfKec);
            UIUtil.addRow(this, r++, "Kelurahan", tfKel);
            UIUtil.addRow(this, r++, "Modal Awal (Rp)", tfModalAwal);
        } else {
            cbMitraTerdekat.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Mitra) {
                        Mitra m = (Mitra) value;
                        Wilayah w = m.getWilayah();
                        if (w != null) {
                            setText(m.getNama() + " - Kel. " + w.getKelurahan() + ", Kec. " + w.getKecamatan());
                        } else {
                            setText(m.getNama());
                        }
                    }
                    return this;
                }
            });

            UIUtil.addRow(this, r++, "Wilayah Provinsi", cbProvinsi);
            UIUtil.addRow(this, r++, "Mitra Terdekat", cbMitraTerdekat);
            UIUtil.addRow(this, r++, "Alamat Lengkap", lblAlamatMitra);

            cbProvinsi.addActionListener(e -> filterMitraBerdasarkanProvinsi());
            cbMitraTerdekat.addActionListener(e -> perbaruiDetailMitra());
        }

        JButton btn = new JButton(modeMitra ? "Daftar Mitra" : "Daftar Warga");
        btn.addActionListener(e -> daftar());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 1;
        g.gridy = r;
        g.anchor = GridBagConstraints.EAST;
        g.insets = new Insets(10, 8, 5, 8);
        add(btn, g);

        String teksTip = modeMitra
                ? "Isi data lokasi dan wilayah mitra secara lengkap."
                : "Pilih provinsi yang tersedia, lalu pilih mitra terdekat sesuai lokasi Anda.";
        JLabel tip = new JLabel(teksTip);
        tip.setFont(tip.getFont().deriveFont(Font.ITALIC, 11f));
        g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = r + 1;
        g.gridwidth = 2;
        g.insets = new Insets(0, 8, 5, 8);
        add(tip, g);

        muatWilayah();
    }

    public final void muatWilayah() {
        if (modeMitra) return;
        String provSebelumnya = (String) cbProvinsi.getSelectedItem();
        cbProvinsi.removeAllItems();
        List<String> daftarProv = repo.getProvinsiDenganMitra();
        for (String p : daftarProv) {
            cbProvinsi.addItem(p);
        }
        if (provSebelumnya != null) {
            cbProvinsi.setSelectedItem(provSebelumnya);
        }
        filterMitraBerdasarkanProvinsi();
    }

    private void filterMitraBerdasarkanProvinsi() {
        String prov = (String) cbProvinsi.getSelectedItem();
        cbMitraTerdekat.removeAllItems();
        if (prov != null) {
            for (Mitra m : repo.getMitraByProvinsi(prov)) {
                cbMitraTerdekat.addItem(m);
            }
        }
        perbaruiDetailMitra();
    }

    private void perbaruiDetailMitra() {
        Mitra m = (Mitra) cbMitraTerdekat.getSelectedItem();
        if (m == null) {
            lblAlamatMitra.setText("<html><i>Belum ada mitra terdaftar pada provinsi ini.</i></html>");
        } else {
            lblAlamatMitra.setText("<html><b>" + m.getNama() + "</b><br/>" + m.getLokasiLengkap() + "</html>");
        }
    }

    private void daftar() {
        try {
            String pass = new String(pfPassword.getPassword());
            String konfirmasiPass = new String(pfKonfirmasiPassword.getPassword());
            if (modeMitra) {
                repo.registerMitra(tfNama.getText(), tfUsername.getText(), pass, konfirmasiPass,
                        tfAlamat.getText(), tfProv.getText(), tfKota.getText(), tfKec.getText(), tfKel.getText(),
                        tfModalAwal.getText());
                tfAlamat.setText("");
                tfProv.setText("");
                tfKota.setText("");
                tfKec.setText("");
                tfKel.setText("");
                tfModalAwal.setText("");
            } else {
                Mitra mitraDipilih = (Mitra) cbMitraTerdekat.getSelectedItem();
                repo.registerWarga(tfNama.getText(), tfUsername.getText(), pass, konfirmasiPass, mitraDipilih);
            }
            UIUtil.info(this, "Registrasi berhasil. Silakan login pada tab Login.");
            tfNama.setText("");
            tfUsername.setText("");
            pfPassword.setText("");
            pfKonfirmasiPassword.setText("");
            muatWilayah();
        } catch (ValidasiException ex) {
            UIUtil.error(this, ex.getMessage());
        }
    }
}
