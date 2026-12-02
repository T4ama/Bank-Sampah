package view;

import model.Mitra;
import model.User;
import model.Warga;
import repository.DataRepository;

import javax.swing.*;

public class DashboardFactory {
    public JFrame buat(User user, DataRepository repo) {
        if ("WARGA".equals(user.getPeran())) {
            return new WargaDashboardFrame((Warga) user, repo);
        } else if ("MITRA".equals(user.getPeran())) {
            return new MitraDashboardFrame((Mitra) user, repo);
        }
        throw new IllegalStateException("Peran tidak dikenali: " + user.getPeran());
    }
}
