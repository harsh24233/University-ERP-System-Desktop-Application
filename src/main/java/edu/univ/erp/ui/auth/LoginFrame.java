package edu.univ.erp.ui.auth;
import edu.univ.erp.auth.service.AuthService;
import edu.univ.erp.domain.Role;
import edu.univ.erp.domain.User;
import edu.univ.erp.ui.student.StudentDashboard;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;

//login screen for appropriate dashboard after authentication
public class LoginFrame extends JFrame {

    private final AuthService authService;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;
    private JLabel attemptsLabel;

    //builds ui and shows window
    public LoginFrame() {
        this.authService = new AuthService();
        initializeUI();

        setTitle("University ERP Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    //initializes background overlay and login panel
    private void initializeUI() {
        JLayeredPane layeredPane = new JLayeredPane();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        layeredPane.setPreferredSize(screenSize);
        JPanel backgroundPanel = createBackgroundPanel();
        backgroundPanel.setBounds(0, 0, screenSize.width, screenSize.height);
        JPanel overlay = new JPanel();
        overlay.setBackground(new Color(0, 0, 0, 40));
        overlay.setBounds(0, 0, screenSize.width, screenSize.height);
        overlay.setOpaque(true);
        JPanel loginPanel = createLoginPanel();
        int panelX = (screenSize.width - 400) / 2;
        int panelY = (screenSize.height - 420) / 2;
        loginPanel.setBounds(panelX, panelY, 400, 420);
        layeredPane.add(backgroundPanel, JLayeredPane.DEFAULT_LAYER);
        layeredPane.add(overlay, JLayeredPane.PALETTE_LAYER);
        layeredPane.add(loginPanel, JLayeredPane.MODAL_LAYER);
        setContentPane(layeredPane);
    }

    //loads background image or fallback gradient
    private JPanel createBackgroundPanel() {
        JPanel panel = new JPanel() {
            private BufferedImage backgroundImage = null;
            {
                boolean loaded = false;
                try {
                    InputStream imageStream = getClass().getResourceAsStream("/images/campus_bg.jpg");
                    if (imageStream != null) {
                        backgroundImage = ImageIO.read(imageStream);
                        imageStream.close();
                        loaded = true;
                    }
                } catch (Exception e) {
                    //nothing
                }

                if (!loaded) {
                    try {
                        java.io.File file = new java.io.File("src/main/resources/images/campus_bg.jpg");
                        if (file.exists()) {
                            backgroundImage = ImageIO.read(file);
                            loaded = true;
                        }
                    }
                    catch (Exception e) {
                        //continue
                    }
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                if (backgroundImage != null) {
                    g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
                else {
                    GradientPaint gradient = new GradientPaint(0, 0, new Color(135, 206, 250), 0, getHeight() / 2, new Color(176, 224, 230));
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, 0, getWidth(), getHeight() / 2);

                    gradient = new GradientPaint(0, getHeight() / 2, new Color(144, 238, 144), 0, getHeight(), new Color(34, 139, 34));
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, getHeight() / 2, getWidth(), getHeight() / 2);
                }
            }
        };
        panel.setLayout(null);
        return panel;
    }

    //creates login box ui inputs button labels
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(245, 242, 235, 240));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                g2d.setColor(new Color(200, 190, 180, 180));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            }
        };

        panel.setOpaque(false);
        panel.setLayout(null);

        JLabel titleLabel = new JLabel("LOGIN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Georgia", Font.BOLD, 42));
        titleLabel.setForeground(new Color(70, 60, 50));
        titleLabel.setBounds(0, 35, 400, 50);
        panel.add(titleLabel);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(new Color(80, 70, 60));
        userLabel.setBounds(50, 120, 100, 25);
        panel.add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(50, 148, 300, 40);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        usernameField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1), BorderFactory.createEmptyBorder(8, 15, 8, 15)));
        usernameField.setBackground(new Color(255, 255, 255, 230));
        panel.add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passLabel.setForeground(new Color(80, 70, 60));
        passLabel.setBounds(50, 205, 100, 25);
        panel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(50, 233, 300, 40);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        passwordField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1), BorderFactory.createEmptyBorder(8, 15, 8, 15)));
        passwordField.setBackground(new Color(255, 255, 255, 230));
        passwordField.addActionListener(e -> handleLogin());
        panel.add(passwordField);
        loginButton = new JButton("LOGIN") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color buttonColor;
                if (!isEnabled()) {
                    buttonColor = new Color(150, 150, 150);
                }
                else if (getModel().isPressed()) {
                    buttonColor = new Color(41, 128, 185);
                }
                else if (getModel().isRollover()) {
                    buttonColor = new Color(52, 152, 219);
                }
                else {
                    buttonColor = new Color(70, 160, 210);
                }

                g2d.setColor(buttonColor);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
            }
        };
        loginButton.setBounds(50, 295, 300, 45);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setContentAreaFilled(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> handleLogin());
        panel.add(loginButton);

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setBounds(50, 350, 300, 20);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(statusLabel);
        attemptsLabel = new JLabel(" ", SwingConstants.CENTER);
        attemptsLabel.setBounds(50, 375, 300, 20);
        attemptsLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        panel.add(attemptsLabel);

        return panel;
    }
    //handles login attempt validation lockout logic
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password");
            statusLabel.setForeground(new Color(192, 57, 43));
            attemptsLabel.setText(" ");
            return;
        }
        if (authService.isAccountLocked(username)) {
            statusLabel.setText("Account is LOCKED. Contact administrator.");
            statusLabel.setForeground(new Color(192, 57, 43));
            attemptsLabel.setText(" Access denied");
            attemptsLabel.setForeground(new Color(192, 57, 43));
            passwordField.setText("");
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Authenticating...");
        statusLabel.setText("Please wait...");
        statusLabel.setForeground(new Color(52, 152, 219));
        attemptsLabel.setText(" ");

        SwingWorker<User, Void> worker = new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                return authService.login(username, password);
            }
            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        statusLabel.setText("Login successful!");
                        statusLabel.setForeground(new Color(39, 174, 96));
                        attemptsLabel.setText("✓ Welcome back!");
                        attemptsLabel.setForeground(new Color(39, 174, 96));
                        Timer timer = new Timer(500, e -> {
                            dispose();
                            openDashboard(user);
                        });
                        timer.setRepeats(false);
                        timer.start();
                    }
                    else {
                        // NEW: Check if account is now locked
                        if (authService.isAccountLocked(username)) {
                            statusLabel.setText("Account LOCKED after 5 failed attempts!");
                            statusLabel.setForeground(new Color(192, 57, 43));
                            attemptsLabel.setText("🔒 Contact administrator to unlock");
                            attemptsLabel.setForeground(new Color(192, 57, 43));
                        }
                        else {
                            // NEW: Show remaining attempts
                            int remaining = authService.getRemainingAttempts(username);
                            statusLabel.setText("Incorrect username or password");
                            statusLabel.setForeground(new Color(192, 57, 43));

                            if (remaining > 0) {
                                attemptsLabel.setText("⚠ " + remaining + " attempt(s) remaining before lockout");
                                attemptsLabel.setForeground(new Color(230, 126, 34));
                            }
                            else {
                                attemptsLabel.setText(" ");
                            }
                        }

                        passwordField.setText("");
                        loginButton.setEnabled(true);
                        loginButton.setText("LOGIN");
                    }
                }
                catch (Exception e) {
                    statusLabel.setText("Login error occurred");
                    statusLabel.setForeground(new Color(192, 57, 43));
                    attemptsLabel.setText(" ");
                    loginButton.setEnabled(true);
                    loginButton.setText("LOGIN");
                }
            }
        };

        worker.execute();
    }
    //opens dashboard based on user role
    private void openDashboard(User user) {
        switch (user.getRole()) {
            case STUDENT:
                SwingUtilities.invokeLater(() -> new StudentDashboard(user));
                break;

            case INSTRUCTOR:
                new edu.univ.erp.ui.instructor.InstructorDashboard(user);
                break;

            case ADMIN:
                SwingUtilities.invokeLater(() -> new edu.univ.erp.ui.admin.AdminDashboard(user));
                break;
            default:
                JOptionPane.showMessageDialog(null, "Unknown role: " + user.getRole(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}