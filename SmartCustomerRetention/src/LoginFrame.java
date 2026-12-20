
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class LoginFrame extends JFrame {

    private final Color NAVY = new Color(20, 35, 60);
    private final Color BLUE = new Color(45, 110, 220);
    private final Color BG = new Color(242, 246, 252);
    private final Color TEXT = new Color(35, 45, 60);

    private final String FILE_NAME = "users.csv";

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JTextField loginUsername;
    private JPasswordField loginPassword;

    private JTextField signupName;
    private JTextField signupPhone;
    private JTextField signupUsername;
    private JPasswordField signupPassword;
    private JPasswordField confirmPassword;

    public LoginFrame() {

        setTitle("Smart Customer Retention System - Login");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(BG);

        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createSignupPanel(), "SIGNUP");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");

        setVisible(true);

        
    }

    // ================= LOGIN PANEL =================

    private JPanel createLoginPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 2));
        panel.setBackground(BG);

        // Left branding section
        JPanel left = new JPanel();
        left.setBackground(NAVY);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(new EmptyBorder(100, 45, 60, 45));

        JLabel logo = new JLabel("SCRS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 42));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(
                "<html>Smart Customer<br>Retention System</html>"
        );
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
                "<html>Manage your shop customers, track purchases,<br>" +
                "and build stronger customer relationships.</html>"
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        description.setForeground(new Color(190, 205, 225));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(logo);
        left.add(Box.createVerticalStrut(45));
        left.add(title);
        left.add(Box.createVerticalStrut(20));
        left.add(description);
        left.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Customer Retention Made Smarter");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(new Color(170, 185, 205));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(footer);

        // Right login section
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(BG);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(40, 40, 40, 40));
        form.setPreferredSize(new Dimension(370, 430));

        JLabel heading = new JLabel("Welcome Back!");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 27));
        heading.setForeground(TEXT);

        JLabel subheading = new JLabel("Sign in to manage your shop");
        subheading.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subheading.setForeground(Color.GRAY);

        loginUsername = new JTextField();
        loginPassword = new JPasswordField();

        styleField(loginUsername);
        styleField(loginPassword);

        JButton loginButton = createButton("Login", BLUE);
        JButton signupButton = createButton("Create an Account", NAVY);

        loginButton.addActionListener(e -> loginUser());

        signupButton.addActionListener(e ->
                cardLayout.show(mainPanel, "SIGNUP")
        );

        form.add(heading);
        form.add(Box.createVerticalStrut(8));
        form.add(subheading);
        form.add(Box.createVerticalStrut(30));

        form.add(createLabel("Username"));
        form.add(Box.createVerticalStrut(7));
        form.add(loginUsername);

        form.add(Box.createVerticalStrut(18));
        form.add(createLabel("Password"));
        form.add(Box.createVerticalStrut(7));
        form.add(loginPassword);

        form.add(Box.createVerticalStrut(25));
        form.add(loginButton);

        form.add(Box.createVerticalStrut(12));
        form.add(signupButton);

        right.add(form);

        panel.add(left);
        panel.add(right);

        return panel;
    }

    // ================= SIGNUP PANEL =================

    private JPanel createSignupPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(30, 45, 30, 45));
        form.setPreferredSize(new Dimension(430, 550));

        JLabel heading = new JLabel("Create Shopkeeper Account");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 27));
        heading.setForeground(TEXT);

        JLabel subtitle = new JLabel("Create your shopkeeper account");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        signupName = new JTextField();
        signupPhone = new JTextField();
        signupUsername = new JTextField();
        signupPassword = new JPasswordField();
        confirmPassword = new JPasswordField();

        styleField(signupName);
        styleField(signupPhone);
        styleField(signupUsername);
        styleField(signupPassword);
        styleField(confirmPassword);

        JButton registerButton = createButton("Create Account", BLUE);
        JButton backButton = createButton("Back to Login", NAVY);

        registerButton.addActionListener(e -> registerUser());

        backButton.addActionListener(e ->
                cardLayout.show(mainPanel, "LOGIN")
        );

        form.add(heading);
        form.add(Box.createVerticalStrut(5));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(18));

        addSignupField(form, "Full Name", signupName);
        addSignupField(form, "Phone Number", signupPhone);
        addSignupField(form, "Username", signupUsername);
        addSignupField(form, "Password", signupPassword);
        addSignupField(form, "Confirm Password", confirmPassword);

        form.add(Box.createVerticalStrut(12));
        form.add(registerButton);

        form.add(Box.createVerticalStrut(10));
        form.add(backButton);

        panel.add(form);

        return panel;
    }

    // ================= LOGIN LOGIC =================

    private void loginUser() {

        String username = loginUsername.getText().trim();
        String password = new String(loginPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Please enter username and password.");
            return;
        }

        // Default Admin Login
        if (username.equals("admin") && password.equals("admin123")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Admin Login Successful!",
                    "Welcome",
                    JOptionPane.INFORMATION_MESSAGE
            );
            recordLoginActivity("System Administrator", "admin");
            dispose();
            SwingUtilities.invokeLater(() -> new SuperAdminDashboard().setVisible(true));
            return;
        }

        // Check registered User
        try (BufferedReader reader = new BufferedReader(
                new FileReader(FILE_NAME))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length != 5) {
                    continue;
                }

                String savedName = decode(data[0]);
                String savedPhone = decode(data[1]);
                String savedUsername = decode(data[2]);
                String savedSalt = data[3];
                String savedHash = data[4];

                if (username.equals(savedUsername)) {

                    String enteredHash;

                    try {
                        enteredHash = hashPassword(
                                password,
                                Base64.getDecoder().decode(savedSalt)
                        );
                    } catch (Exception ex) {
                        showMessage("Password verification failed.");
                        return;
                    }

                    if (enteredHash.equals(savedHash)) {
                        recordLoginActivity(savedName, savedUsername);
                        dispose();
                        SwingUtilities.invokeLater(() -> {
                            Main shopkeeperApp = new Main(savedUsername, savedName);
                            shopkeeperApp.setVisible(true);
                        });
                        return;
                    } else {
                        showMessage("Incorrect password.");
                        return;
                    }
                }
            }

            showMessage("Account not found. Please Sign Up.");

        } catch (IOException ex) {
            showMessage("No user account found. Please Sign Up first.");
        }
    }

    // ================= SIGNUP LOGIC =================

    private void registerUser() {

        String name = signupName.getText().trim();
        String phone = signupPhone.getText().trim();
        String username = signupUsername.getText().trim();

        String password = new String(signupPassword.getPassword());
        String confirm = new String(confirmPassword.getPassword());

        if (name.isEmpty() || phone.isEmpty() ||
                username.isEmpty() || password.isEmpty() ||
                confirm.isEmpty()) {

            showMessage("Please fill in all fields.");
            return;
        }

        if (username.contains("|")) {
            showMessage("Username cannot contain the | character.");
            return;
        }

        if (password.length() < 6) {
            showMessage("Password must contain at least 6 characters.");
            return;
        }

        if (!password.equals(confirm)) {
            showMessage("Passwords do not match.");
            return;
        }

        if (username.equalsIgnoreCase("admin")) {
            showMessage("This username is reserved.");
            return;
        }

            try {
            if (usernameExists(username)) {
                showMessage("This username is already registered.");
                return;
            }
        } catch (IOException ex) {
            showMessage("Error checking username: " + ex.getMessage());
            return;
        }
        try {

            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            String hashedPassword = hashPassword(password, salt);
            String encodedSalt = Base64.getEncoder().encodeToString(salt);

            String record =
                    encode(name) + "|" +
                    encode(phone) + "|" +
                    encode(username) + "|" +
                    encodedSalt + "|" +
                    hashedPassword;

            try (FileWriter writer = new FileWriter(FILE_NAME, true)) {
                writer.write(record + System.lineSeparator());
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Account created successfully!\nYou can now login.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            signupName.setText("");
            signupPhone.setText("");
            signupUsername.setText("");
            signupPassword.setText("");
            confirmPassword.setText("");

            loginUsername.setText(username);
            loginPassword.setText("");

            cardLayout.show(mainPanel, "LOGIN");

        } catch (Exception ex) {
            showMessage("Could not create account: " + ex.getMessage());
        }
    }

    // ================= HELPER METHODS =================

    private boolean usernameExists(String username) throws IOException {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return false;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 5) {

                    String savedUsername = decode(data[2]);

                    if (savedUsername.equalsIgnoreCase(username)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private String hashPassword(String password, byte[] salt)
            throws Exception {

        KeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                120000,
                256
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        return Base64.getEncoder().encodeToString(hash);
    }

    private String encode(String value) {

        return Base64.getEncoder().encodeToString(
                value.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String decode(String value) {

        return new String(
                Base64.getDecoder().decode(value),
                StandardCharsets.UTF_8
        );
    }

        // তোমার আগের শেষ method এখানেই থাকবে

    private void recordLoginActivity(String name, String username) {
        try {
            java.io.FileWriter writer =
                    new java.io.FileWriter("login_activity.csv", true);

            String encodedName = encode(name);
            String encodedUsername = encode(username);

            String dateTime = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            writer.write(encodedName + "|" + encodedUsername + "|" + dateTime
                    + System.lineSeparator());

            writer.close();

        } catch (java.io.IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Could not save login activity.");
        }
    }



    private void addSignupField(
            JPanel panel, String label, JComponent field) {

        panel.add(createLabel(label));
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(11));
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT);

        return label;
    }

    private void styleField(JComponent field) {

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(300, 40));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 222, 232)),
                new EmptyBorder(5, 10, 5, 10)
        ));

        field.setBackground(new Color(250, 251, 253));
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(300, 42));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        Color baseColor = color;
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { button.setBackground(baseColor.darker()); }
            public void mouseExited(java.awt.event.MouseEvent e) { button.setBackground(baseColor); }
        });

        return button;
    }

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Information",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ================= MAIN METHOD =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}
