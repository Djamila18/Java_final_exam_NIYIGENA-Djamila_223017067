package Com.researchplatform.view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;

public class ProjectsPanel extends JPanel {
    private JTable projectsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, refreshButton, viewButton;
    private JComboBox<String> statusFilter;
    private ProjectDAO projectDAO;

    public ProjectsPanel() {
        this.projectDAO = new ProjectDAO();
        initializeUI();
        loadProjects();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top panel with buttons and search
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(Color.WHITE);
        
        addButton = createStyledButton("Add Project", new Color(46, 204, 113));
        editButton = createStyledButton("Edit Project", new Color(52, 152, 219));
        deleteButton = createStyledButton("Delete Project", new Color(231, 76, 60));
        viewButton = createStyledButton("View Details", new Color(155, 89, 182));
        refreshButton = createStyledButton("Refresh", new Color(52, 73, 94));
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(refreshButton);

        // Search and filter panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        searchPanel.setBackground(Color.WHITE);
        
        searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(200, 30));
        
        statusFilter = new JComboBox<>(new String[]{"All Status", "Planning", "Active", "Completed", "On Hold", "Cancelled"});
        statusFilter.setPreferredSize(new Dimension(150, 30));
        
        JButton searchButton = createStyledButton("Search", new Color(241, 196, 15));
        
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("Status:"));
        searchPanel.add(statusFilter);
        searchPanel.add(searchButton);

        topPanel.add(buttonPanel, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Title", "Description", "Status", "Start Date", "End Date", "Budget", "Created By"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        projectsTable = new JTable(tableModel);
        projectsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        projectsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        projectsTable.setRowHeight(25);
        projectsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Add renderers for specific columns
        projectsTable.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());
        projectsTable.getColumnModel().getColumn(6).setCellRenderer(new CurrencyRenderer());
        
        JScrollPane scrollPane = new JScrollPane(projectsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Research Projects"));
        
        // Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // Add event listeners
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showProjectDialog(null);
            }
        });
        
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                editProject();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteProject();
            }
        });
        
        viewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewProjectDetails();
            }
        });
        
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadProjects();
            }
        });
        
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchProjects();
            }
        });
        
        // Add double-click listener to table
        projectsTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewProjectDetails();
                }
            }
        });
    }

    private JButton createStyledButton(String text, final Color bgColor) {
        final JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }

    private void loadProjects() {
        tableModel.setRowCount(0);
        List<Project> projects = projectDAO.getAllProjects();
        
        for (Project project : projects) {
            Object[] row = {
                project.getId(),
                project.getTitle(),
                getShortText(project.getDescription(), 50),
                project.getStatus(),
                project.getStartDate(),
                project.getEndDate(),
                project.getBudget(),
                project.getCreatedBy()
            };
            tableModel.addRow(row);
        }
        
        if (projects.isEmpty()) {
            showInfo("No projects found. Click 'Add Project' to create your first project.");
        }
    }

    private String getShortText(String text, int maxLength) {
        if (text == null || text.isEmpty()) return "No description";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength) + "...";
    }

    private void showProjectDialog(Project project) {
        ProjectDialog dialog = new ProjectDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), 
            project, 
            this
        );
        dialog.setVisible(true);
    }

    private void editProject() {
        int selectedRow = projectsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a project to edit.");
            return;
        }
        
        int projectId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Project project = projectDAO.getProjectById(projectId);
        if (project != null) {
            showProjectDialog(project);
        } else {
            showError("Error loading project details.");
        }
    }

    private void deleteProject() {
        int selectedRow = projectsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a project to delete.");
            return;
        }
        
        int projectId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String projectTitle = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete project: " + projectTitle + "?\n\n" +
                "Warning: This will also delete all associated datasets, experiments, and funding records!",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = projectDAO.deleteProject(projectId);
            if (success) {
                loadProjects();
                showSuccess("Project deleted successfully.");
            } else {
                showError("Error deleting project. Please try again.");
            }
        }
    }

    private void viewProjectDetails() {
        int selectedRow = projectsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a project to view details.");
            return;
        }
        
        int projectId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Project project = projectDAO.getProjectById(projectId);
        if (project != null) {
            showProjectDetailsDialog(project);
        } else {
            showError("Error loading project details.");
        }
    }

    private void searchProjects() {
        String searchTerm = searchField.getText().trim();
        String statusFilterValue = (String) statusFilter.getSelectedItem();
        
        tableModel.setRowCount(0);
        List<Project> projects;
        
        if (!searchTerm.isEmpty() && !"All Status".equals(statusFilterValue)) {
            // Search by title and filter by status
            projects = projectDAO.searchProjectsByTitle(searchTerm);
            // Filter by status in code
            java.util.Iterator<Project> iterator = projects.iterator();
            while (iterator.hasNext()) {
                Project project = iterator.next();
                if (!project.getStatus().equals(statusFilterValue)) {
                    iterator.remove();
                }
            }
        } else if (!searchTerm.isEmpty()) {
            // Search by title only
            projects = projectDAO.searchProjectsByTitle(searchTerm);
        } else if (!"All Status".equals(statusFilterValue)) {
            // Filter by status only
            projects = projectDAO.getProjectsByStatus(statusFilterValue);
        } else {
            // Show all projects
            projects = projectDAO.getAllProjects();
        }
        
        for (Project project : projects) {
            Object[] row = {
                project.getId(),
                project.getTitle(),
                getShortText(project.getDescription(), 50),
                project.getStatus(),
                project.getStartDate(),
                project.getEndDate(),
                project.getBudget(),
                project.getCreatedBy()
            };
            tableModel.addRow(row);
        }
        
        if (projects.isEmpty()) {
            showInfo("No projects found matching your search criteria.");
        }
    }

    private void showProjectDetailsDialog(Project project) {
        final JDialog detailsDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Project Details", true);
        detailsDialog.setLayout(new BorderLayout(10, 10));
        detailsDialog.setSize(600, 500);
        detailsDialog.setLocationRelativeTo(this);
        
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Create details text area
        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detailsArea.setBackground(Color.WHITE);
        
        StringBuilder details = new StringBuilder();
        details.append("PROJECT DETAILS\n");
        details.append("===============\n\n");
        details.append("ID: ").append(project.getId()).append("\n");
        details.append("Title: ").append(project.getTitle()).append("\n");
        details.append("Description: ").append(project.getDescription() != null ? project.getDescription() : "No description").append("\n");
        details.append("Status: ").append(project.getStatus()).append("\n");
        details.append("Start Date: ").append(project.getStartDate()).append("\n");
        details.append("End Date: ").append(project.getEndDate()).append("\n");
        details.append("Budget: $").append(String.format("%,.2f", project.getBudget())).append("\n");
        details.append("Created By: ").append(project.getCreatedBy()).append("\n");
        details.append("Created At: ").append(project.getCreatedAt()).append("\n");
        
        detailsArea.setText(details.toString());
        
        contentPanel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        
        // Close button
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                detailsDialog.dispose();
            }
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(closeButton);
        
        detailsDialog.add(contentPanel, BorderLayout.CENTER);
        detailsDialog.add(buttonPanel, BorderLayout.SOUTH);
        detailsDialog.setVisible(true);
    }

    public void refreshTable() {
        loadProjects();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    // Custom renderer for status column
    private class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null) {
                String status = value.toString();
                switch (status) {
                    case "Active":
                        c.setBackground(new Color(144, 238, 144)); // Light green
                        break;
                    case "Planning":
                        c.setBackground(new Color(255, 218, 185)); // Light orange
                        break;
                    case "Completed":
                        c.setBackground(new Color(173, 216, 230)); // Light blue
                        break;
                    case "On Hold":
                        c.setBackground(new Color(255, 255, 153)); // Light yellow
                        break;
                    case "Cancelled":
                        c.setBackground(new Color(255, 182, 193)); // Light red
                        break;
                    default:
                        c.setBackground(Color.WHITE);
                }
                c.setForeground(Color.BLACK);
            }
            
            return c;
        }
    }

    // Custom renderer for currency column
    private class CurrencyRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value instanceof Double) {
                Double amount = (Double) value;
                setText(String.format("$%,.2f", amount));
                setHorizontalAlignment(JLabel.RIGHT);
                
                // Color coding based on budget size
                if (amount > 1000000) {
                    c.setBackground(new Color(152, 251, 152)); // Light green for large budgets
                } else if (amount > 100000) {
                    c.setBackground(new Color(255, 255, 224)); // Light yellow for medium budgets
                } else {
                    c.setBackground(new Color(240, 248, 255)); // Light blue for small budgets
                }
                c.setForeground(Color.BLACK);
            }
            
            return c;
        }
    }

    // Inner Dialog Class
    private class ProjectDialog extends JDialog {
        private Project project;
        private ProjectsPanel parentPanel;
        private ProjectDAO projectDAO;
        
        private JTextField titleField, startDateField, endDateField, budgetField;
        private JTextArea descriptionArea;
        private JComboBox<String> statusComboBox;
        private JButton saveButton, cancelButton;
        
        public ProjectDialog(Frame owner, Project project, ProjectsPanel parentPanel) {
            super(owner, project == null ? "Add New Project" : "Edit Project", true);
            this.project = project;
            this.parentPanel = parentPanel;
            this.projectDAO = new ProjectDAO();
            initializeUI();
            if (project != null) {
                populateFields();
            }
        }
        
        private void initializeUI() {
            setLayout(new BorderLayout(10, 10));
            setSize(600, 500);
            setLocationRelativeTo(getOwner());
            
            // Main content panel
            JPanel contentPanel = new JPanel(new GridBagLayout());
            contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            
            // Title
            gbc.gridx = 0; gbc.gridy = 0;
            contentPanel.add(new JLabel("Title:"), gbc);
            gbc.gridx = 1;
            titleField = new JTextField(25);
            contentPanel.add(titleField, gbc);
            
            // Description
            gbc.gridx = 0; gbc.gridy = 1;
            contentPanel.add(new JLabel("Description:"), gbc);
            gbc.gridx = 1;
            descriptionArea = new JTextArea(4, 20);
            descriptionArea.setLineWrap(true);
            descriptionArea.setWrapStyleWord(true);
            JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
            contentPanel.add(descriptionScroll, gbc);
            
            // Status
            gbc.gridx = 0; gbc.gridy = 2;
            contentPanel.add(new JLabel("Status:"), gbc);
            gbc.gridx = 1;
            statusComboBox = new JComboBox<>(new String[]{"Planning", "Active", "Completed", "On Hold", "Cancelled"});
            contentPanel.add(statusComboBox, gbc);
            
            // Start Date
            gbc.gridx = 0; gbc.gridy = 3;
            contentPanel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc);
            gbc.gridx = 1;
            startDateField = new JTextField(25);
            startDateField.setText("2024-01-01");
            contentPanel.add(startDateField, gbc);
            
            // End Date
            gbc.gridx = 0; gbc.gridy = 4;
            contentPanel.add(new JLabel("End Date (YYYY-MM-DD):"), gbc);
            gbc.gridx = 1;
            endDateField = new JTextField(25);
            endDateField.setText("2024-12-31");
            contentPanel.add(endDateField, gbc);
            
            // Budget
            gbc.gridx = 0; gbc.gridy = 5;
            contentPanel.add(new JLabel("Budget:"), gbc);
            gbc.gridx = 1;
            budgetField = new JTextField(25);
            budgetField.setText("0.00");
            contentPanel.add(budgetField, gbc);
            
            // Buttons
            gbc.gridx = 0; gbc.gridy = 6;
            gbc.gridwidth = 2;
            gbc.fill = GridBagConstraints.NONE;
            gbc.anchor = GridBagConstraints.CENTER;
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            saveButton = new JButton("Save");
            cancelButton = new JButton("Cancel");
            
            saveButton.setBackground(new Color(46, 204, 113));
            saveButton.setForeground(Color.WHITE);
            cancelButton.setBackground(new Color(231, 76, 60));
            cancelButton.setForeground(Color.WHITE);
            
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            contentPanel.add(buttonPanel, gbc);
            
            add(contentPanel, BorderLayout.CENTER);
            
            // Event listeners
            saveButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    saveProject();
                }
            });
            
            cancelButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    dispose();
                }
            });
            
            // Enter key listener for save
            getRootPane().setDefaultButton(saveButton);
        }
        
        private void populateFields() {
            titleField.setText(project.getTitle());
            descriptionArea.setText(project.getDescription() != null ? project.getDescription() : "");
            statusComboBox.setSelectedItem(project.getStatus());
            startDateField.setText(project.getStartDate());
            endDateField.setText(project.getEndDate());
            budgetField.setText(String.valueOf(project.getBudget()));
        }
        
        private void saveProject() {
            if (!validateInput()) {
                return;
            }
            
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String status = (String) statusComboBox.getSelectedItem();
            String startDate = startDateField.getText().trim();
            String endDate = endDateField.getText().trim();
            double budget;
            try {
                budget = Double.parseDouble(budgetField.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid budget amount.");
                return;
            }
            
            boolean success;
            if (project == null) {
                // Add new project
                Project newProject = new Project();
                newProject.setTitle(title);
                newProject.setDescription(description);
                newProject.setStatus(status);
                newProject.setStartDate(startDate);
                newProject.setEndDate(endDate);
                newProject.setBudget(budget);
                newProject.setCreatedBy(1); // Default user ID
                
                success = projectDAO.createProject(newProject);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Project created successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Error creating project. Please try again.");
                    return;
                }
            } else {
                // Update existing project
                project.setTitle(title);
                project.setDescription(description);
                project.setStatus(status);
                project.setStartDate(startDate);
                project.setEndDate(endDate);
                project.setBudget(budget);
                
                success = projectDAO.updateProject(project);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Project updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Error updating project. Please try again.");
                    return;
                }
            }
            
            parentPanel.refreshTable();
            dispose();
        }
        
        private boolean validateInput() {
            if (titleField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a project title.");
                return false;
            }
            
            // Validate budget
            try {
                double budget = Double.parseDouble(budgetField.getText().trim());
                if (budget < 0) {
                    JOptionPane.showMessageDialog(this, "Budget cannot be negative.");
                    return false;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid budget amount.");
                return false;
            }
            
            // Validate date formats
            String startDate = startDateField.getText().trim();
            String endDate = endDateField.getText().trim();
            
            if (!startDate.isEmpty() && !startDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(this, "Start date must be in YYYY-MM-DD format or empty.");
                return false;
            }
            
            if (!endDate.isEmpty() && !endDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(this, "End date must be in YYYY-MM-DD format or empty.");
                return false;
            }
            
            return true;
        }
    }

    // Main method to run the application
    public static void main(String[] args) {
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Create and show GUI
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                createAndShowGUI();
            }
        });
    }
    
    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Research Platform - Project Management");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
        frame.setLocationRelativeTo(null);
        
        ProjectsPanel projectsPanel = new ProjectsPanel();
        frame.add(projectsPanel);
        
        frame.setVisible(true);
    }
}

// Project Model Class
class Project {
    private int id;
    private String title;
    private String description;
    private String status;
    private String startDate;
    private String endDate;
    private double budget;
    private int createdBy;
    private String createdAt;

    // Constructors
    public Project() {}

    public Project(int id, String title, String description, String status, String startDate, 
                  String endDate, double budget, int createdBy) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.budget = budget;
        this.createdBy = createdBy;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}

// REAL Database DAO Implementation for Projects
class ProjectDAO {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/research_platform";
    private static final String USERNAME = "root"; // Change to your MySQL username
    private static final String PASSWORD = ""; // Change to your MySQL password

    static {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public List<Project> getAllProjects() {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Project project = extractProjectFromResultSet(rs);
                projects.add(project);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return projects;
    }
    
    public Project getProjectById(int id) {
        String sql = "SELECT * FROM projects WHERE id = ?";
        Project project = null;
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                project = extractProjectFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return project;
    }
    
    public boolean createProject(Project project) {
        String sql = "INSERT INTO projects (title, description, status, start_date, end_date, " +
                    "budget, created_by) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, project.getTitle());
            pstmt.setString(2, project.getDescription());
            pstmt.setString(3, project.getStatus());
            pstmt.setString(4, project.getStartDate());
            pstmt.setString(5, project.getEndDate());
            pstmt.setDouble(6, project.getBudget());
            pstmt.setInt(7, project.getCreatedBy());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        project.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean updateProject(Project project) {
        String sql = "UPDATE projects SET title = ?, description = ?, status = ?, start_date = ?, " +
                    "end_date = ?, budget = ?, created_by = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, project.getTitle());
            pstmt.setString(2, project.getDescription());
            pstmt.setString(3, project.getStatus());
            pstmt.setString(4, project.getStartDate());
            pstmt.setString(5, project.getEndDate());
            pstmt.setDouble(6, project.getBudget());
            pstmt.setInt(7, project.getCreatedBy());
            pstmt.setInt(8, project.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean deleteProject(int id) {
        String sql = "DELETE FROM projects WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public List<Project> searchProjectsByTitle(String searchTerm) {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects WHERE title LIKE ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + searchTerm + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Project project = extractProjectFromResultSet(rs);
                projects.add(project);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return projects;
    }
    
    public List<Project> getProjectsByStatus(String status) {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects WHERE status = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Project project = extractProjectFromResultSet(rs);
                projects.add(project);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return projects;
    }
    
    private Project extractProjectFromResultSet(ResultSet rs) throws SQLException {
        Project project = new Project();
        project.setId(rs.getInt("id"));
        project.setTitle(rs.getString("title"));
        project.setDescription(rs.getString("description"));
        project.setStatus(rs.getString("status"));
        
        // Handle date fields (they might be java.sql.Date objects)
        java.sql.Date startDate = rs.getDate("start_date");
        java.sql.Date endDate = rs.getDate("end_date");
        
        project.setStartDate(startDate != null ? startDate.toString() : null);
        project.setEndDate(endDate != null ? endDate.toString() : null);
        
        project.setBudget(rs.getDouble("budget"));
        project.setCreatedBy(rs.getInt("created_by"));
        project.setCreatedAt(rs.getTimestamp("created_at") != null ? 
                            rs.getTimestamp("created_at").toString() : null);
        return project;
    }
}