package view;

import model.Mitra;
import model.User;
import model.Warga;
import service.ServiceContext;

import javax.swing.*;

public class DashboardFactory {
    public JFrame buat(User user, ServiceContext ctx) {
        if ("WARGA".equals(user.getPeran())) {
            return new WargaDashboardFrame((Warga) user, ctx);
        } else if ("MITRA".equals(user.getPeran())) {
            return new MitraDashboardFrame((Mitra) user, ctx);
        }
        throw new IllegalStateException("Peran tidak dikenali: " + user.getPeran());
    }
}
