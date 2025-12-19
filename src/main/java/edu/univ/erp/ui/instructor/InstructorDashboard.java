package edu.univ.erp.ui.instructor;
import edu.univ.erp.auth.service.AuthService;
import edu.univ.erp.domain.User;
import edu.univ.erp.service.InstructorService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;

//instructor Dashboard
public class InstructorDashboard extends JFrame {

    private final User currentUser;
    private final AuthService authService;
    private final InstructorService instructorService;
    private JPanel contentPanel;
    private String currentView = "sections";
    private int currentSectionId = -1;

    // Colors - Same as Student Dashboard
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SIDEBAR_COLOR = new Color(44, 62, 80);
    private final Color HOVER_COLOR = new Color(52, 73, 94);
    private final Color CONTENT_BG = new Color(236, 240, 241);

    //builds instructor portal window and main UI
    public InstructorDashboard(User user) {
        this.currentUser = user;
        this.authService = new AuthService();
        this.instructorService = new InstructorService();

        initializeUI();

        setTitle("Instructor Portal - " + user.getUsername());
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    //loads main UI layout including top bar, sidebar, and center content panel
    private void initializeUI() {
        setLayout(new BorderLayout());

        add(createTopBar(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(CONTENT_BG);
        add(contentPanel, BorderLayout.CENTER);

        showSectionsView();
    }

    //loads top navigation bar and user info
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)));
        topBar.setPreferredSize(new Dimension(0, 70));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        leftPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("University ERP - Instructor Portal");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);
        leftPanel.add(titleLabel);

        if (instructorService.isMaintenanceMode()) {
            JLabel maintenanceLabel = new JLabel(" MAINTENANCE MODE");
            maintenanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            maintenanceLabel.setForeground(new Color(230, 126, 34));
            leftPanel.add(maintenanceLabel);
        }

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        rightPanel.setBackground(Color.WHITE);

        //  FIXED: Show full name (or username if no full name) + User ID
        String displayName = (currentUser.getFullName() != null && !currentUser.getFullName().isEmpty())
                ? currentUser.getFullName()
                : currentUser.getUsername();

        JLabel welcomeLabel = new JLabel("Instructor: " + displayName + " (ID: " + currentUser.getUserId() + ")");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        welcomeLabel.setForeground(new Color(52, 73, 94));
        rightPanel.add(welcomeLabel);

        JButton logoutBtn = createStyledButton("Logout", new Color(231, 76, 60));
        logoutBtn.addActionListener(e -> logout());
        rightPanel.add(logoutBtn);

        topBar.add(leftPanel, BorderLayout.WEST);
        topBar.add(rightPanel, BorderLayout.EAST);

        return topBar;
    }
    //loads sidebar menu for instructor actions
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        String[][] menuItems = {
                {"📚", "My Sections", "sections"},
                {"📊", "Grade Students", "grades"}
        };

        for (String[] item : menuItems) {
            sidebar.add(createMenuButton(item[0], item[1], item[2]));
        }

        sidebar.add(Box.createVerticalGlue());

        return sidebar;
    }
    //creates clickable sidebar button for switching views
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
    //switches between sections and grades views
    private void switchView(String view) {
        contentPanel.removeAll();
        switch (view) {
            case "sections":
                contentPanel.add(createSectionsView());
                break;
            case "grades":
                if (currentSectionId != -1) {
                    contentPanel.add(createGradesView(currentSectionId));
                } else {
                    contentPanel.add(createSelectSectionMessage());
                }
                break;
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    //styles table headers, rows, and cell alignment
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
            if (!columnName.equals("Student Name")) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
    }
    //loads default sections view
    private void showSectionsView() {
        switchView("sections");
    }

    //loads instructor's assigned sections list
    private JPanel createSectionsView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        List<Map<String, Object>> sections = instructorService.getMySections(currentUser.getUserId());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel(" My Sections (" + sections.size() + ")");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        panel.add(headerPanel, BorderLayout.NORTH);

        String[] columns = {"Section ID", "Code", "Title", "Credits", "Enrolled", "Capacity", "Day", "Time", "Semester", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9;
            }
        };

        for (Map<String, Object> section : sections) {
            model.addRow(new Object[]{
                    section.get("section_id"),
                    section.get("course_code"),
                    section.get("title"),
                    section.get("credits"),
                    section.get("enrolled_count"),
                    section.get("capacity"),
                    section.get("day_of_week"),
                    section.get("time_slot"),
                    section.get("semester") + " " + section.get("year"),
                    "Manage Grades"
            });
        }

        JTable table = new JTable(model);
        configureTableAppearance(table);

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        table.getColumn("Action").setCellRenderer((tbl, value, isSelected, hasFocus, row, column) -> {
            JButton btn = new JButton(value.toString());
            btn.setBackground(PRIMARY_COLOR);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
            return btn;
        });

        table.getColumn("Action").setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            private JButton button = new JButton();

            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
                button.setText(value.toString());
                button.setBackground(PRIMARY_COLOR);
                button.setForeground(Color.WHITE);
                button.addActionListener(e -> {
                    currentSectionId = (int) table.getValueAt(row, 0);
                    String courseCode = table.getValueAt(row, 1).toString();
                    openGradesView(currentSectionId, courseCode);
                });
                return button;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    //loads grade management view for selected section
    private JPanel createGradesView(int sectionId) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        List<Map<String, Object>> students = instructorService.getSectionStudents(currentUser.getUserId(), sectionId);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)), new EmptyBorder(20, 20, 20, 20)));

        JLabel titleLabel = new JLabel("📊 Grade Students (" + students.size() + " students)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton exportBtn = createStyledButton("Export CSV", new Color(39, 174, 96));
        exportBtn.addActionListener(e -> exportGrades(sectionId));
        headerPanel.add(exportBtn, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        String[] columns = {"Enrollment ID", "Student Name", "Quiz (20%)", "Midterm (30%)", "End-Sem (50%)", "Final Grade", "Actions"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };

        for (Map<String, Object> student : students) {
            model.addRow(new Object[]{
                    student.get("enrollment_id"),
                    student.get("student_name"),
                    student.get("quiz_score") != null ? student.get("quiz_score") : "-",
                    student.get("midterm_score") != null ? student.get("midterm_score") : "-",
                    student.get("endsem_score") != null ? student.get("endsem_score") : "-",
                    student.get("final_grade") != null ? student.get("final_grade") : "Not Computed",
                    "Edit/Compute"
            });
        }

        JTable table = new JTable(model);
        configureTableAppearance(table);

        // Hide enrollment_id
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        // Actions button
        table.getColumn("Actions").setCellRenderer((tbl, value, isSelected, hasFocus, row, column) -> {
            JButton btn = new JButton(value.toString());
            btn.setBackground(new Color(52, 152, 219));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
            return btn;
        });

        table.getColumn("Actions").setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            private JButton button = new JButton();

            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
                button.setText(value.toString());
                button.setBackground(new Color(52, 152, 219));
                button.setForeground(Color.WHITE);
                button.addActionListener(e -> {
                    int enrollmentId = (int) table.getValueAt(row, 0);
                    String studentName = table.getValueAt(row, 1).toString();
                    showGradeDialog(enrollmentId, studentName);
                });
                return button;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Statistics panel
        Map<String, Object> stats = instructorService.getSectionStats(currentUser.getUserId(), sectionId);
        if (!stats.isEmpty()) {
            panel.add(createStatsPanel(stats), BorderLayout.SOUTH);
        }

        return panel;
    }

    //loads stats panel showing averages and grade distribution
    private JPanel createStatsPanel(Map<String, Object> stats) {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        // Averages
        Object avgQuiz = stats.get("avg_quiz");
        Object avgMidterm = stats.get("avg_midterm");
        Object avgEndsem = stats.get("avg_endsem");

        String avgText = String.format(" Averages: Quiz: %s | Midterm: %s | End-Sem: %s",
                avgQuiz != null ? String.format("%.2f", ((Number) avgQuiz).doubleValue()) : "N/A",
                avgMidterm != null ? String.format("%.2f", ((Number) avgMidterm).doubleValue()) : "N/A",
                avgEndsem != null ? String.format("%.2f", ((Number) avgEndsem).doubleValue()) : "N/A");

        JLabel avgLabel = new JLabel(avgText);
        avgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Grade distribution
        String distText = String.format(" Grade Distribution: A: %d | B: %d | C: %d | D: %d | F: %d",
                (int) stats.get("count_a"),
                (int) stats.get("count_b"),
                (int) stats.get("count_c"),
                (int) stats.get("count_d"),
                (int) stats.get("count_f"));

        JLabel distLabel = new JLabel(distText);
        distLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panel.add(avgLabel);
        panel.add(distLabel);

        return panel;
    }

    //opens dialog to enter or compute student grades
    private void showGradeDialog(int enrollmentId, String studentName) {
        JDialog dialog = new JDialog(this, "Enter Grades for " + studentName, true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(450, 300);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 15));
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel quizLabel = new JLabel("Quiz Score (0-100):");
        JTextField quizField = new JTextField();

        JLabel midtermLabel = new JLabel("Midterm Score (0-100):");
        JTextField midtermField = new JTextField();

        JLabel endsemLabel = new JLabel("End-Sem Score (0-100):");
        JTextField endsemField = new JTextField();

        JLabel infoLabel = new JLabel("<html><i>Grading: Quiz 20%, Midterm 30%, End-Sem 50%</i></html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        formPanel.add(quizLabel);
        formPanel.add(quizField);
        formPanel.add(midtermLabel);
        formPanel.add(midtermField);
        formPanel.add(endsemLabel);
        formPanel.add(endsemField);
        formPanel.add(new JLabel(""));
        formPanel.add(infoLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        JButton saveBtn = createStyledButton("Save Scores", new Color(52, 152, 219));
        saveBtn.addActionListener(e -> {
            try {
                Double quiz = quizField.getText().trim().isEmpty() ? null : Double.parseDouble(quizField.getText());
                Double midterm = midtermField.getText().trim().isEmpty() ? null : Double.parseDouble(midtermField.getText());
                Double endsem = endsemField.getText().trim().isEmpty() ? null : Double.parseDouble(endsemField.getText());

                String result = instructorService.enterScores(currentUser.getUserId(), enrollmentId, quiz, midterm, endsem);

                if (result.startsWith("SUCCESS")) {
                    JOptionPane.showMessageDialog(dialog, "Scores saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    switchView(currentView);
                }
                else {
                    JOptionPane.showMessageDialog(dialog, result.replace("ERROR: ", ""), "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numeric scores.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton computeBtn = createStyledButton("Compute Grade", new Color(39, 174, 96));
        computeBtn.addActionListener(e -> {
            computeBtn.setEnabled(false);
            computeBtn.setText("Computing...");
            String result = instructorService.computeFinalGrade(currentUser.getUserId(), enrollmentId);
            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(dialog, result.replace("SUCCESS: ", ""), "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                switchView(currentView);
            }
            else {
                JOptionPane.showMessageDialog(dialog, result.replace("ERROR: ", ""), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = createStyledButton("Cancel", new Color(149, 165, 166));
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(computeBtn);
        buttonPanel.add(cancelBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    //creates styled action button
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(130, 35));
        return button;
    }
    //opens grades view for chosen section
    private void openGradesView(int sectionId, String courseCode) {
        currentSectionId = sectionId;
        currentView = "grades";
        switchView("grades");
    }
    //shows message asking instructor to pick a section
    private JPanel createSelectSectionMessage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);

        JLabel message = new JLabel("Please select a section from 'My Sections' to manage grades.", SwingConstants.CENTER);
        message.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        message.setForeground(new Color(149, 165, 166));

        panel.add(message, BorderLayout.CENTER);
        return panel;
    }
    //exports grades of section to CSV
    private void exportGrades(int sectionId) {
        List<Map<String, Object>> students = instructorService.getSectionStudents(currentUser.getUserId(), sectionId);

        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No students enrolled in this section.", "No Data", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Grades CSV");
            fileChooser.setSelectedFile(new java.io.File("grades_section_" + sectionId + ".csv"));

            int userSelection = fileChooser.showSaveDialog(this);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                java.io.File fileToSave = fileChooser.getSelectedFile();
                FileWriter writer = new FileWriter(fileToSave);

                writer.append("Student Name,Quiz Score,Midterm Score,End-Sem Score,Final Grade\n");

                for (Map<String, Object> student : students) {
                    writer.append(student.get("student_name").toString()).append(",");
                    writer.append(student.get("quiz_score") != null ? student.get("quiz_score").toString() : "-").append(",");
                    writer.append(student.get("midterm_score") != null ? student.get("midterm_score").toString() : "-").append(",");
                    writer.append(student.get("endsem_score") != null ? student.get("endsem_score").toString() : "-").append(",");
                    writer.append(student.get("final_grade") != null ? student.get("final_grade").toString() : "-").append("\n");
                }

                writer.flush();
                writer.close();

                JOptionPane.showMessageDialog(this, "Grades exported successfully!", "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error exporting grades: " + e.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    //logout instructor and returns to login screen
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            dispose();
            SwingUtilities.invokeLater(() -> new edu.univ.erp.ui.auth.LoginFrame());
        }
    }
}