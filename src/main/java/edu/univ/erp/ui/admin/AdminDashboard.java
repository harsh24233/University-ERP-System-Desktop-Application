package edu.univ.erp.ui.admin;
import edu.univ.erp.auth.service.AuthService;
import edu.univ.erp.auth.store.AuthDAO;
import edu.univ.erp.domain.User;
import edu.univ.erp.service.AdminService;
import java.util.HashMap;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;

//Admin Dashboard - Manage users, unlock accounts, maintenance mode
public class AdminDashboard extends JFrame {

    private final User currentUser;
    private final AuthService authService;
    private final AuthDAO authDAO;
    private final AdminService adminService;
    private JPanel contentPanel;
    private String currentView = "users";

    //colors
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SIDEBAR_COLOR = new Color(44, 62, 80);
    private final Color HOVER_COLOR = new Color(52, 73, 94);
    private final Color CONTENT_BG = new Color(236, 240, 241);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color DANGER_COLOR = new Color(231, 76, 60);

    public AdminDashboard(User user) {
        this.currentUser = user;
        this.authService = new AuthService();
        this.authDAO = new AuthDAO();
        this.adminService = new AdminService();

        initializeUI();

        setTitle("Admin Portal - " + user.getUsername());
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    //initializes whole UI structure
    private void initializeUI() {
        setLayout(new BorderLayout());
        add(createTopBar(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(CONTENT_BG);
        add(contentPanel, BorderLayout.CENTER);

        showUsersView();
    }
    //creates the top bar showing system title + admin info + logout button
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)));
        topBar.setPreferredSize(new Dimension(0, 70));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        leftPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(" University ERP - Admin Portal");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);
        leftPanel.add(titleLabel);

        if (adminService.isMaintenanceMode()) {
            JLabel maintenanceLabel = new JLabel("MAINTENANCE MODE ON");
            maintenanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            maintenanceLabel.setForeground(new Color(230, 126, 34));
            leftPanel.add(maintenanceLabel);
        }

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        rightPanel.setBackground(Color.WHITE);

        String displayName = (currentUser.getFullName() != null && !currentUser.getFullName().isEmpty()) ? currentUser.getFullName() : currentUser.getUsername();

        JLabel welcomeLabel = new JLabel("Admin: " + displayName + " (ID: " + currentUser.getUserId() + ")");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        welcomeLabel.setForeground(new Color(52, 73, 94));
        rightPanel.add(welcomeLabel);

        JButton logoutBtn = createStyledButton("Logout", DANGER_COLOR);
        logoutBtn.addActionListener(e -> logout());
        rightPanel.add(logoutBtn);

        topBar.add(leftPanel, BorderLayout.WEST);
        topBar.add(rightPanel, BorderLayout.EAST);

        return topBar;
    }
    // Creates left sidebar menu with navigation buttons
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        String[][] menuItems = {{ "👥", "Manage Users", "users" }, { "➕", "Create User", "create" }, { "🔓", "Unlock Accounts", "unlock" }, { "📚", "Manage Courses", "courses" }, { "📝", "Manage Sections", "sections" }, { "⚙️", "Maintenance Mode", "maintenance" }};
        for (String[] item : menuItems) {
            sidebar.add(createMenuButton(item[0], item[1], item[2]));
        }
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }
    //creates a styled sidebar menu button with hover + click behavior
    private JButton createMenuButton(String icon, String text, String view) {
        JButton btn = new JButton(icon + "  " + text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btn.setForeground(Color.WHITE);
        btn.setBackground(SIDEBAR_COLOR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(250, 50));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 30, 10, 10));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(HOVER_COLOR);
            }
            public void mouseExited(MouseEvent e) {
                if (!currentView.equals(view)) {
                    btn.setBackground(SIDEBAR_COLOR);
                }
            }
        });

        btn.addActionListener(e -> {
            currentView = view;
            switchView(view);
        });

        return btn;
    }
    //switches the main content panel to a different screen/view
    private void switchView(String view) {
        contentPanel.removeAll();
        switch (view) {
            case "users":
                contentPanel.add(createUsersView());
                break;
            case "create":
                contentPanel.add(createUserCreationView());
                break;
            case "unlock":
                contentPanel.add(createUnlockAccountsView());
                break;
            case "courses":
                contentPanel.add(createCoursesView());
                break;
            case "sections":
                contentPanel.add(createSectionsView());
                break;
            case "maintenance":
                contentPanel.add(createMaintenanceView());
                break;
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    //applies consistent styling to all JTables (header style, row height, alignment)
    private void configureTableAppearance(JTable table) {
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(52, 152, 219));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setOpaque(true);
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setBackground(new Color(52, 152, 219));
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setOpaque(true);
                label.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 2, 1, Color.WHITE), BorderFactory.createEmptyBorder(5, 5, 5, 5)));
                return label;
            }
        };

        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            String columnName = table.getColumnName(i);
            if (!columnName.equals("Username") && !columnName.equals("Full Name") &&
                    !columnName.equals("Title") && !columnName.equals("Department")) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
    }

    //displays list of all users with actions to manage each user
    private JPanel createUsersView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)), new EmptyBorder(20, 20, 20, 20)));
        JLabel titleLabel = new JLabel("👥 Manage Users");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton refreshBtn = createStyledButton("Refresh", PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> switchView("users"));
        headerPanel.add(refreshBtn, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);
        String[] columns = {"User ID", "Username", "Full Name", "Role", "Status", "Failed Attempts", "Actions"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };
        List<Map<String, Object>> users = adminService.getAllUsers();
        for (Map<String, Object> user : users) {
            model.addRow(new Object[]{
                    user.get("user_id"),
                    user.get("username"),
                    user.get("full_name"),
                    user.get("role"),
                    user.get("status"),
                    user.get("failed_attempts"),
                    "Manage"
            });
        }
        JTable table = new JTable(model);
        configureTableAppearance(table);
        table.getColumn("Actions").setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JButton btn = new JButton(value.toString());
                btn.setBackground(PRIMARY_COLOR);
                btn.setForeground(Color.WHITE);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setOpaque(true);
                return btn;
            }
        });
        table.getColumn("Actions").setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            private JButton button = new JButton();
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
                button.setText("Manage");
                button.setBackground(PRIMARY_COLOR);
                button.setForeground(Color.WHITE);
                button.setFont(new Font("Segoe UI", Font.BOLD, 12));
                button.setBorderPainted(false);
                button.setOpaque(true);
                button.addActionListener(e -> {int userId = (int) table.getValueAt(row, 0);String username = table.getValueAt(row, 1).toString();String status = table.getValueAt(row, 4).toString();manageUser(userId, username, status);});
                return button;
            }
        });
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    //displays all courses with options to add and delete courses
    private JPanel createCoursesView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)), new EmptyBorder(20, 20, 20, 20)));
        JLabel titleLabel = new JLabel("📚 Manage Courses");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton addCourseBtn = createStyledButton("+ Add Course", SUCCESS_COLOR);
        addCourseBtn.addActionListener(e -> showAddCourseDialog());
        buttonPanel.add(addCourseBtn);

        JButton refreshBtn = createStyledButton("Refresh", PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> switchView("courses"));
        buttonPanel.add(refreshBtn);

        headerPanel.add(buttonPanel, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);
        String[] columns = {"Course ID", "Code", "Title", "Credits", "Department", "Actions"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };

        List<Map<String, Object>> courses = adminService.getAllCourses();
        for (Map<String, Object> course : courses) {
            model.addRow(new Object[]{
                    course.get("course_id"),
                    course.get("course_code"),
                    course.get("title"),
                    course.get("credits"),
                    course.get("department"),
                    "Delete"
            });
        }
        JTable table = new JTable(model);
        configureTableAppearance(table);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.getColumn("Actions").setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JButton btn = new JButton(value.toString());
                btn.setBackground(DANGER_COLOR);
                btn.setForeground(Color.WHITE);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setOpaque(true);
                return btn;
            }
        });

        table.getColumn("Actions").setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            private JButton button = new JButton();

            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
                button.setText(value.toString());
                button.setBackground(DANGER_COLOR);
                button.setForeground(Color.WHITE);
                button.setFont(new Font("Segoe UI", Font.BOLD, 12));
                button.setBorderPainted(false);
                button.setOpaque(true);
                button.addActionListener(e -> {int courseId = (int) table.getValueAt(row, 0);String courseCode = table.getValueAt(row, 1).toString();String courseTitle = table.getValueAt(row, 2).toString();deleteCourse(courseId, courseCode, courseTitle);});
                return button;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
    //deletes selected course after confirmation
    private void deleteCourse(int courseId, String courseCode, String courseTitle) {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to DELETE course:\n" + courseCode + " - " + courseTitle + "?\n\n" + "This will fail if sections exist for this course.\n" + "This action cannot be undone!", "Confirm Delete Course", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            String result = adminService.deleteCourse(courseId);

            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(this, result.replace("SUCCESS: ", ""), "Success", JOptionPane.INFORMATION_MESSAGE);
                switchView("courses");
            }
            else {
                JOptionPane.showMessageDialog(this, result.replace("ERROR: ", ""), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    //shortcut to open users view on UI
    private void showUsersView() {
        switchView("users");
    }
    //displays all class sections with option to assign instructors
    private JPanel createSectionsView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("📝 Manage Sections");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton addSectionBtn = createStyledButton("+ Add Section", SUCCESS_COLOR);
        addSectionBtn.addActionListener(e -> showAddSectionDialog());
        buttonPanel.add(addSectionBtn);

        JButton refreshBtn = createStyledButton("Refresh", PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> switchView("sections"));
        buttonPanel.add(refreshBtn);

        headerPanel.add(buttonPanel, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);

        String[] columns = {"Section ID", "Code", "Title", "Instructor", "Capacity", "Enrolled", "Day", "Time", "Semester", "Actions"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9;
            }
        };

        List<Map<String, Object>> sections = adminService.getAllSections();
        for (Map<String, Object> section : sections) {
            model.addRow(new Object[]{
                    section.get("section_id"),
                    section.get("course_code"),
                    section.get("course_title"),
                    section.get("instructor_name") != null ? section.get("instructor_name") : "Unassigned",
                    section.get("capacity"),
                    section.get("enrolled_count"),
                    section.get("day_of_week"),
                    section.get("time_slot"),
                    section.get("semester") + " " + section.get("year"),
                    "Assign Instructor"
            });
        }

        JTable table = new JTable(model);
        configureTableAppearance(table);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        table.getColumn("Actions").setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JButton btn = new JButton(value.toString());
                btn.setBackground(PRIMARY_COLOR);
                btn.setForeground(Color.WHITE);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setOpaque(true);
                return btn;
            }
        });

        table.getColumn("Actions").setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            private JButton button = new JButton();

            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
                button.setText(value.toString());
                button.setBackground(PRIMARY_COLOR);
                button.setForeground(Color.WHITE);
                button.setFont(new Font("Segoe UI", Font.BOLD, 12));
                button.setBorderPainted(false);
                button.setOpaque(true);
                button.addActionListener(e -> {
                    int sectionId = (int) table.getValueAt(row, 0);
                    showAssignInstructorDialog(sectionId);
                });
                return button;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
    //create new user
    private JPanel createUserCreationView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("➕ Create New User");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formPanel.add(usernameLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        usernameField.setPreferredSize(new Dimension(300, 40));
        formPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passwordField.setPreferredSize(new Dimension(300, 40));
        formPanel.add(passwordField, gbc);

        // Role
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formPanel.add(roleLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"STUDENT", "INSTRUCTOR", "ADMIN"});
        roleCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        roleCombo.setPreferredSize(new Dimension(300, 40));
        formPanel.add(roleCombo, gbc);

        // Full Name
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        JLabel fullNameLabel = new JLabel("Full Name:");
        fullNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formPanel.add(fullNameLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField fullNameField = new JTextField(20);
        fullNameField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        fullNameField.setPreferredSize(new Dimension(300, 40));
        formPanel.add(fullNameField, gbc);

        // Department/Program
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        JLabel deptLabel = new JLabel("Department/Program:");
        deptLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formPanel.add(deptLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<String> deptCombo = new JComboBox<>(new String[]{
                "Computer Science", "Mathematics", "Physics", "Chemistry",
                "Biology", "Engineering", "Business Administration"
        });
        deptCombo.setEditable(true);
        deptCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        deptCombo.setPreferredSize(new Dimension(300, 40));
        formPanel.add(deptCombo, gbc);

        // Enrollment Date Selection
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        JLabel dateLabel = new JLabel("Enrollment Date:");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formPanel.add(dateLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        datePanel.setBackground(Color.WHITE);

        JRadioButton currentDateRadio = new JRadioButton("Use Current Date", true);
        currentDateRadio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        currentDateRadio.setBackground(Color.WHITE);

        JRadioButton customDateRadio = new JRadioButton("Custom Date");
        customDateRadio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        customDateRadio.setBackground(Color.WHITE);

        ButtonGroup dateGroup = new ButtonGroup();
        dateGroup.add(currentDateRadio);
        dateGroup.add(customDateRadio);

        JSpinner yearSpinner = new JSpinner(new SpinnerNumberModel(2025, 2020, 2030, 1));
        yearSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        yearSpinner.setEnabled(false);

        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        JComboBox<String> monthCombo = new JComboBox<>(months);
        monthCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        monthCombo.setEnabled(false);
        monthCombo.setSelectedIndex(java.util.Calendar.getInstance().get(java.util.Calendar.MONTH));

        JSpinner daySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 31, 1));
        daySpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        daySpinner.setEnabled(false);

        customDateRadio.addActionListener(e -> {
            yearSpinner.setEnabled(true);
            monthCombo.setEnabled(true);
            daySpinner.setEnabled(true);
        });

        currentDateRadio.addActionListener(e -> {
            yearSpinner.setEnabled(false);
            monthCombo.setEnabled(false);
            daySpinner.setEnabled(false);
        });

        datePanel.add(currentDateRadio);
        datePanel.add(customDateRadio);
        datePanel.add(new JLabel("Year:"));
        datePanel.add(yearSpinner);
        datePanel.add(new JLabel("Month:"));
        datePanel.add(monthCombo);
        datePanel.add(new JLabel("Day:"));
        datePanel.add(daySpinner);

        formPanel.add(datePanel, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("<html><i>Note: Enrollment date applies to STUDENT role only</i></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(127, 140, 141));
        formPanel.add(infoLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        JButton createBtn = createStyledButton("Create User", new Color(39, 174, 96));
        createBtn.setPreferredSize(new Dimension(200, 45));
        createBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = roleCombo.getSelectedItem().toString();
            String fullName = fullNameField.getText().trim();
            String department = deptCombo.getSelectedItem() != null ? deptCombo.getSelectedItem().toString() : "";

            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            java.sql.Date enrollmentDate = null;
            if (role.equals("STUDENT")) {
                if (customDateRadio.isSelected()) {
                    int year = (Integer) yearSpinner.getValue();
                    int month = monthCombo.getSelectedIndex();
                    int day = (Integer) daySpinner.getValue();

                    java.util.Calendar cal = java.util.Calendar.getInstance();
                    cal.set(year, month, day);
                    enrollmentDate = new java.sql.Date(cal.getTimeInMillis());
                } else {
                    enrollmentDate = new java.sql.Date(System.currentTimeMillis());
                }
            }
            createBtn.setEnabled(false);
            createBtn.setText("Creating...");
            String result = adminService.createUser(username, password, role, fullName, department, enrollmentDate);

            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(this, result.replace("SUCCESS: ", ""), "Success", JOptionPane.INFORMATION_MESSAGE);
                usernameField.setText("");
                passwordField.setText("");
                fullNameField.setText("");
                deptCombo.setSelectedIndex(0);
                currentDateRadio.setSelected(true);
                yearSpinner.setEnabled(false);
                monthCombo.setEnabled(false);
                daySpinner.setEnabled(false);
            }
            else {
                JOptionPane.showMessageDialog(this, result.replace("ERROR: ", ""), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        formPanel.add(createBtn, gbc);

        panel.add(formPanel, BorderLayout.CENTER);
        return panel;
    }

    //lists locked accounts and allows unlocking
    private JPanel createUnlockAccountsView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)), new EmptyBorder(20, 20, 20, 20)));

        JLabel titleLabel = new JLabel(" Locked Accounts");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton refreshBtn = createStyledButton("Refresh", PRIMARY_COLOR);
        refreshBtn.addActionListener(e -> switchView("unlock"));
        headerPanel.add(refreshBtn, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        String[] columns = {"User ID", "Username", "Full Name", "Role", "Locked At", "Failed Attempts", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        List<Map<String, Object>> lockedUsers = adminService.getLockedUsers();
        for (Map<String, Object> user : lockedUsers) {
            model.addRow(new Object[]{
                    user.get("user_id"),
                    user.get("username"),
                    user.get("full_name"),
                    user.get("role"),
                    user.get("locked_at") != null ? user.get("locked_at").toString() : "N/A",
                    user.get("failed_attempts"),
                    "Unlock"
            });
        }

        JTable table = new JTable(model);
        configureTableAppearance(table);
        table.getColumn("Action").setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JButton btn = new JButton("Unlock");
                btn.setBackground(SUCCESS_COLOR);
                btn.setForeground(Color.WHITE);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setOpaque(true);
                return btn;
            }
        });

        table.getColumn("Action").setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            private JButton button = new JButton();
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
                button.setText("Unlock");
                button.setBackground(SUCCESS_COLOR);
                button.setForeground(Color.WHITE);
                button.setFont(new Font("Segoe UI", Font.BOLD, 12));
                button.setBorderPainted(false);
                button.setOpaque(true);
                button.addActionListener(e -> {String username = table.getValueAt(row, 1).toString();unlockAccount(username);});
                return button;
            }
        });
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    //maintenance view
    private JPanel createMaintenanceView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)), new EmptyBorder(20, 20, 20, 20)));

        JLabel titleLabel = new JLabel(" Maintenance Mode");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        panel.add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(50, 50, 50, 50));

        boolean maintenanceMode = adminService.isMaintenanceMode();

        JLabel statusLabel = new JLabel("Current Status: " + (maintenanceMode ? "ON" : "OFF"));
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        statusLabel.setForeground(maintenanceMode ? new Color(230, 126, 34) : SUCCESS_COLOR);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(statusLabel);
        contentPanel.add(Box.createVerticalStrut(30));
        JLabel infoLabel = new JLabel("<html><center>When maintenance mode is ON:<br>" + "• Students cannot register or drop courses<br>" + "• Instructors cannot update grades<br>" + "• Admin functions remain active</center></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(infoLabel);

        contentPanel.add(Box.createVerticalStrut(40));

        JButton toggleBtn = new JButton(maintenanceMode ? "Turn OFF" : "Turn ON");
        toggleBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        toggleBtn.setBackground(maintenanceMode ? SUCCESS_COLOR : new Color(230, 126, 34));
        toggleBtn.setForeground(Color.WHITE);
        toggleBtn.setFocusPainted(false);
        toggleBtn.setBorderPainted(false);
        toggleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        toggleBtn.setPreferredSize(new Dimension(200, 60));
        toggleBtn.setMaximumSize(new Dimension(200, 60));

        toggleBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to " + (maintenanceMode ? "disable" : "enable") + " maintenance mode?", "Confirm", JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                if (adminService.toggleMaintenanceMode()) {
                    JOptionPane.showMessageDialog(this, "Maintenance mode toggled successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                    SwingUtilities.invokeLater(() -> new AdminDashboard(currentUser));
                }
                else {
                    JOptionPane.showMessageDialog(this, "Failed to toggle maintenance mode!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        contentPanel.add(toggleBtn);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }
    //add a new course
    private void showAddCourseDialog() {
        JDialog dialog = new JDialog(this, "Add New Course", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel codeLabel = new JLabel("Course Code:");
        codeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(codeLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField codeField = new JTextField(15);
        codeField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(codeField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel titleLabel = new JLabel("Course Title:");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(titleLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField titleField = new JTextField(15);
        titleField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel creditsLabel = new JLabel("Credits:");
        creditsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(creditsLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JSpinner creditsSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        creditsSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(creditsSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        JLabel deptLabel = new JLabel("Department:");
        deptLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(deptLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField deptField = new JTextField(15);
        deptField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(deptField, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        JButton createBtn = createStyledButton("Create Course", SUCCESS_COLOR);
        createBtn.addActionListener(e -> {
            String code = codeField.getText().trim();
            String title = titleField.getText().trim();
            int credits = (Integer) creditsSpinner.getValue();
            String dept = deptField.getText().trim();

            if (code.isEmpty() || title.isEmpty() || dept.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result = adminService.createCourse(code, title, credits, dept);

            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(dialog, result.replace("SUCCESS: ", ""), "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                switchView("courses");
            }
            else {
                JOptionPane.showMessageDialog(dialog, result.replace("ERROR: ", ""), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = createStyledButton("Cancel", new Color(149, 165, 166));
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(createBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
    //add a new section
    private void showAddSectionDialog() {
        JDialog dialog = new JDialog(this, "Add New Section", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(550, 500);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel courseLabel = new JLabel("Course:");
        courseLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(courseLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<String> courseCombo = new JComboBox<>();
        List<Map<String, Object>> courses = adminService.getAllCourses();
        Map<String, Integer> courseMap = new HashMap<>();
        for (Map<String, Object> course : courses) {
            String display = course.get("course_code") + " - " + course.get("title");
            courseCombo.addItem(display);
            courseMap.put(display, (Integer) course.get("course_id"));
        }
        courseCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(courseCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel dayLabel = new JLabel("Day:");
        dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(dayLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<String> dayCombo = new JComboBox<>(new String[]{
                "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
        });
        dayCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(dayCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel timeLabel = new JLabel("Time Slot:");
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(timeLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<String> timeCombo = new JComboBox<>(new String[]{
                "08:00-09:30", "09:30-11:00", "11:00-12:30", "12:30-14:00",
                "14:00-15:30", "15:30-17:00", "17:00-18:30"
        });
        timeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(timeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        JLabel roomLabel = new JLabel("Room:");
        roomLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(roomLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField roomField = new JTextField(10);
        roomField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(roomField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        JLabel capacityLabel = new JLabel("Capacity:");
        capacityLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(capacityLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(30, 1, 500, 5));
        capacitySpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(capacitySpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        JLabel semesterLabel = new JLabel("Semester:");
        semesterLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(semesterLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<String> semesterCombo = new JComboBox<>(new String[]{"Fall", "Spring", "Summer"});
        semesterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(semesterCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0;
        JLabel yearLabel = new JLabel("Year:");
        yearLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(yearLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JSpinner yearSpinner = new JSpinner(new SpinnerNumberModel(2025, 2020, 2030, 1));
        yearSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(yearSpinner, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        JButton createBtn = createStyledButton("Create Section", SUCCESS_COLOR);
        createBtn.addActionListener(e -> {
            String selectedCourse = (String) courseCombo.getSelectedItem();
            int courseId = courseMap.get(selectedCourse);
            String day = (String) dayCombo.getSelectedItem();
            String time = (String) timeCombo.getSelectedItem();
            String room = roomField.getText().trim();
            int capacity = (Integer) capacitySpinner.getValue();
            String semester = (String) semesterCombo.getSelectedItem();
            int year = (Integer) yearSpinner.getValue();

            if (room.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a room!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String result = adminService.createSection(courseId, day, time, room, capacity, semester, year);

            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(dialog, result.replace("SUCCESS: ", ""), "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                switchView("sections");
            }
            else {
                JOptionPane.showMessageDialog(dialog, result.replace("ERROR: ", ""), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = createStyledButton("Cancel", new Color(149, 165, 166));
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(createBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
    //assign new instructor to section
    private void showAssignInstructorDialog(int sectionId) {
        JDialog dialog = new JDialog(this, "Assign Instructor", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(450, 250);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel instructorLabel = new JLabel("Select Instructor:");
        instructorLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(instructorLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<String> instructorCombo = new JComboBox<>();
        List<Map<String, Object>> instructors = adminService.getAllInstructors();
        Map<String, Integer> instructorMap = new HashMap<>();

        for (Map<String, Object> instructor : instructors) {
            String display = instructor.get("full_name") + " - " + instructor.get("department");
            instructorCombo.addItem(display);
            instructorMap.put(display, (Integer) instructor.get("instructor_id"));
        }
        instructorCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(instructorCombo, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        JButton assignBtn = createStyledButton("Assign", SUCCESS_COLOR);
        assignBtn.addActionListener(e -> {
            String selectedInstructor = (String) instructorCombo.getSelectedItem();
            if (selectedInstructor == null) {
                JOptionPane.showMessageDialog(dialog, "Please select an instructor!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int instructorId = instructorMap.get(selectedInstructor);
            String result = adminService.assignInstructor(sectionId, instructorId);

            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(dialog, result.replace("SUCCESS: ", ""), "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                switchView("sections");
            }
            else {
                JOptionPane.showMessageDialog(dialog, result.replace("ERROR: ", ""), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = createStyledButton("Cancel", new Color(149, 165, 166));
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(assignBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
    //change password or delete user? maybe
    private void manageUser(int userId, String username, String status) {
        String[] options = {"Change Password", "Delete User", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, "Manage user: " + username + "\nStatus: " + status, "User Management", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[2]);
        if (choice == 0) {
            // Change Password
            showChangePasswordDialog(userId, username);
        }
        else if (choice == 1) {
            // Delete User
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to DELETE user '" + username + "'?\n" + "This action cannot be undone!", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                String role = "";
                for (Map<String, Object> user : adminService.getAllUsers()) {
                    if ((int) user.get("user_id") == userId) {
                        role = user.get("role").toString();
                        break;
                    }
                }

                String result = adminService.deleteUser(userId, username, role);

                if (result.startsWith("SUCCESS")) {
                    JOptionPane.showMessageDialog(this, result.replace("SUCCESS: ", ""), "Success", JOptionPane.INFORMATION_MESSAGE);
                    switchView("users");
                } else {
                    JOptionPane.showMessageDialog(this, result.replace("ERROR: ", ""), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    //change password popup
    private void showChangePasswordDialog(int userId, String username) {
        JDialog dialog = new JDialog(this, "Change Password - " + username, true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(450, 250);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel newPasswordLabel = new JLabel("New Password:");
        newPasswordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(newPasswordLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JPasswordField newPasswordField = new JPasswordField(20);
        newPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(newPasswordField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        confirmPasswordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(confirmPasswordLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JPasswordField confirmPasswordField = new JPasswordField(20);
        confirmPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(confirmPasswordField, gbc);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        JButton changeBtn = createStyledButton("Change Password", PRIMARY_COLOR);
        changeBtn.addActionListener(e -> {
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill both password fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(dialog, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (newPassword.length() < 4) {
                JOptionPane.showMessageDialog(dialog, "Password must be at least 4 characters!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result = adminService.changeUserPassword(userId, username, newPassword);

            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(dialog,
                        result.replace("SUCCESS: ", ""),
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            }
            else {
                JOptionPane.showMessageDialog(dialog, result.replace("ERROR: ", ""), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = createStyledButton("Cancel", new Color(149, 165, 166));
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(changeBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
    //unlock user account if locked after 5 times incorrect password
    private void unlockAccount(String username) {
        int confirm = JOptionPane.showConfirmDialog(this, "Unlock account for user: " + username + "?", "Confirm Unlock", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = authDAO.unlockAccount(username);
            if (success) {
                JOptionPane.showMessageDialog(this, "Account unlocked successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                switchView("unlock");
            }
            else {
                JOptionPane.showMessageDialog(this, "Failed to unlock account!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    //logs out the admin and returns to login screen
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new edu.univ.erp.ui.auth.LoginFrame();
        }
    }
    //creates styled button used across the ui
    private JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 35));
        return btn;
    }
}