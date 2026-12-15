package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public final class UIUtil {
    public static final Color HIJAU = new Color(30, 130, 76);
    public static final Color HIJAU_MUDA = new Color(232, 245, 236);
    public static final Font FONT_JUDUL = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_BIASA = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 13);

    private UIUtil() {
    }

    public static JPanel header(String judul, String subjudul) {
        JPanel p = new JPanel(new GridLayout(0, 1));
        p.setBackground(HIJAU);
        p.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel a = new JLabel(judul);
        a.setFont(FONT_JUDUL);
        a.setForeground(Color.WHITE);
        p.add(a);
        JLabel b = new JLabel(subjudul);
        b.setForeground(new Color(220, 245, 228));
        p.add(b);
        return p;
    }

    public static void error(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Gagal", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showStruk(Component parent, String struk) {
        JTextArea area = new JTextArea(struk);
        area.setEditable(false);
        area.setFont(FONT_MONO);
        JOptionPane.showMessageDialog(parent, new JScrollPane(area), "Struk Transaksi", JOptionPane.PLAIN_MESSAGE);
    }

    public static DefaultTableModel readOnlyModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(24);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(t.getTableHeader().getFont().deriveFont(Font.BOLD));
        return t;
    }

    public static void addRow(JPanel p, int row, String label, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(5, 8, 5, 8);
        p.add(new JLabel(label), g);
        g = new GridBagConstraints();
        g.gridx = 1;
        g.gridy = row;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 8, 5, 8);
        p.add(c, g);
    }

    public static JPanel titled(String judul, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(judul));
        p.add(isi, BorderLayout.CENTER);
        return p;
    }
}
