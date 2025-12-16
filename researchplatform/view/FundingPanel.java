package Com.researchplatform.view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;

public class FundingPanel extends JPanel {
    private JTable fundingTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, refreshButton, viewButton;
    private JComboBox<String> statusFilter;
    private FundingDAO fundingDAO;

    public FundingPanel() {
        this.fundingDAO = new FundingDAO();
        initializeUI();
        loadFunding();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top panel with buttons and search
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(Color.WHITE);
        
        addButton = createStyledButton("Add Funding", new Color(46, 204, 113));
        editButton = createStyledButton("Edit Funding", new Color(52, 152, 219));
        deleteButton = createStyledButton("Delete Funding", new Color(231, 76, 60));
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
        
        statusFilter = new JComboBox<>(new String[]{"All Status", "Pending", "Active", "Completed", "Cancelled", "Rejected"});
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
        String[] columns = {"ID", "Grant Number", "Source", "Amount", "Start Date", "End Date", "Status", "Project ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        fundingTable = new JTable(tableModel);
        fundingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fundingTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        fundingTable.setRowHeight(25);
        fundingTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Add renderer for amount column (currency formatting)
        fundingTable.getColumnModel().getColumn(3).setCellRenderer(new CurrencyRenderer());
        // Add renderer for status column
        fundingTable.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());
        
        JScrollPane scrollPane = new JScrollPane(fundingTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Research Funding"));
        
        // Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // Add event listeners
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showFundingDialog(null);
            }
        });
        
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                editFunding();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteFunding();
            }
        });
        
        viewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewFundingDetails();
            }
        });
        
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadFunding();
            }
        });
        
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchFunding();
            }
        });
        
        // Add double-click listener to table
        fundingTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewFundingDetails();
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

    private void loadFunding() {
        tableModel.setRowCount(0);
        List<Funding> fundingList = fundingDAO.getAllFunding();
        
        for (Funding funding : fundingList) {
            Object[] row = {
                funding.getId(),
                funding.getGrantNumber(),
                funding.getSource(),
                funding.getAmount(),
                funding.getStartDate(),
                funding.getEndDate(),
                funding.getStatus(),
                funding.getProjectId()
            };
            tableModel.addRow(row);
        }
        
        if (fundingList.isEmpty()) {
            showInfo("No funding records found. Click 'Add Funding' to create your first funding record.");
        }
    }

    private void showFundingDialog(Funding funding) {
        FundingDialog dialog = new FundingDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), 
            funding, 
            this
        );
        dialog.setVisible(true);
    }

    private void editFunding() {
        int selectedRow = fundingTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a funding record to edit.");
            return;
        }
        
        int fundingId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Funding funding = fundingDAO.getFundingById(fundingId);
        if (funding != null) {
            showFundingDialog(funding);
        } else {
            showError("Error loading funding details.");
        }
    }

    private void deleteFunding() {
        int selectedRow = fundingTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a funding record to delete.");
            return;
        }
        
        int fundingId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String grantNumber = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete funding record: " + grantNumber + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = fundingDAO.deleteFunding(fundingId);
            if (success) {
                loadFunding();
                showSuccess("Funding record deleted successfully.");
            } else {
                showError("Error deleting funding record. Please try again.");
            }
        }
    }

    private void viewFundingDetails() {
        int selectedRow = fundingTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a funding record to view details.");
            return;
        }
        
        int fundingId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Funding funding = fundingDAO.getFundingById(fundingId);
        if (funding != null) {
            showFundingDetailsDialog(funding);
        } else {
            showError("Error loading funding details.");
        }
    }

    private void searchFunding() {
        String searchTerm = searchField.getText().trim();
        String statusFilterValue = (String) statusFilter.getSelectedItem();
        
        tableModel.setRowCount(0);
        List<Funding> fundingList;
        
        if (!searchTerm.isEmpty() && !"All Status".equals(statusFilterValue)) {
            // Search by grant number/source and filter by status
            fundingList = fundingDAO.searchFundingByGrantOrSource(searchTerm);
            // Filter by status in code
            java.util.Iterator<Funding> iterator = fundingList.iterator();
            while (iterator.hasNext()) {
                Funding funding = iterator.next();
                if (!funding.getStatus().equals(statusFilterValue)) {
                    iterator.remove();
                }
            }
        } else if (!searchTerm.isEmpty()) {
            // Search by grant number/source only
            fundingList = fundingDAO.searchFundingByGrantOrSource(searchTerm);
        } else if (!"All Status".equals(statusFilterValue)) {
            // Filter by status only
            fundingList = fundingDAO.getFundingByStatus(statusFilterValue);
        } else {
            // Show all funding
            fundingList = fundingDAO.getAllFunding();
        }
        
        for (Funding funding : fundingList) {
            Object[] row = {
                funding.getId(),
                funding.getGrantNumber(),
                funding.getSource(),
                funding.getAmount(),
                funding.getStartDate(),
                funding.getEndDate(),
                funding.getStatus(),
                funding.getProjectId()
            };
            tableModel.addRow(row);
        }
        
        if (fundingList.isEmpty()) {
            showInfo("No funding records found matching your search criteria.");
        }
    }

    private void showFundingDetailsDialog(Funding funding) {
        final JDialog detailsDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Funding Details", true);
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
        details.append("FUNDING DETAILS\n");
        details.append("===============\n\n");
        details.append("ID: ").append(funding.getId()).append("\n");
        details.append("Grant Number: ").append(funding.getGrantNumber()).append("\n");
        details.append("Source: ").append(funding.getSource()).append("\n");
        details.append("Amount: $").append(String.format("%,.2f", funding.getAmount())).append("\n");
        details.append("Start Date: ").append(funding.getStartDate()).append("\n");
        details.append("End Date: ").append(funding.getEndDate()).append("\n");
        details.append("Status: ").append(funding.getStatus()).append("\n");
        details.append("Project ID: ").append(funding.getProjectId()).append("\n");
        details.append("Created By: ").append(funding.getCreatedBy()).append("\n");
        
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
        loadFunding();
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
                
                // Color coding based on amount
                if (amount > 1000000) {
                    c.setBackground(new Color(152, 251, 152)); // Light green for large amounts
                } else if (amount > 100000) {
                    c.setBackground(new Color(255, 255, 224)); // Light yellow for medium amounts
                } else {
                    c.setBackground(new Color(240, 248, 255)); // Light blue for small amounts
                }
                c.setForeground(Color.BLACK);
            }
            
            return c;
        }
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
                    case "Pending":
                        c.setBackground(new Color(255, 255, 153)); // Light yellow
                        break;
                    case "Completed":
                        c.setBackground(new Color(173, 216, 230)); // Light blue
                        break;
                    case "Cancelled":
                    case "Rejected":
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

    // Inner Dialog Class
    private class FundingDialog extends JDialog {
        private Funding funding;
        private FundingPanel parentPanel;
        private FundingDAO fundingDAO;
        
        private JTextField grantNumberField, sourceField, amountField, startDateField, endDateField;
        private JComboBox<String> statusComboBox;
        private JSpinner projectIdSpinner;
        private JButton saveButton, cancelButton;
        
        public FundingDialog(Frame owner, Funding funding, FundingPanel parentPanel) {
            super(owner, funding == null ? "Add New Funding" : "Edit Funding", true);
            this.funding = funding;
            this.parentPanel = parentPanel;
            this.fundingDAO = new FundingDAO();
            initializeUI();
            if (funding != null) {
                populateFields();
            }
        }
        
        private void initializeUI() {
            setLayout(new BorderLayout(10, 10));
            setSize(500, 400);
            setLocationRelativeTo(getOwner());
            
            // Main content panel
            JPanel contentPanel = new JPanel(new GridBagLayout());
            contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            
            // Grant Number
            gbc.gridx = 0; gbc.gridy = 0;
            contentPanel.add(new JLabel("Grant Number:"), gbc);
            gbc.gridx = 1;
            grantNumberField = new JTextField(25);
            contentPanel.add(grantNumberField, gbc);
            
            // Source
            gbc.gridx = 0; gbc.gridy = 1;
            contentPanel.add(new JLabel("Source:"), gbc);
            gbc.gridx = 1;
            sourceField = new JTextField(25);
            contentPanel.add(sourceField, gbc);
            
            // Amount
            gbc.gridx = 0; gbc.gridy = 2;
            contentPanel.add(new JLabel("Amount:"), gbc);
            gbc.gridx = 1;
            amountField = new JTextField(25);
            amountField.setText("0.00");
            contentPanel.add(amountField, gbc);
            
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
            
            // Status
            gbc.gridx = 0; gbc.gridy = 5;
            contentPanel.add(new JLabel("Status:"), gbc);
            gbc.gridx = 1;
            statusComboBox = new JComboBox<>(new String[]{"Pending", "Active", "Completed", "Cancelled", "Rejected"});
            contentPanel.add(statusComboBox, gbc);
            
            // Project ID
            gbc.gridx = 0; gbc.gridy = 6;
            contentPanel.add(new JLabel("Project ID:"), gbc);
            gbc.gridx = 1;
            projectIdSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
            contentPanel.add(projectIdSpinner, gbc);
            
            // Buttons
            gbc.gridx = 0; gbc.gridy = 7;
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
                    saveFunding();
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
            grantNumberField.setText(funding.getGrantNumber());
            sourceField.setText(funding.getSource());
            amountField.setText(String.valueOf(funding.getAmount()));
            startDateField.setText(funding.getStartDate());
            endDateField.setText(funding.getEndDate());
            statusComboBox.setSelectedItem(funding.getStatus());
            projectIdSpinner.setValue(funding.getProjectId());
        }
        
        private void saveFunding() {
            if (!validateInput()) {
                return;
            }
            
            String grantNumber = grantNumberField.getText().trim();
            String source = sourceField.getText().trim();
            double amount;
            try {
                amount = Double.parseDouble(amountField.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount.");
                return;
            }
            String startDate = startDateField.getText().trim();
            String endDate = endDateField.getText().trim();
            String status = (String) statusComboBox.getSelectedItem();
            int projectId = (Integer) projectIdSpinner.getValue();
            
            boolean success;
            if (funding == null) {
                // Add new funding
                Funding newFunding = new Funding();
                newFunding.setGrantNumber(grantNumber);
                newFunding.setSource(source);
                newFunding.setAmount(amount);
                newFunding.setStartDate(startDate);
                newFunding.setEndDate(endDate);
                newFunding.setStatus(status);
                newFunding.setProjectId(projectId);
                newFunding.setCreatedBy(1); // Default user ID
                
                success = fundingDAO.createFunding(newFunding);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Funding record created successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Error creating funding record. Please try again.");
                    return;
                }
            } else {
                // Update existing funding
                funding.setGrantNumber(grantNumber);
                funding.setSource(source);
                funding.setAmount(amount);
                funding.setStartDate(startDate);
                funding.setEndDate(endDate);
                funding.setStatus(status);
                funding.setProjectId(projectId);
                
                success = fundingDAO.updateFunding(funding);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Funding record updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Error updating funding record. Please try again.");
                    return;
                }
            }
            
            parentPanel.refreshTable();
            dispose();
        }
        
        private boolean validateInput() {
            if (grantNumberField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a grant number.");
                return false;
            }
            
            if (sourceField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a funding source.");
                return false;
            }
            
            // Validate amount
            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be greater than zero.");
                    return false;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount.");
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
        JFrame frame = new JFrame("Research Platform - Funding Management");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
        frame.setLocationRelativeTo(null);
        
        FundingPanel fundingPanel = new FundingPanel();
        frame.add(fundingPanel);
        
        frame.setVisible(true);
    }
}

// Funding Model Class
class Funding {
    private int id;
    private String grantNumber;
    private String source;
    private double amount;
    private String startDate;
    private String endDate;
    private String status;
    private int projectId;
    private int createdBy;
    private String createdAt;

    // Constructors
    public Funding() {}

    public Funding(int id, String grantNumber, String source, double amount, String startDate, 
                  String endDate, String status, int projectId, int createdBy) {
        this.id = id;
        this.grantNumber = grantNumber;
        this.source = source;
        this.amount = amount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.projectId = projectId;
        this.createdBy = createdBy;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getGrantNumber() { return grantNumber; }
    public void setGrantNumber(String grantNumber) { this.grantNumber = grantNumber; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}

// REAL Database DAO Implementation for Funding
class FundingDAO {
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

    public List<Funding> getAllFunding() {
        List<Funding> fundingList = new ArrayList<>();
        String sql = "SELECT * FROM funding";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Funding funding = extractFundingFromResultSet(rs);
                fundingList.add(funding);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fundingList;
    }
    
    public Funding getFundingById(int id) {
        String sql = "SELECT * FROM funding WHERE id = ?";
        Funding funding = null;
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                funding = extractFundingFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return funding;
    }
    
    public boolean createFunding(Funding funding) {
        String sql = "INSERT INTO funding (grant_number, source, amount, start_date, end_date, " +
                    "status, project_id, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, funding.getGrantNumber());
            pstmt.setString(2, funding.getSource());
            pstmt.setDouble(3, funding.getAmount());
            pstmt.setString(4, funding.getStartDate());
            pstmt.setString(5, funding.getEndDate());
            pstmt.setString(6, funding.getStatus());
            pstmt.setInt(7, funding.getProjectId());
            pstmt.setInt(8, funding.getCreatedBy());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        funding.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean updateFunding(Funding funding) {
        String sql = "UPDATE funding SET grant_number = ?, source = ?, amount = ?, start_date = ?, " +
                    "end_date = ?, status = ?, project_id = ?, created_by = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, funding.getGrantNumber());
            pstmt.setString(2, funding.getSource());
            pstmt.setDouble(3, funding.getAmount());
            pstmt.setString(4, funding.getStartDate());
            pstmt.setString(5, funding.getEndDate());
            pstmt.setString(6, funding.getStatus());
            pstmt.setInt(7, funding.getProjectId());
            pstmt.setInt(8, funding.getCreatedBy());
            pstmt.setInt(9, funding.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean deleteFunding(int id) {
        String sql = "DELETE FROM funding WHERE id = ?";
        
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
    
    public List<Funding> searchFundingByGrantOrSource(String searchTerm) {
        List<Funding> fundingList = new ArrayList<>();
        String sql = "SELECT * FROM funding WHERE grant_number LIKE ? OR source LIKE ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + searchTerm + "%");
            pstmt.setString(2, "%" + searchTerm + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Funding funding = extractFundingFromResultSet(rs);
                fundingList.add(funding);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fundingList;
    }
    
    public List<Funding> getFundingByStatus(String status) {
        List<Funding> fundingList = new ArrayList<>();
        String sql = "SELECT * FROM funding WHERE status = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Funding funding = extractFundingFromResultSet(rs);
                fundingList.add(funding);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fundingList;
    }
    
    private Funding extractFundingFromResultSet(ResultSet rs) throws SQLException {
        Funding funding = new Funding();
        funding.setId(rs.getInt("id"));
        funding.setGrantNumber(rs.getString("grant_number"));
        funding.setSource(rs.getString("source"));
        funding.setAmount(rs.getDouble("amount"));
        funding.setStartDate(rs.getString("start_date"));
        funding.setEndDate(rs.getString("end_date"));
        funding.setStatus(rs.getString("status"));
        funding.setProjectId(rs.getInt("project_id"));
        funding.setCreatedBy(rs.getInt("created_by"));
        funding.setCreatedAt(rs.getTimestamp("created_at") != null ? 
                            rs.getTimestamp("created_at").toString() : null);
        return funding;
    }
}