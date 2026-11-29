package view;

import exception.ValidasiException;
import model.Wilayah;
import service.ServiceContext;

import javax.swing.*;
import java.awt.*;

public class RegistrasiPanel extends JPanel {
    private final ServiceContext ctx;
    private final boolean modeMitra;
    private final JTextField tfNama = new JTextField(20);
    private final JTextField tfUsername = new JTextField(20);
    private final JPasswordField pfPassword = new JPasswordField(20);
    private final JTextField tfAlamat = new JTextField(20);
    private final JComboBox<Wilayah> cbWilayah = new JComboBox<>();
    private final JTextField tfProv = new JTextField(20);
    private final JTextField tfKota = new JTextField(20);
    private final JTextField tfKec = new JTextField(20);
    private final JTextField tfKel = new JTextField(20);

    public RegistrasiPanel(ServiceContext ctx, boolean modeMitra) {
        this.ctx = ctx;
        this.modeMitra = modeMitra;
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        int r = 0;
        UIUtil.addRow(this, r++, modeMitra ? "Nama Bank Sampah/Mitra" : "Nama Lengkap", tfNama);
        UIUtil.addRow(this, r++, "Username", tfUsername);
        UIUtil.addRow(this, r++, "Password", pfPassword);
        if (modeMitra) UIUtil.addRow(this, r++, "Alamat", tfAlamat);
        UIUtil.addRow(this, r++, "Pilih Wilayah", cbWilayah);
        UIUtil.addRow(this, r++, "Provinsi", tfProv);
        UIUtil.addRow(this, r++, "Kota", tfKota);
        UIUtil.addRow(this, r++, "Kecamatan", tfKec);
        UIUtil.addRow(this, r++, "Kelurahan", tfKel);

        JButton btn = new JButton(modeMitra ? "Daftar Mitra" : "Daftar Warga");
        btn.addActionListener(e -> daftar());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 1;
        g.gridy = r;
        g.anchor = GridBagConstraints.EAST;
        g.insets = new Insets(10, 8, 5, 8);
        add(btn, g);

        JLabel tip = new JLabel("Pilih wilayah yang ada, atau ubah isian di bawahnya untuk membuat wilayah baru.");
        tip.setFont(tip.getFont().deriveFont(Font.ITALIC, 11f));
        g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = r + 1;
        g.gridwidth = 2;
        g.insets = new Insets(5, 8, 5, 8);
        add(tip, g);

        cbWilayah.addActionListener(e -> isiDariCombo());
        muatWilayah();
    }

    public final void muatWilayah() {
        cbWilayah.removeAllItems();
        for (Wilayah w : ctx.repo.getDaftarWilayah()) cbWilayah.addItem(w);
        isiDariCombo();
    }

    private void isiDariCombo() {
        Wilayah w = (Wilayah) cbWilayah.getSelectedItem();
        if (w == null) return;
        tfProv.setText(w.getProvinsi());
        tfKota.setText(w.getKota());
        tfKec.setText(w.getKecamatan());
        tfKel.setText(w.getKelurahan());
    }

    private void daftar() {
        try {
            String pass = new String(pfPassword.getPassword());
            if (modeMitra) {
                ctx.authService.registerMitra(tfNama.getText(), tfUsername.getText(), pass, tfAlamat.getText(),
                        tfProv.getText(), tfKota.getText(), tfKec.getText(), tfKel.getText());
            } else {
                ctx.authService.registerWarga(tfNama.getText(), tfUsername.getText(), pass,
                        tfProv.getText(), tfKota.getText(), tfKec.getText(), tfKel.getText());
            }
            UIUtil.info(this, "Registrasi berhasil. Silakan login pada tab Login.");
            tfNama.setText("");
            tfUsername.setText("");
            pfPassword.setText("");
            tfAlamat.setText("");
            muatWilayah();
        } catch (ValidasiException ex) {
            UIUtil.error(this, ex.getMessage());
        }
    }
}
