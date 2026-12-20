
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class UserManagementPanel extends JPanel {

    private DefaultTableModel model;
    private JLabel totalLabel;

    public UserManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(242, 246, 252));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Registered Shopkeepers");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(20, 35, 60));

        totalLabel = new JLabel("Total Shopkeepers: 0");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 15));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setBackground(new Color(59, 130, 246));
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { refreshButton.setBackground(new Color(40, 105, 210)); }
            public void mouseExited(java.awt.event.MouseEvent e) { refreshButton.setBackground(new Color(59, 130, 246)); }
        });
        refreshButton.addActionListener(e -> loadUsers());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(getBackground());

        JPanel heading = new JPanel(new GridLayout(2, 1, 5, 5));
        heading.setBackground(getBackground());
        heading.add(title);
        heading.add(totalLabel);

        top.add(heading, BorderLayout.WEST);
        top.add(refreshButton, BorderLayout.EAST);

        String[] columns = {
            "SL", "Shopkeeper Name", "Phone Number", "Username"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(new Color(235, 238, 243));
        table.setSelectionBackground(new Color(225, 237, 255));
        table.setSelectionForeground(new Color(25, 45, 75));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadUsers();
    }

    private void loadUsers() {

        model.setRowCount(0);

        File file = new File("users.csv");

        if (!file.exists()) {
            totalLabel.setText("Total Shopkeepers: 0");
            return;
        }

        int count = 0;

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file, StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|", -1);

                if (parts.length != 5) {
                    continue;
                }

                try {
                    String name = decode(parts[0]);
                    String phone = decode(parts[1]);
                    String username = decode(parts[2]);

                    count++;

                    model.addRow(new Object[]{
                        count, name, phone, username
                    });

                } catch (IllegalArgumentException ex) {
                    // Skip invalid records
                }
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                this,
                "Could not read users.csv"
            );
        }

        totalLabel.setText("Total Shopkeepers: " + count);
    }

    private String decode(String value) {
        byte[] decoded = Base64.getDecoder().decode(value);
        return new String(decoded, StandardCharsets.UTF_8);
    }

    public void refreshUsers() {
    loadUsers();
}
}
