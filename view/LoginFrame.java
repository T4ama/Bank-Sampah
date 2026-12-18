package view;

import exception.ValidasiException;
import model.User;
import repository.DataRepository;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final DataRepository repo;
    private final DashboardFactory dashboardFactory = new DashboardFactory();
    private final JTextField tfUsername = new JTextField(18);
    private final JPasswordField pfPassword = new JPasswordField(18);

    public LoginFrame(DataRepository repo) {
        super("Bank Sampah - Masuk");
        this.repo = repo;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(540, 580);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UIUtil.header("Sistem Manajemen Bank Sampah", "Setor, daur ulang, dan jual dengan mudah"), BorderLayout.NORTH);

        RegistrasiPanel regWarga = new RegistrasiPanel(repo, false);
        RegistrasiPanel regMitra = new RegistrasiPanel(repo, true);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Login", buatPanelLogin());
        tabs.addTab("Daftar Warga", regWarga);
        tabs.addTab("Daftar Mitra", regMitra);
        tabs.addChangeListener(e -> {
            regWarga.muatWilayah();
            regMitra.muatWilayah();
        });
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buatPanelLogin() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        UIUtil.addRow(p, 0, "Username", tfUsername);
        UIUtil.addRow(p, 1, "Password", pfPassword);
        JButton btn = new JButton("Masuk");
        btn.addActionListener(e -> login());
        pfPassword.addActionListener(e -> login());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 1;
        g.gridy = 2;
        g.anchor = GridBagConstraints.EAST;
        g.insets = new Insets(10, 8, 10, 8);
        p.add(btn, g);

        JTextArea demo = new JTextArea("Akun demo:\n"
                + "  Warga  -> username: budi    | password: warga123 (Mitra Bandung)\n"
                + "  Warga  -> username: siti    | password: warga123 (Mitra Jakarta)\n"
                + "  Mitra  -> username: mitra   | password: mitra123 (Bandung)\n"
                + "  Mitra  -> username: mitra2  | password: mitra123 (Jakarta)");
        demo.setEditable(false);
        demo.setOpaque(false);
        demo.setFont(UIUtil.FONT_MONO);
        g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 2;
        g.insets = new Insets(20, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;
        p.add(demo, g);

        g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 4;
        g.weighty = 1;
        p.add(new JLabel(), g);
        return p;
    }

    private void login() {
        try {
            User user = repo.login(tfUsername.getText(), new String(pfPassword.getPassword()));
            JFrame dashboard = dashboardFactory.buat(user, repo);
            pfPassword.setText("");
            dashboard.setVisible(true);
            dispose();
        } catch (ValidasiException ex) {
            UIUtil.error(this, ex.getMessage());
        }
    }
}
