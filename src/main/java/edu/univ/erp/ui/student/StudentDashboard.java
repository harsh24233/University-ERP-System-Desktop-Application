package edu.univ.erp.ui.student;
import javax.swing.table.DefaultTableCellRenderer;
import edu.univ.erp.auth.service.AuthService;
import edu.univ.erp.domain.User;
import edu.univ.erp.service.StudentService;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.LinkedHashSet;
import java.util.HashMap;

public class StudentDashboard extends JFrame {

    private final User currentUser;
    private final AuthService authService;
    private final StudentService studentService;
    private JPanel contentPanel;
    private String currentView = "catalog";

    //colors
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SIDEBAR_COLOR = new Color(44, 62, 80);
    private final Color HOVER_COLOR = new Color(52, 73, 94);
    private final Color CONTENT_BG = new Color(236, 240, 241);

    //builds student portal window and main UI
    public StudentDashboard(User user) {
        this.currentUser = user;
        this.authService = new AuthService();
        this.studentService = new StudentService();

        initializeUI();

        setTitle("Student Portal - " + user.getUsername());
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    //loads top bar, sidebar, and main content panel
    private void initializeUI() {
        setLayout(new BorderLayout());

        // Top Navigation Bar
        add(createTopBar(), BorderLayout.NORTH);

        // Sidebar
        add(createSidebar(), BorderLayout.WEST);

        // Main Content Area
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(CONTENT_BG);
        add(contentPanel, BorderLayout.CENTER);

        // Load catalog view by default
        showCatalogView();
    }
    //loads top navigation bar with title and student info
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)));
        topBar.setPreferredSize(new Dimension(0, 70));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        leftPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("🎓 University ERP - Student Portal");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);
        leftPanel.add(titleLabel);

        if (studentService.isMaintenanceMode()) {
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

        JLabel welcomeLabel = new JLabel("Student: " + displayName + " (ID: " + currentUser.getUserId() + ")");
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
    //loads sidebar menu with student navigation options
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_COLOR);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        // Menu items
        String[][] menuItems = {
                {"📚", "Course Catalog", "catalog"},
                {"", "My Registrations", "registrations"},
                {"📅", "My Timetable", "timetable"},
                {"📊", "My Grades", "grades"},
                {"📄", "Transcript", "transcript"}
        };

        for (String[] item : menuItems) {
            sidebar.add(createMenuButton(item[0], item[1], item[2]));
        }

        sidebar.add(Box.createVerticalGlue());

        return sidebar;
    }
    //creates clickable sidebar button and switches views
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
    //switches between catalog, registrations, timetable, grades, and transcript views
    private void switchView(String view) {
        contentPanel.removeAll();

        switch (view) {
            case "catalog":
                contentPanel.add(createCatalogView());
                break;
            case "registrations":
                contentPanel.add(createRegistrationsView());
                break;
            case "timetable":
                contentPanel.add(createTimetableView());
                break;
            case "grades":
                contentPanel.add(createGradesView());
                break;
            case "transcript":
                contentPanel.add(createTranscriptView());
                break;
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }
    //styles table headers, rows, and cell layouts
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
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setBackground(new Color(52, 152, 219));
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setOpaque(true);
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, Color.WHITE),
                        BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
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
            if (!columnName.equals("Code") && !columnName.equals("Title") &&
                    !columnName.equals("Instructor") && !columnName.equals("Course Code")) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
    }
    //loads catalog view as default
    private void showCatalogView() {
        switchView("catalog");
    }

    //loads course catalog with register buttons
    private JPanel createCatalogView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        //header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("📚 Course Catalog");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        panel.add(headerPanel, BorderLayout.NORTH);

        //get sections from database
        List<Map<String, Object>> sections = studentService.getAvailableSections();

        //table
        String[] columns = {"Section ID", "Code", "Title", "Credits", "Instructor", "Capacity", "Available", "Day", "Time", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 9;
            }
        };

        // Populate table
        for (Map<String, Object> section : sections) {
            int available = (int) section.get("available");
            String action = available > 0 ? "Register" : "Full";

            model.addRow(new Object[]{
                    section.get("section_id"),
                    section.get("course_code"),
                    section.get("title"),
                    section.get("credits"),
                    section.get("instructor"),
                    section.get("capacity"),
                    available,
                    section.get("day_of_week"),
                    section.get("time_slot"),
                    action
            });
        }
        JTable table = new JTable(model);
        configureTableAppearance(table);

        // Hide section_id column
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        //register button column
        table.getColumn("Action").setCellRenderer((tbl, value, isSelected, hasFocus, row, column) -> {
            JButton btn = new JButton(value.toString());
            if (value.equals("Full")) {
                btn.setEnabled(false);
                btn.setBackground(new Color(200, 200, 200));
            } else {
                btn.setBackground(PRIMARY_COLOR);
                btn.setForeground(Color.WHITE);
            }
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
            return btn;
        });

        table.getColumn("Action").setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            private JButton button = new JButton();

            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
                String action = value.toString();
                button.setText(action);

                if (action.equals("Register")) {
                    button.setBackground(PRIMARY_COLOR);
                    button.setForeground(Color.WHITE);
                    button.addActionListener(e -> {
                        int sectionId = (int) table.getValueAt(row, 0);
                        String courseCode = table.getValueAt(row, 1).toString();
                        String courseTitle = table.getValueAt(row, 2).toString();
                        registerForSection(sectionId, courseCode, courseTitle);
                    });
                }
                return button;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    //loads list of registered sections with drop option
    private JPanel createRegistrationsView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        //get enrollments from database
        List<Map<String, Object>> enrollments = studentService.getMyRegistrations(currentUser.getUserId());

        //header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel(" My Registered Sections (" + enrollments.size() + ")");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        panel.add(headerPanel, BorderLayout.NORTH);

        //table
        String[] columns = {"Section ID", "Code", "Title", "Credits", "Instructor", "Day", "Time", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };

        //populate with registered courses
        for (Map<String, Object> enrollment : enrollments) {
            model.addRow(new Object[]{
                    enrollment.get("section_id"),
                    enrollment.get("course_code"),
                    enrollment.get("title"),
                    enrollment.get("credits"),
                    enrollment.get("instructor"),
                    enrollment.get("day_of_week"),
                    enrollment.get("time_slot"),
                    "Drop"
            });
        }
        JTable table = new JTable(model);
        configureTableAppearance(table);

        //hide section_id column
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        //drop button column
        table.getColumn("Action").setCellRenderer((tbl, value, isSelected, hasFocus, row, column) -> {
            JButton btn = new JButton(value.toString());
            btn.setBackground(new Color(231, 76, 60));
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
                button.setBackground(new Color(231, 76, 60));
                button.setForeground(Color.WHITE);
                button.addActionListener(e -> {
                    int sectionId = (int) table.getValueAt(row, 0);
                    String courseCode = table.getValueAt(row, 1).toString();
                    String courseTitle = table.getValueAt(row, 2).toString();
                    dropSection(sectionId, courseCode, courseTitle);
                });
                return button;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
    //builds dynamic weekly timetable from student enrollments
    private JPanel createTimetableView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        //header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("📅 My Weekly Timetable");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        panel.add(headerPanel, BorderLayout.NORTH);

        //get enrollments from database
        List<Map<String, Object>> enrollments = studentService.getMyRegistrations(currentUser.getUserId());

        if (enrollments.isEmpty()) {
            JLabel emptyLabel = new JLabel("No registered courses yet. Visit the Course Catalog to register!", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            emptyLabel.setForeground(new Color(149, 165, 166));
            panel.add(emptyLabel, BorderLayout.CENTER);
            return panel;
        }

        //extract unique time slots and days from enrollments
        Set<String> uniqueTimeSlots = new TreeSet<>();
        Set<String> uniqueDays = new LinkedHashSet<>();

        String[] dayOrder = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        for (String day : dayOrder) {
            uniqueDays.add(day);
        }

        for (Map<String, Object> enrollment : enrollments) {
            String timeSlot = (String) enrollment.get("time_slot");
            if (timeSlot != null && !timeSlot.isEmpty()) {
                uniqueTimeSlots.add(timeSlot);
            }
        }

        //if no time slots found, show message
        if (uniqueTimeSlots.isEmpty()) {
            JLabel noTimeLabel = new JLabel("Time slots not assigned for your courses.", SwingConstants.CENTER);
            noTimeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            noTimeLabel.setForeground(new Color(149, 165, 166));
            panel.add(noTimeLabel, BorderLayout.CENTER);
            return panel;
        }

        //build timetable grid
        int rows = uniqueTimeSlots.size() + 1; //+1 for header
        int cols = uniqueDays.size() + 1; //+1 for time column

        JPanel gridPanel = new JPanel(new GridLayout(rows, cols, 2, 2));
        gridPanel.setBackground(CONTENT_BG);

        //header row - Days
        JLabel timeHeaderLabel = new JLabel("Time", SwingConstants.CENTER);
        timeHeaderLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        timeHeaderLabel.setOpaque(true);
        timeHeaderLabel.setBackground(PRIMARY_COLOR);
        timeHeaderLabel.setForeground(Color.WHITE);
        timeHeaderLabel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        gridPanel.add(timeHeaderLabel);

        List<String> dayList = new ArrayList<>(uniqueDays);
        for (String day : dayList) {
            JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
            dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dayLabel.setOpaque(true);
            dayLabel.setBackground(PRIMARY_COLOR);
            dayLabel.setForeground(Color.WHITE);
            dayLabel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            gridPanel.add(dayLabel);
        }

        // Colors for different courses
        Color[] colors = {
                new Color(144, 202, 249),
                new Color(255, 213, 153),
                new Color(179, 229, 252),
                new Color(255, 183, 197),
                new Color(206, 237, 199),
                new Color(225, 190, 231),
                new Color(255, 245, 157)
        };

        // Data rows - Time slots
        int colorIndex = 0;
        Map<String, Color> courseColors = new HashMap<>();

        for (String timeSlot : uniqueTimeSlots) {
            // Time column
            JLabel timeLabel = new JLabel(timeSlot, SwingConstants.CENTER);
            timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
            timeLabel.setOpaque(true);
            timeLabel.setBackground(new Color(52, 152, 219));
            timeLabel.setForeground(Color.WHITE);
            timeLabel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
            gridPanel.add(timeLabel);

            for (String day : dayList) {
                JPanel cellPanel = new JPanel(new BorderLayout());
                cellPanel.setBackground(Color.WHITE);
                cellPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

                boolean foundClass = false;
                for (Map<String, Object> enrollment : enrollments) {
                    String enrollDay = (String) enrollment.get("day_of_week");
                    String enrollTime = (String) enrollment.get("time_slot");

                    if (enrollDay != null && enrollDay.equalsIgnoreCase(day) &&
                            enrollTime != null && enrollTime.equals(timeSlot)) {

                        String courseCode = (String) enrollment.get("course_code");
                        //assign consistent color to each course
                        if (!courseColors.containsKey(courseCode)) {
                            courseColors.put(courseCode, colors[colorIndex % colors.length]);
                            colorIndex++;
                        }

                        JLabel courseLabel = new JLabel("<html><center><b>" + courseCode + "</b><br>" + enrollment.get("title") + "<br>" + "<small>" + enrollment.get("instructor") + "</small></center></html>", SwingConstants.CENTER);
                        courseLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                        cellPanel.add(courseLabel);
                        cellPanel.setBackground(courseColors.get(courseCode));
                        foundClass = true;
                        break;
                    }
                }

                if (!foundClass) {
                    // Empty cell
                    cellPanel.add(new JLabel(""));
                }

                gridPanel.add(cellPanel);
            }
        }

        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setBorder(null);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }
    //loads students grades for current semester
    private JPanel createGradesView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        //header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("📊 My Grades (Current Semester)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        panel.add(headerPanel, BorderLayout.NORTH);

        //get grades from database
        List<Map<String, Object>> grades = studentService.getMyGrades(currentUser.getUserId());

        //table
        String[] columns = {"Course Code", "Title", "Quiz", "Midterm", "End-Sem", "Final Grade"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Map<String, Object> grade : grades) {
            Object quiz = grade.get("quiz_score");
            Object midterm = grade.get("midterm_score");
            Object endsem = grade.get("endsem_score");
            Object finalGrade = grade.get("final_grade");

            model.addRow(new Object[]{
                    grade.get("course_code"),
                    grade.get("title"),
                    quiz != null ? quiz : "-",
                    midterm != null ? midterm : "-",
                    endsem != null ? endsem : "-",
                    finalGrade != null ? finalGrade : "In Progress"
            });
        }
        JTable table = new JTable(model);
        configureTableAppearance(table);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    //loads full academic transcript and download option
    private JPanel createTranscriptView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)), new EmptyBorder(20, 20, 20, 20)));

        JLabel titleLabel = new JLabel(" Academic Transcript");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(52, 73, 94));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JButton downloadBtn = createStyledButton("Download CSV", new Color(39, 174, 96));
        downloadBtn.addActionListener(e -> downloadTranscript());
        headerPanel.add(downloadBtn, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Get transcript from database
        List<Map<String, Object>> transcript = studentService.getTranscript(currentUser.getUserId());

        // Transcript content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Student info
        JLabel studentInfo = new JLabel("<html><h2>Student: " + currentUser.getUsername() + "</h2>" +
                "<p>Student ID: " + currentUser.getUserId() + "</p>" +
                "<p>Program: Computer Science</p></html>");
        studentInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(studentInfo);

        contentPanel.add(Box.createVerticalStrut(20));

        // Completed courses table
        String[] columns = {"Semester", "Code", "Title", "Credits", "Grade"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        double totalGradePoints = 0;
        int totalCredits = 0;

        for (Map<String, Object> course : transcript) {
            model.addRow(new Object[]{
                    course.get("semester"),
                    course.get("course_code"),
                    course.get("title"),
                    course.get("credits"),
                    course.get("final_grade")
            });

            if (course.get("grade_point") != null && course.get("credits") != null) {
                double gradePoint = ((Number) course.get("grade_point")).doubleValue();
                int credits = ((Number) course.get("credits")).intValue();
                totalCredits += credits;
                totalGradePoints += gradePoint * credits;
            }
        }

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setEnabled(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(scrollPane);

        contentPanel.add(Box.createVerticalStrut(20));

        double gpa = totalCredits > 0 ? totalGradePoints / totalCredits : 0.0;
        JLabel summary = new JLabel("<html><h3>Summary</h3>" + "<p>Total Credits: " + totalCredits + "</p>" + "<p>Cumulative GPA: " + String.format("%.2f", gpa) + "</p></html>");
        summary.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(summary);
        JScrollPane mainScroll = new JScrollPane(contentPanel);
        mainScroll.setBorder(null);
        panel.add(mainScroll, BorderLayout.CENTER);

        return panel;
    }

    //creates styled action button for consistent UI
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 35));
        return button;
    }
    //handles course registration workflow with confirmation
    private void registerForSection(int sectionId, String courseCode, String courseTitle) {
        int confirm = JOptionPane.showConfirmDialog(this, "Register for " + courseCode + " - " + courseTitle + "?", "Confirm Registration", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            String result = studentService.registerForSection(currentUser.getUserId(), sectionId);
            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(this, "Successfully registered for " + courseCode, "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
                switchView(currentView); // Refresh view
            }
            else {

                JOptionPane.showMessageDialog(this, result.replace("ERROR: ", ""), "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    //handles dropping a registered course
    private void dropSection(int sectionId, String courseCode, String courseTitle) {
        int confirm = JOptionPane.showConfirmDialog(this, "Drop " + courseCode + " - " + courseTitle + "?", "Confirm Drop", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            String result = studentService.dropSection(currentUser.getUserId(), sectionId);
            if (result.startsWith("SUCCESS")) {
                JOptionPane.showMessageDialog(this, "Successfully dropped " + courseCode, "Drop Successful", JOptionPane.INFORMATION_MESSAGE);
                switchView(currentView); // Refresh view
            }
            else {
                JOptionPane.showMessageDialog(this, result.replace("ERROR: ", ""), "Drop Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    //exports transcript details to CSV file
    private void downloadTranscript() {
        // Get transcript data
        List<Map<String, Object>> transcript = studentService.getTranscript(currentUser.getUserId());
        if (transcript.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No completed courses found in transcript.",
                    "No Data",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        try {
            // File chooser
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Transcript");
            fileChooser.setSelectedFile(new java.io.File("transcript_" + currentUser.getUsername() + ".csv"));
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                java.io.File fileToSave = fileChooser.getSelectedFile();

                FileWriter writer = new FileWriter(fileToSave);

                // Write header
                writer.append("Student Transcript\n");
                writer.append("Student Name: " + currentUser.getUsername() + "\n");
                writer.append("Student ID: " + currentUser.getUserId() + "\n");
                writer.append("Program: Computer Science\n");
                writer.append("\n");

                // Write column headers
                writer.append("Semester,Course Code,Course Title,Credits,Quiz,Midterm,End-Sem,Final Grade\n");

                // Write completed courses
                double totalGradePoints = 0;
                int totalCredits = 0;

                for (Map<String, Object> course : transcript) {
                    writer.append(course.get("semester").toString()).append(",");
                    writer.append(course.get("course_code").toString()).append(",");
                    writer.append(course.get("title").toString()).append(",");
                    writer.append(course.get("credits").toString()).append(",");

                    Object quiz = course.get("quiz_score");
                    Object midterm = course.get("midterm_score");
                    Object endsem = course.get("endsem_score");

                    writer.append(quiz != null ? quiz.toString() : "-").append(",");
                    writer.append(midterm != null ? midterm.toString() : "-").append(",");
                    writer.append(endsem != null ? endsem.toString() : "-").append(",");
                    writer.append(course.get("final_grade").toString()).append("\n");

                    // Calculate GPA
                    if (course.get("grade_point") != null && course.get("credits") != null) {
                        double gradePoint = ((Number) course.get("grade_point")).doubleValue();
                        int credits = ((Number) course.get("credits")).intValue();
                        totalCredits += credits;
                        totalGradePoints += gradePoint * credits;
                    }
                }

                // Write summary
                double gpa = totalCredits > 0 ? totalGradePoints / totalCredits : 0.0;
                writer.append("\n");
                writer.append("Summary\n");
                writer.append("Total Credits," + totalCredits + "\n");
                writer.append("Cumulative GPA," + String.format("%.2f", gpa) + "\n");
                writer.flush();
                writer.close();

                JOptionPane.showMessageDialog(this, "Transcript downloaded successfully to:\n" + fileToSave.getAbsolutePath(), "Download Complete", JOptionPane.INFORMATION_MESSAGE);
            }
        }
        catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error downloading transcript: " + e.getMessage(), "Download Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    //logs out student and returns to login screen
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            dispose();
            SwingUtilities.invokeLater(() -> new edu.univ.erp.ui.auth.LoginFrame());
        }
    }
}