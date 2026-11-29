import service.DataSeeder;
import service.ServiceContext;
import view.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
            }
            ServiceContext ctx = new ServiceContext();
            DataSeeder.seed(ctx);
            new LoginFrame(ctx).setVisible(true);
        });
    }
}
