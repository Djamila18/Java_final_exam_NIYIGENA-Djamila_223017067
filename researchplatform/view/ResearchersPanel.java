package Com.researchplatform.view;

import Com.researchplatform.dao.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;

public class ResearchersPanel extends JPanel {
    private JTable researchersTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, refreshButton, viewButton;
    private JComboBox<String> roleFilter;
    private ResearcherDAO researcherDAO;

    public ResearchersPanel() {
        this.researcherDAO = new ResearcherDAO();
        initializeUI();
        loadResearchers();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top panel with buttons and search
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(Color.WHITE);
        
        addButton = createStyledButton("Add Researcher", new Color(46, 204, 113));
        editButton = createStyledButton("Edit Researcher", new Color(52, 152, 219));
        deleteButton = createStyledButton("Delete Researcher", new Color(231, 76, 60));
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
        
        roleFilter = new JComboBox<>(new String[]{"All Roles", "Researcher", "Professor", "Student", "Research Assistant", "Lab Technician", "Administrator"});
        roleFilter.setPreferredSize(new Dimension(150, 30));
        
        JButton searchButton = createStyledButton("Search", new Color(241, 196, 15));
        
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("Role:"));
        searchPanel.add(roleFilter);
        searchPanel.add(searchButton);

        topPanel.add(buttonPanel, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Full Name", "Username", "Email", "Department", "Role"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        researchersTable = new JTable(tableModel);
        researchersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        researchersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        researchersTable.setRowHeight(25);
        researchersTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Add renderer for role column
        researchersTable.getColumnModel().getColumn(5).setCellRenderer(new RoleRenderer());
        
        JScrollPane scrollPane = new JScrollPane(researchersTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Research Team"));
        
        // Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // Add event listeners
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showResearcherDialog(null);
            }
        });
        
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                editResearcher();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteResearcher();
            }
        });
        
        viewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewResearcherDetails();
            }
        });
        
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadResearchers();
            }
        });
        
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchResearchers();
            }
        });
        
        // Add real-time search on text change
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { searchResearchers(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { searchResearchers(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { searchResearchers(); }
        });
        
        roleFilter.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchResearchers();
            }
        });
        
        // Add double-click listener to table
        researchersTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewResearcherDetails();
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

    private void loadResearchers() {
        try {
            tableModel.setRowCount(0);
            List<Researcher> researchers = researcherDAO.getAllResearchers();
            
            for (Researcher researcher : researchers) {
                Object[] row = {
                    researcher.getId(),
                    researcher.getFullName(),
                    researcher.getUsername(),
                    researcher.getEmail(),
                    researcher.getDepartment(),
                    researcher.getRole()
                };
                tableModel.addRow(row);
            }
            
            if (researchers.isEmpty()) {
                showInfo("No researchers found. Click 'Add Researcher' to create your first researcher.");
            }
        } catch (Exception e) {
            showError("Error loading researchers: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showResearcherDialog(Researcher researcher) {
        ResearcherDialog dialog = new ResearcherDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), 
            researcher, 
            this
        );
        dialog.setVisible(true);
    }

    private void editResearcher() {
        int selectedRow = researchersTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a researcher to edit.");
            return;
        }
        
        try {
            int researcherId = (Integer) tableModel.getValueAt(selectedRow, 0);
            Researcher researcher = researcherDAO.getResearcherById(researcherId);
            if (researcher != null) {
                showResearcherDialog(researcher);
            } else {
                showError("Error loading researcher details.");
            }
        } catch (Exception e) {
            showError("Error editing researcher: " + e.getMessage());
        }
    }

    private void deleteResearcher() {
        int selectedRow = researchersTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a researcher to delete.");
            return;
        }
        
        try {
            int researcherId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String researcherName = (String) tableModel.getValueAt(selectedRow, 1);
            
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete researcher: " + researcherName + "?\n\n" +
                    "Warning: This will remove all their associated projects and data!",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = researcherDAO.deleteResearcher(researcherId);
                if (success) {
                    loadResearchers();
                    showSuccess("Researcher deleted successfully.");
                } else {
                    showError("Error deleting researcher. Please try again.");
                }
            }
        } catch (Exception e) {
            showError("Error deleting researcher: " + e.getMessage());
        }
    }

    private void viewResearcherDetails() {
        int selectedRow = researchersTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a researcher to view details.");
            return;
        }
        
        try {
            int researcherId = (Integer) tableModel.getValueAt(selectedRow, 0);
            Researcher researcher = researcherDAO.getResearcherById(researcherId);
            if (researcher != null) {
                showResearcherDetailsDialog(researcher);
            } else {
                showError("Error loading researcher details.");
            }
        } catch (Exception e) {
            showError("Error viewing researcher details: " + e.getMessage());
        }
    }

    private void searchResearchers() {
        String searchTerm = searchField.getText().trim();
        String roleFilterValue = (String) roleFilter.getSelectedItem();
        
        try {
            // Use table row sorter for client-side filtering (more efficient)
            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
            researchersTable.setRowSorter(sorter);
            
            List<RowFilter<Object, Object>> filters = new ArrayList<>();
            
            // Text search filter (search in name, username, email, department)
            if (!searchTerm.isEmpty()) {
                filters.add(RowFilter.regexFilter("(?i)" + searchTerm, 1, 2, 3, 4));
            }
            
            // Role filter
            if (!"All Roles".equals(roleFilterValue)) {
                filters.add(RowFilter.regexFilter("^" + roleFilterValue + "$", 5));
            }
            
            // Apply combined filter
            if (filters.isEmpty()) {
                sorter.setRowFilter(null); // Show all rows
            } else {
                sorter.setRowFilter(RowFilter.andFilter(filters));
            }
            
            // Show message if no results after filtering
            if (researchersTable.getRowCount() == 0) {
                showInfo("No researchers found matching your search criteria.");
            }
            
        } catch (Exception e) {
            showError("Error applying search filters: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showResearcherDetailsDialog(Researcher researcher) {
        final JDialog detailsDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Researcher Details", true);
        detailsDialog.setLayout(new BorderLayout(10, 10));
        detailsDialog.setSize(500, 400);
        detailsDialog.setLocationRelativeTo(this);
        
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Create details text area
        JTextArea detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detailsArea.setBackground(Color.WHITE);
        
        StringBuilder details = new StringBuilder();
        details.append("RESEARCHER DETAILS\n");
        details.append("==================\n\n");
        details.append("ID: ").append(researcher.getId()).append("\n");
        details.append("Full Name: ").append(researcher.getFullName()).append("\n");
        details.append("Username: ").append(researcher.getUsername()).append("\n");
        details.append("Email: ").append(researcher.getEmail()).append("\n");
        details.append("Department: ").append(researcher.getDepartment() != null ? researcher.getDepartment() : "Not specified").append("\n");
        details.append("Role: ").append(researcher.getRole()).append("\n");
        details.append("Created At: ").append(researcher.getCreatedAt() != null ? researcher.getCreatedAt() : "Not available").append("\n");
        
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
        loadResearchers();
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

    // Custom renderer for role column
    private class RoleRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected && value != null) {
                String role = value.toString();
                switch (role) {
                    case "Professor":
                        c.setBackground(new Color(144, 238, 144)); // Light green
                        break;
                    case "Lab Technician":
                        c.setBackground(new Color(173, 216, 230)); // Light blue
                        break;
                    case "Research Assistant":
                        c.setBackground(new Color(255, 218, 185)); // Light orange
                        break;
                    case "Administrator":
                        c.setBackground(new Color(221, 160, 221)); // Light purple
                        break;
                    case "Researcher":
                        c.setBackground(new Color(255, 255, 224)); // Light yellow
                        break;
                    case "Student":
                        c.setBackground(new Color(240, 230, 140)); // Light khaki
                        break;
                    default:
                        c.setBackground(Color.WHITE);
                }
                c.setForeground(Color.BLACK);
            }
            
            return c;
        }
    }

    // Inner Dialog Class
    private class ResearcherDialog extends JDialog {
        private Researcher researcher;
        private ResearchersPanel parentPanel;
        private ResearcherDAO researcherDAO;
        
        private JTextField fullNameField, usernameField, emailField, departmentField;
        private JPasswordField passwordField, confirmPasswordField;
        private JComboBox<String> roleComboBox;
        private JButton saveButton, cancelButton;
        private JCheckBox changePasswordCheckbox;
        
        public ResearcherDialog(Frame owner, Researcher researcher, ResearchersPanel parentPanel) {
            super(owner, researcher == null ? "Add New Researcher" : "Edit Researcher", true);
            this.researcher = researcher;
            this.parentPanel = parentPanel;
            this.researcherDAO = new ResearcherDAO();
            initializeUI();
            if (researcher != null) {
                populateFields();
            }
        }
        
        private void initializeUI() {
            setLayout(new BorderLayout(10, 10));
            setSize(500, 500);
            setLocationRelativeTo(getOwner());
            
            // Main content panel
            JPanel contentPanel = new JPanel(new GridBagLayout());
            contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            
            // Full Name
            gbc.gridx = 0; gbc.gridy = 0;
            contentPanel.add(new JLabel("Full Name:"), gbc);
            gbc.gridx = 1;
            fullNameField = new JTextField(25);
            contentPanel.add(fullNameField, gbc);
            
            // Username
            gbc.gridx = 0; gbc.gridy = 1;
            contentPanel.add(new JLabel("Username:"), gbc);
            gbc.gridx = 1;
            usernameField = new JTextField(25);
            contentPanel.add(usernameField, gbc);
            
            // Email
            gbc.gridx = 0; gbc.gridy = 2;
            contentPanel.add(new JLabel("Email:"), gbc);
            gbc.gridx = 1;
            emailField = new JTextField(25);
            contentPanel.add(emailField, gbc);
            
            // Department
            gbc.gridx = 0; gbc.gridy = 3;
            contentPanel.add(new JLabel("Department:"), gbc);
            gbc.gridx = 1;
            departmentField = new JTextField(25);
            contentPanel.add(departmentField, gbc);
            
            // Role
            gbc.gridx = 0; gbc.gridy = 4;
            contentPanel.add(new JLabel("Role:"), gbc);
            gbc.gridx = 1;
            roleComboBox = new JComboBox<>(new String[]{"Researcher", "Professor", "Student", "Research Assistant", "Lab Technician", "Administrator"});
            contentPanel.add(roleComboBox, gbc);
            
            // Password fields (only for new researchers or when changing password)
            if (researcher == null) {
                // Password
                gbc.gridx = 0; gbc.gridy = 5;
                contentPanel.add(new JLabel("Password:"), gbc);
                gbc.gridx = 1;
                passwordField = new JPasswordField(25);
                contentPanel.add(passwordField, gbc);
                
                // Confirm Password
                gbc.gridx = 0; gbc.gridy = 6;
                contentPanel.add(new JLabel("Confirm Password:"), gbc);
                gbc.gridx = 1;
                confirmPasswordField = new JPasswordField(25);
                contentPanel.add(confirmPasswordField, gbc);
            } else {
                // Change password checkbox for existing researchers
                gbc.gridx = 0; gbc.gridy = 5;
                gbc.gridwidth = 2;
                changePasswordCheckbox = new JCheckBox("Change Password");
                changePasswordCheckbox.addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        togglePasswordFields();
                    }
                });
                contentPanel.add(changePasswordCheckbox, gbc);
                
                // Initially hidden password fields
                gbc.gridx = 0; gbc.gridy = 6;
                gbc.gridwidth = 1;
                contentPanel.add(new JLabel("New Password:"), gbc);
                gbc.gridx = 1;
                passwordField = new JPasswordField(25);
                passwordField.setVisible(false);
                contentPanel.add(passwordField, gbc);
                
                gbc.gridx = 0; gbc.gridy = 7;
                contentPanel.add(new JLabel("Confirm Password:"), gbc);
                gbc.gridx = 1;
                confirmPasswordField = new JPasswordField(25);
                confirmPasswordField.setVisible(false);
                contentPanel.add(confirmPasswordField, gbc);
            }
            
            // Buttons
            gbc.gridx = 0; gbc.gridy = 8;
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
                    saveResearcher();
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
        
        private void togglePasswordFields() {
            boolean visible = changePasswordCheckbox.isSelected();
            passwordField.setVisible(visible);
            confirmPasswordField.setVisible(visible);
            
            // Update labels visibility
            Component[] components = ((JPanel)getContentPane().getComponent(0)).getComponents();
            for (Component comp : components) {
                if (comp instanceof JLabel) {
                    JLabel label = (JLabel) comp;
                    if (label.getText().equals("New Password:") || label.getText().equals("Confirm Password:")) {
                        label.setVisible(visible);
                    }
                }
            }
            
            pack();
            setLocationRelativeTo(getOwner());
        }
        
        private void populateFields() {
            fullNameField.setText(researcher.getFullName());
            usernameField.setText(researcher.getUsername());
            emailField.setText(researcher.getEmail());
            departmentField.setText(researcher.getDepartment() != null ? researcher.getDepartment() : "");
            roleComboBox.setSelectedItem(researcher.getRole());
        }
        
        private void saveResearcher() {
            if (!validateInput()) {
                return;
            }
            
            try {
                String fullName = fullNameField.getText().trim();
                String username = usernameField.getText().trim();
                String email = emailField.getText().trim();
                String department = departmentField.getText().trim();
                String role = (String) roleComboBox.getSelectedItem();
                String password = null;
                
                // Handle password
                if (researcher == null) {
                    // New researcher - password is required
                    password = new String(passwordField.getPassword());
                } else if (changePasswordCheckbox != null && changePasswordCheckbox.isSelected()) {
                    // Existing researcher changing password
                    password = new String(passwordField.getPassword());
                }
                
                boolean success;
                if (researcher == null) {
                    // Add new researcher
                    Researcher newResearcher = new Researcher();
                    newResearcher.setFirstName(fullName);
                    newResearcher.setUsername(username);
                    newResearcher.setEmail(email);
                    newResearcher.setDepartment(department);
                    newResearcher.setRole(role);
                    newResearcher.setPassword(password);
                    
                    success = researcherDAO.createResearcher(newResearcher);
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Researcher created successfully!");
                    } else {
                        JOptionPane.showMessageDialog(this, "Error creating researcher. Username or email might already exist.");
                        return;
                    }
                } else {
                    // Update existing researcher
                    researcher.setFirstName(fullName);
                    researcher.setUsername(username);
                    researcher.setEmail(email);
                    researcher.setDepartment(department);
                    researcher.setRole(role);
                    if (password != null) {
                        researcher.setPassword(password);
                    }
                    
                    success = researcherDAO.updateResearcher(researcher);
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Researcher updated successfully!");
                    } else {
                        JOptionPane.showMessageDialog(this, "Error updating researcher. Username or email might already exist.");
                        return;
                    }
                }
                
                parentPanel.refreshTable();
                dispose();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error saving researcher: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private boolean validateInput() {
            try {
                if (fullNameField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter full name.");
                    return false;
                }
                
                if (usernameField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter username.");
                    return false;
                }
                
                if (emailField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter email.");
                    return false;
                }
                
                // Email format validation
                String email = emailField.getText().trim();
                if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid email address.");
                    return false;
                }
                
                // Password validation for new researchers
                if (researcher == null) {
                    String password = new String(passwordField.getPassword());
                    String confirmPassword = new String(confirmPasswordField.getPassword());
                    
                    if (password.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter a password.");
                        return false;
                    }
                    
                    if (password.length() < 6) {
                        JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long.");
                        return false;
                    }
                    
                    if (!password.equals(confirmPassword)) {
                        JOptionPane.showMessageDialog(this, "Passwords do not match.");
                        return false;
                    }
                }
                
                // Password validation for existing researchers changing password
                if (researcher != null && changePasswordCheckbox != null && changePasswordCheckbox.isSelected()) {
                    String password = new String(passwordField.getPassword());
                    String confirmPassword = new String(confirmPasswordField.getPassword());
                    
                    if (password.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter a new password.");
                        return false;
                    }
                    
                    if (password.length() < 6) {
                        JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long.");
                        return false;
                    }
                    
                    if (!password.equals(confirmPassword)) {
                        JOptionPane.showMessageDialog(this, "Passwords do not match.");
                        return false;
                    }
                }
                
                return true;
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Validation error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
    }
}

// REAL Database DAO Implementation for Researchers
class ResearcherDAO {
    
    public List<Researcher> getAllResearchers() {
        List<Researcher> researchers = new ArrayList<>();
        String sql = "SELECT id, full_name, username, email, department, role, created_at FROM researchers";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Researcher researcher = extractResearcherFromResultSet(rs);
                researchers.add(researcher);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return researchers;
    }
    
    public Researcher getResearcherById(int id) {
        String sql = "SELECT id, full_name, username, email, department, role, created_at FROM researchers WHERE id = ?";
        Researcher researcher = null;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                researcher = extractResearcherFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return researcher;
    }
    
    public boolean createResearcher(Researcher researcher) {
        String sql = "INSERT INTO researchers (full_name, username, email, password, department, role) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, researcher.getFullName());
            pstmt.setString(2, researcher.getUsername());
            pstmt.setString(3, researcher.getEmail());
            pstmt.setString(4, researcher.getPassword()); // In real app, hash this password
            pstmt.setString(5, researcher.getDepartment());
            pstmt.setString(6, researcher.getRole());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        researcher.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean updateResearcher(Researcher researcher) {
        String sql;
        if (researcher.getPassword() != null && !researcher.getPassword().isEmpty()) {
            sql = "UPDATE researchers SET full_name = ?, username = ?, email = ?, password = ?, department = ?, role = ? WHERE id = ?";
        } else {
            sql = "UPDATE researchers SET full_name = ?, username = ?, email = ?, department = ?, role = ? WHERE id = ?";
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (researcher.getPassword() != null && !researcher.getPassword().isEmpty()) {
                pstmt.setString(1, researcher.getFullName());
                pstmt.setString(2, researcher.getUsername());
                pstmt.setString(3, researcher.getEmail());
                pstmt.setString(4, researcher.getPassword()); // In real app, hash this password
                pstmt.setString(5, researcher.getDepartment());
                pstmt.setString(6, researcher.getRole());
                pstmt.setInt(7, researcher.getId());
            } else {
                pstmt.setString(1, researcher.getFullName());
                pstmt.setString(2, researcher.getUsername());
                pstmt.setString(3, researcher.getEmail());
                pstmt.setString(4, researcher.getDepartment());
                pstmt.setString(5, researcher.getRole());
                pstmt.setInt(6, researcher.getId());
            }
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean deleteResearcher(int id) {
        String sql = "DELETE FROM researchers WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public List<Researcher> searchResearchers(String searchTerm) {
        List<Researcher> researchers = new ArrayList<>();
        String sql = "SELECT id, full_name, username, email, department, role, created_at FROM researchers " +
                    "WHERE full_name LIKE ? OR username LIKE ? OR email LIKE ? OR department LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + searchTerm + "%");
            pstmt.setString(2, "%" + searchTerm + "%");
            pstmt.setString(3, "%" + searchTerm + "%");
            pstmt.setString(4, "%" + searchTerm + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Researcher researcher = extractResearcherFromResultSet(rs);
                researchers.add(researcher);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return researchers;
    }
    
    public List<Researcher> getResearchersByRole(String role) {
        List<Researcher> researchers = new ArrayList<>();
        String sql = "SELECT id, full_name, username, email, department, role, created_at FROM researchers WHERE role = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, role);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Researcher researcher = extractResearcherFromResultSet(rs);
                researchers.add(researcher);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return researchers;
    }
    
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM researchers WHERE username = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM researchers WHERE email = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private Researcher extractResearcherFromResultSet(ResultSet rs) throws SQLException {
        Researcher researcher = new Researcher();
        researcher.setId(rs.getInt("id"));
        researcher.setFirstName(rs.getString("full_name"));
        researcher.setUsername(rs.getString("username"));
        researcher.setEmail(rs.getString("email"));
        researcher.setDepartment(rs.getString("department"));
        researcher.setRole(rs.getString("role"));
        researcher.setCreatedAt(rs.getTimestamp("created_at") != null ? 
                               rs.getTimestamp("created_at").toString() : null);
        return researcher;
    }
}