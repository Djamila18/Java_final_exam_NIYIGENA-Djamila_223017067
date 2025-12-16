package Com.researchplatform.view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;

public class DatasetsPanel extends JPanel {
    private JTable datasetsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, refreshButton, viewButton;
    private JComboBox<String> accessLevelFilter;
    private DatasetDAO datasetDAO;

    public DatasetsPanel() {
        this.datasetDAO = new DatasetDAO();
        initializeUI();
        loadDatasets();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top panel with buttons and search
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(Color.WHITE);
        
        addButton = createStyledButton("Add Dataset", new Color(46, 204, 113));
        editButton = createStyledButton("Edit Dataset", new Color(52, 152, 219));
        deleteButton = createStyledButton("Delete Dataset", new Color(231, 76, 60));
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
        
        accessLevelFilter = new JComboBox<String>(new String[]{"All Access", "Public", "Internal", "Restricted", "Private"});
        accessLevelFilter.setPreferredSize(new Dimension(150, 30));
        
        JButton searchButton = createStyledButton("Search", new Color(241, 196, 15));
        
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("Access Level:"));
        searchPanel.add(accessLevelFilter);
        searchPanel.add(searchButton);

        topPanel.add(buttonPanel, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Name", "Data Type", "File Size (MB)", "File Format", "Access Level", "Created Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        datasetsTable = new JTable(tableModel);
        datasetsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        datasetsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        datasetsTable.setRowHeight(25);
        datasetsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Add renderer for access level column
        datasetsTable.getColumnModel().getColumn(5).setCellRenderer(new AccessLevelRenderer());
        
        JScrollPane scrollPane = new JScrollPane(datasetsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Research Datasets"));
        
        // Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // Add event listeners
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showDatasetDialog(null);
            }
        });
        
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                editDataset();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteDataset();
            }
        });
        
        viewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewDatasetDetails();
            }
        });
        
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadDatasets();
            }
        });
        
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchDatasets();
            }
        });
        
        // Add double-click listener to table
        datasetsTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewDatasetDetails();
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

    private void loadDatasets() {
        tableModel.setRowCount(0);
        List<Dataset> datasets = datasetDAO.getAllDatasets();
        
        for (Dataset dataset : datasets) {
            Object[] row = {
                dataset.getId(),
                dataset.getName(),
                dataset.getDataType(),
                String.format("%.2f", dataset.getFileSize()),
                dataset.getFileFormat(),
                dataset.getAccessLevel(),
                dataset.getCreatedDate()
            };
            tableModel.addRow(row);
        }
        
        if (datasets.isEmpty()) {
            showInfo("No datasets found. Click 'Add Dataset' to create your first dataset.");
        }
    }

    private void showDatasetDialog(Dataset dataset) {
        DatasetDialog dialog = new DatasetDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), 
            dataset, 
            this
        );
        dialog.setVisible(true);
    }

    private void editDataset() {
        int selectedRow = datasetsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a dataset to edit.");
            return;
        }
        
        int datasetId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Dataset dataset = datasetDAO.getDatasetById(datasetId);
        if (dataset != null) {
            showDatasetDialog(dataset);
        } else {
            showError("Error loading dataset details.");
        }
    }

    private void deleteDataset() {
        int selectedRow = datasetsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a dataset to delete.");
            return;
        }
        
        int datasetId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String datasetName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete dataset: " + datasetName + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = datasetDAO.deleteDataset(datasetId);
            if (success) {
                loadDatasets();
                showSuccess("Dataset deleted successfully.");
            } else {
                showError("Error deleting dataset. Please try again.");
            }
        }
    }

    private void viewDatasetDetails() {
        int selectedRow = datasetsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a dataset to view details.");
            return;
        }
        
        int datasetId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Dataset dataset = datasetDAO.getDatasetById(datasetId);
        if (dataset != null) {
            showDatasetDetailsDialog(dataset);
        } else {
            showError("Error loading dataset details.");
        }
    }

    private void searchDatasets() {
        String searchTerm = searchField.getText().trim();
        String accessLevelFilterValue = (String) accessLevelFilter.getSelectedItem();
        
        tableModel.setRowCount(0);
        List<Dataset> datasets;
        
        if (!searchTerm.isEmpty() && !"All Access".equals(accessLevelFilterValue)) {
            // Search by name and filter by access level
            datasets = datasetDAO.searchDatasetsByName(searchTerm);
            // Filter by access level in code since DAO doesn't have combined search
            java.util.Iterator<Dataset> iterator = datasets.iterator();
            while (iterator.hasNext()) {
                Dataset dataset = iterator.next();
                if (!dataset.getAccessLevel().equals(accessLevelFilterValue)) {
                    iterator.remove();
                }
            }
        } else if (!searchTerm.isEmpty()) {
            // Search by name only
            datasets = datasetDAO.searchDatasetsByName(searchTerm);
        } else if (!"All Access".equals(accessLevelFilterValue)) {
            // Filter by access level only
            datasets = datasetDAO.getDatasetsByAccessLevel(accessLevelFilterValue);
        } else {
            // Show all datasets
            datasets = datasetDAO.getAllDatasets();
        }
        
        for (Dataset dataset : datasets) {
            Object[] row = {
                dataset.getId(),
                dataset.getName(),
                dataset.getDataType(),
                String.format("%.2f", dataset.getFileSize()),
                dataset.getFileFormat(),
                dataset.getAccessLevel(),
                dataset.getCreatedDate()
            };
            tableModel.addRow(row);
        }
        
        if (datasets.isEmpty()) {
            showInfo("No datasets found matching your search criteria.");
        }
    }

    private void showDatasetDetailsDialog(Dataset dataset) {
        final JDialog detailsDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Dataset Details", true);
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
        details.append("DATASET DETAILS\n");
        details.append("===============\n\n");
        details.append("ID: ").append(dataset.getId()).append("\n");
        details.append("Name: ").append(dataset.getName()).append("\n");
        details.append("Description: ").append(dataset.getDescription() != null ? dataset.getDescription() : "No description").append("\n");
        details.append("Data Type: ").append(dataset.getDataType()).append("\n");
        details.append("File Size: ").append(String.format("%.2f MB", dataset.getFileSize())).append("\n");
        details.append("File Format: ").append(dataset.getFileFormat()).append("\n");
        details.append("Access Level: ").append(dataset.getAccessLevel()).append("\n");
        details.append("Created Date: ").append(dataset.getCreatedDate()).append("\n");
        details.append("Project ID: ").append(dataset.getProjectId()).append("\n");
        details.append("Created By: ").append(dataset.getCreatedBy()).append("\n");
        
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
        loadDatasets();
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

    // Custom renderer for access level column
    private class AccessLevelRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null) {
                String accessLevel = value.toString();
                switch (accessLevel) {
                    case "Public":
                        c.setBackground(new Color(144, 238, 144)); // Light green
                        break;
                    case "Internal":
                        c.setBackground(new Color(173, 216, 230)); // Light blue
                        break;
                    case "Restricted":
                        c.setBackground(new Color(255, 218, 185)); // Light orange
                        break;
                    case "Private":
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
    private class DatasetDialog extends JDialog {
        private Dataset dataset;
        private DatasetsPanel parentPanel;
        private DatasetDAO datasetDAO;
        
        private JTextField nameField, dataTypeField, fileSizeField, fileFormatField, createdDateField;
        private JTextArea descriptionArea;
        private JComboBox<String> accessLevelComboBox;
        private JSpinner projectIdSpinner;
        private JButton saveButton, cancelButton;
        
        public DatasetDialog(Frame owner, Dataset dataset, DatasetsPanel parentPanel) {
            super(owner, dataset == null ? "Add New Dataset" : "Edit Dataset", true);
            this.dataset = dataset;
            this.parentPanel = parentPanel;
            this.datasetDAO = new DatasetDAO();
            initializeUI();
            if (dataset != null) {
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
            
            // Name
            gbc.gridx = 0; gbc.gridy = 0;
            contentPanel.add(new JLabel("Name:"), gbc);
            gbc.gridx = 1;
            nameField = new JTextField(25);
            contentPanel.add(nameField, gbc);
            
            // Description
            gbc.gridx = 0; gbc.gridy = 1;
            contentPanel.add(new JLabel("Description:"), gbc);
            gbc.gridx = 1;
            descriptionArea = new JTextArea(3, 20);
            descriptionArea.setLineWrap(true);
            descriptionArea.setWrapStyleWord(true);
            JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
            contentPanel.add(descriptionScroll, gbc);
            
            // Data Type
            gbc.gridx = 0; gbc.gridy = 2;
            contentPanel.add(new JLabel("Data Type:"), gbc);
            gbc.gridx = 1;
            dataTypeField = new JTextField(25);
            contentPanel.add(dataTypeField, gbc);
            
            // File Size
            gbc.gridx = 0; gbc.gridy = 3;
            contentPanel.add(new JLabel("File Size (MB):"), gbc);
            gbc.gridx = 1;
            fileSizeField = new JTextField(25);
            fileSizeField.setText("0.0");
            contentPanel.add(fileSizeField, gbc);
            
            // File Format
            gbc.gridx = 0; gbc.gridy = 4;
            contentPanel.add(new JLabel("File Format:"), gbc);
            gbc.gridx = 1;
            fileFormatField = new JTextField(25);
            contentPanel.add(fileFormatField, gbc);
            
            // Access Level
            gbc.gridx = 0; gbc.gridy = 5;
            contentPanel.add(new JLabel("Access Level:"), gbc);
            gbc.gridx = 1;
            accessLevelComboBox = new JComboBox<>(new String[]{"Public", "Internal", "Restricted", "Private"});
            contentPanel.add(accessLevelComboBox, gbc);
            
            // Created Date
            gbc.gridx = 0; gbc.gridy = 6;
            contentPanel.add(new JLabel("Created Date (YYYY-MM-DD):"), gbc);
            gbc.gridx = 1;
            createdDateField = new JTextField(25);
            createdDateField.setText("2024-01-01");
            contentPanel.add(createdDateField, gbc);
            
            // Project ID
            gbc.gridx = 0; gbc.gridy = 7;
            contentPanel.add(new JLabel("Project ID:"), gbc);
            gbc.gridx = 1;
            projectIdSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
            contentPanel.add(projectIdSpinner, gbc);
            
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
                    saveDataset();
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
            nameField.setText(dataset.getName());
            descriptionArea.setText(dataset.getDescription() != null ? dataset.getDescription() : "");
            dataTypeField.setText(dataset.getDataType());
            fileSizeField.setText(String.valueOf(dataset.getFileSize()));
            fileFormatField.setText(dataset.getFileFormat());
            accessLevelComboBox.setSelectedItem(dataset.getAccessLevel());
            createdDateField.setText(dataset.getCreatedDate());
            projectIdSpinner.setValue(dataset.getProjectId());
        }
        
        private void saveDataset() {
            if (!validateInput()) {
                return;
            }
            
            String name = nameField.getText().trim();
            String description = descriptionArea.getText().trim();
            String dataType = dataTypeField.getText().trim();
            double fileSize;
            try {
                fileSize = Double.parseDouble(fileSizeField.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid file size.");
                return;
            }
            String fileFormat = fileFormatField.getText().trim();
            String accessLevel = (String) accessLevelComboBox.getSelectedItem();
            String createdDate = createdDateField.getText().trim();
            int projectId = (Integer) projectIdSpinner.getValue();
            
            boolean success;
            if (dataset == null) {
                // Add new dataset
                Dataset newDataset = new Dataset();
                newDataset.setName(name);
                newDataset.setDescription(description);
                newDataset.setDataType(dataType);
                newDataset.setFileSize(fileSize);
                newDataset.setFileFormat(fileFormat);
                newDataset.setAccessLevel(accessLevel);
                newDataset.setCreatedDate(createdDate);
                newDataset.setProjectId(projectId);
                newDataset.setCreatedBy(1); // Default user ID
                
                success = datasetDAO.createDataset(newDataset);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Dataset created successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Error creating dataset. Please try again.");
                    return;
                }
            } else {
                // Update existing dataset
                dataset.setName(name);
                dataset.setDescription(description);
                dataset.setDataType(dataType);
                dataset.setFileSize(fileSize);
                dataset.setFileFormat(fileFormat);
                dataset.setAccessLevel(accessLevel);
                dataset.setCreatedDate(createdDate);
                dataset.setProjectId(projectId);
                
                success = datasetDAO.updateDataset(dataset);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Dataset updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Error updating dataset. Please try again.");
                    return;
                }
            }
            
            parentPanel.refreshTable();
            dispose();
        }
        
        private boolean validateInput() {
            if (nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a dataset name.");
                return false;
            }
            
            if (dataTypeField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a data type.");
                return false;
            }
            
            // Validate file size
            try {
                double fileSize = Double.parseDouble(fileSizeField.getText().trim());
                if (fileSize < 0) {
                    JOptionPane.showMessageDialog(this, "File size cannot be negative.");
                    return false;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid file size.");
                return false;
            }
            
            // Validate date format
            String createdDate = createdDateField.getText().trim();
            if (!createdDate.isEmpty() && !createdDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(this, "Created date must be in YYYY-MM-DD format or empty.");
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
        JFrame frame = new JFrame("Research Platform - Dataset Management");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
        frame.setLocationRelativeTo(null);
        
        DatasetsPanel datasetsPanel = new DatasetsPanel();
        frame.add(datasetsPanel);
        
        frame.setVisible(true);
    }
}

// Dataset Model Class
class Dataset {
    private int id;
    private String name;
    private String description;
    private String dataType;
    private double fileSize;
    private String fileFormat;
    private String accessLevel;
    private String createdDate;
    private int projectId;
    private int createdBy;
    private String createdAt;

    // Constructors
    public Dataset() {}

    public Dataset(int id, String name, String description, String dataType, double fileSize, 
                  String fileFormat, String accessLevel, String createdDate, int projectId, int createdBy) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.dataType = dataType;
        this.fileSize = fileSize;
        this.fileFormat = fileFormat;
        this.accessLevel = accessLevel;
        this.createdDate = createdDate;
        this.projectId = projectId;
        this.createdBy = createdBy;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }
    public double getFileSize() { return fileSize; }
    public void setFileSize(double fileSize) { this.fileSize = fileSize; }
    public String getFileFormat() { return fileFormat; }
    public void setFileFormat(String fileFormat) { this.fileFormat = fileFormat; }
    public String getAccessLevel() { return accessLevel; }
    public void setAccessLevel(String accessLevel) { this.accessLevel = accessLevel; }
    public String getCreatedDate() { return createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}

// REAL Database DAO Implementation
class DatasetDAO {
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

    public List<Dataset> getAllDatasets() {
        List<Dataset> datasets = new ArrayList<>();
        String sql = "SELECT * FROM datasets";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Dataset dataset = extractDatasetFromResultSet(rs);
                datasets.add(dataset);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return datasets;
    }
    
    public Dataset getDatasetById(int id) {
        String sql = "SELECT * FROM datasets WHERE id = ?";
        Dataset dataset = null;
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                dataset = extractDatasetFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dataset;
    }
    
    public boolean createDataset(Dataset dataset) {
        String sql = "INSERT INTO datasets (name, description, data_type, file_size, file_format, " +
                    "access_level, created_date, project_id, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, dataset.getName());
            pstmt.setString(2, dataset.getDescription());
            pstmt.setString(3, dataset.getDataType());
            pstmt.setDouble(4, dataset.getFileSize());
            pstmt.setString(5, dataset.getFileFormat());
            pstmt.setString(6, dataset.getAccessLevel());
            pstmt.setString(7, dataset.getCreatedDate());
            pstmt.setInt(8, dataset.getProjectId());
            pstmt.setInt(9, dataset.getCreatedBy());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        dataset.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean updateDataset(Dataset dataset) {
        String sql = "UPDATE datasets SET name = ?, description = ?, data_type = ?, file_size = ?, " +
                    "file_format = ?, access_level = ?, created_date = ?, project_id = ?, created_by = ? " +
                    "WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, dataset.getName());
            pstmt.setString(2, dataset.getDescription());
            pstmt.setString(3, dataset.getDataType());
            pstmt.setDouble(4, dataset.getFileSize());
            pstmt.setString(5, dataset.getFileFormat());
            pstmt.setString(6, dataset.getAccessLevel());
            pstmt.setString(7, dataset.getCreatedDate());
            pstmt.setInt(8, dataset.getProjectId());
            pstmt.setInt(9, dataset.getCreatedBy());
            pstmt.setInt(10, dataset.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean deleteDataset(int id) {
        String sql = "DELETE FROM datasets WHERE id = ?";
        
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
    
    public List<Dataset> searchDatasetsByName(String searchTerm) {
        List<Dataset> datasets = new ArrayList<>();
        String sql = "SELECT * FROM datasets WHERE name LIKE ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + searchTerm + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Dataset dataset = extractDatasetFromResultSet(rs);
                datasets.add(dataset);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return datasets;
    }
    
    public List<Dataset> getDatasetsByAccessLevel(String accessLevel) {
        List<Dataset> datasets = new ArrayList<>();
        String sql = "SELECT * FROM datasets WHERE access_level = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, accessLevel);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Dataset dataset = extractDatasetFromResultSet(rs);
                datasets.add(dataset);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return datasets;
    }
    
    private Dataset extractDatasetFromResultSet(ResultSet rs) throws SQLException {
        Dataset dataset = new Dataset();
        dataset.setId(rs.getInt("id"));
        dataset.setName(rs.getString("name"));
        dataset.setDescription(rs.getString("description"));
        dataset.setDataType(rs.getString("data_type"));
        dataset.setFileSize(rs.getDouble("file_size"));
        dataset.setFileFormat(rs.getString("file_format"));
        dataset.setAccessLevel(rs.getString("access_level"));
        dataset.setCreatedDate(rs.getString("created_date"));
        dataset.setProjectId(rs.getInt("project_id"));
        dataset.setCreatedBy(rs.getInt("created_by"));
        dataset.setCreatedAt(rs.getTimestamp("created_at") != null ? 
                           rs.getTimestamp("created_at").toString() : null);
        return dataset;
    }
}