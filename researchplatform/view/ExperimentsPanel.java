package Com.researchplatform.view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;

public class ExperimentsPanel extends JPanel {
    private JTable experimentsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, refreshButton, viewButton;
    private JComboBox<String> statusFilter;
    private ExperimentDAO experimentDAO;

    public ExperimentsPanel() {
        this.experimentDAO = new ExperimentDAO();
        initializeUI();
        loadExperiments();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top panel with buttons and search
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(Color.WHITE);
        
        addButton = createStyledButton("Add Experiment", new Color(46, 204, 113));
        editButton = createStyledButton("Edit Experiment", new Color(52, 152, 219));
        deleteButton = createStyledButton("Delete Experiment", new Color(231, 76, 60));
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
        
        statusFilter = new JComboBox<>(new String[]{"All Status", "Planned", "In Progress", "Completed", "Cancelled"});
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
        String[] columns = {"ID", "Title", "Objective", "Status", "Start Date", "End Date", "Project ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        experimentsTable = new JTable(tableModel);
        experimentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        experimentsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        experimentsTable.setRowHeight(25);
        experimentsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Add renderer for status column
        experimentsTable.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());
        
        JScrollPane scrollPane = new JScrollPane(experimentsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Research Experiments"));
        
        // Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // Add event listeners
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showExperimentDialog(null);
            }
        });
        
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                editExperiment();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deleteExperiment();
            }
        });
        
        viewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewExperimentDetails();
            }
        });
        
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadExperiments();
            }
        });
        
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchExperiments();
            }
        });
        
        // Add double-click listener to table
        experimentsTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewExperimentDetails();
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

    private void loadExperiments() {
        tableModel.setRowCount(0);
        List<Experiment> experiments = experimentDAO.getAllExperiments();
        
        for (Experiment experiment : experiments) {
            Object[] row = {
                experiment.getId(),
                experiment.getTitle(),
                getShortText(experiment.getObjective(), 50),
                experiment.getStatus(),
                experiment.getStartDate(),
                experiment.getEndDate(),
                experiment.getProjectId()
            };
            tableModel.addRow(row);
        }
        
        if (experiments.isEmpty()) {
            showInfo("No experiments found. Click 'Add Experiment' to create your first experiment.");
        }
    }

    private String getShortText(String text, int maxLength) {
        if (text == null || text.isEmpty()) return "No description";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength) + "...";
    }

    private void showExperimentDialog(Experiment experiment) {
        ExperimentDialog dialog = new ExperimentDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), 
            experiment, 
            this
        );
        dialog.setVisible(true);
    }

    private void editExperiment() {
        int selectedRow = experimentsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an experiment to edit.");
            return;
        }
        
        int experimentId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Experiment experiment = experimentDAO.getExperimentById(experimentId);
        if (experiment != null) {
            showExperimentDialog(experiment);
        } else {
            showError("Error loading experiment details.");
        }
    }

    private void deleteExperiment() {
        int selectedRow = experimentsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an experiment to delete.");
            return;
        }
        
        int experimentId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String experimentTitle = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete experiment: " + experimentTitle + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = experimentDAO.deleteExperiment(experimentId);
            if (success) {
                loadExperiments();
                showSuccess("Experiment deleted successfully.");
            } else {
                showError("Error deleting experiment. Please try again.");
            }
        }
    }

    private void viewExperimentDetails() {
        int selectedRow = experimentsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an experiment to view details.");
            return;
        }
        
        int experimentId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Experiment experiment = experimentDAO.getExperimentById(experimentId);
        if (experiment != null) {
            showExperimentDetailsDialog(experiment);
        } else {
            showError("Error loading experiment details.");
        }
    }

    private void searchExperiments() {
        String searchTerm = searchField.getText().trim();
        String statusFilterValue = (String) statusFilter.getSelectedItem();
        
        tableModel.setRowCount(0);
        List<Experiment> experiments;
        
        if (!searchTerm.isEmpty() && !"All Status".equals(statusFilterValue)) {
            // Search by title and filter by status
            experiments = experimentDAO.searchExperimentsByTitle(searchTerm);
            // Filter by status in code
            java.util.Iterator<Experiment> iterator = experiments.iterator();
            while (iterator.hasNext()) {
                Experiment experiment = iterator.next();
                if (!experiment.getStatus().equals(statusFilterValue)) {
                    iterator.remove();
                }
            }
        } else if (!searchTerm.isEmpty()) {
            // Search by title only
            experiments = experimentDAO.searchExperimentsByTitle(searchTerm);
        } else if (!"All Status".equals(statusFilterValue)) {
            // Filter by status only
            experiments = experimentDAO.getExperimentsByStatus(statusFilterValue);
        } else {
            // Show all experiments
            experiments = experimentDAO.getAllExperiments();
        }
        
        for (Experiment experiment : experiments) {
            Object[] row = {
                experiment.getId(),
                experiment.getTitle(),
                getShortText(experiment.getObjective(), 50),
                experiment.getStatus(),
                experiment.getStartDate(),
                experiment.getEndDate(),
                experiment.getProjectId()
            };
            tableModel.addRow(row);
        }
        
        if (experiments.isEmpty()) {
            showInfo("No experiments found matching your search criteria.");
        }
    }

    private void showExperimentDetailsDialog(Experiment experiment) {
        final JDialog detailsDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Experiment Details", true);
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
        details.append("EXPERIMENT DETAILS\n");
        details.append("==================\n\n");
        details.append("ID: ").append(experiment.getId()).append("\n");
        details.append("Title: ").append(experiment.getTitle()).append("\n");
        details.append("Objective: ").append(experiment.getObjective() != null ? experiment.getObjective() : "No objective").append("\n");
        details.append("Methodology: ").append(experiment.getMethodology() != null ? experiment.getMethodology() : "No methodology").append("\n");
        details.append("Procedure: ").append(experiment.getProcedureDetails() != null ? experiment.getProcedureDetails() : "No procedure details").append("\n");
        details.append("Results: ").append(experiment.getResults() != null ? experiment.getResults() : "No results").append("\n");
        details.append("Conclusion: ").append(experiment.getConclusion() != null ? experiment.getConclusion() : "No conclusion").append("\n");
        details.append("Status: ").append(experiment.getStatus()).append("\n");
        details.append("Start Date: ").append(experiment.getStartDate()).append("\n");
        details.append("End Date: ").append(experiment.getEndDate()).append("\n");
        details.append("Project ID: ").append(experiment.getProjectId()).append("\n");
        details.append("Created By: ").append(experiment.getCreatedBy()).append("\n");
        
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
        loadExperiments();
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
                    case "Completed":
                        c.setBackground(new Color(144, 238, 144)); // Light green
                        break;
                    case "In Progress":
                        c.setBackground(new Color(173, 216, 230)); // Light blue
                        break;
                    case "Planned":
                        c.setBackground(new Color(255, 218, 185)); // Light orange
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

    // Inner Dialog Class
    private class ExperimentDialog extends JDialog {
        private Experiment experiment;
        private ExperimentsPanel parentPanel;
        private ExperimentDAO experimentDAO;
        
        private JTextField titleField, startDateField, endDateField;
        private JTextArea objectiveArea, methodologyArea, procedureArea, resultsArea, conclusionArea;
        private JComboBox<String> statusComboBox;
        private JSpinner projectIdSpinner;
        private JButton saveButton, cancelButton;
        
        public ExperimentDialog(Frame owner, Experiment experiment, ExperimentsPanel parentPanel) {
            super(owner, experiment == null ? "Add New Experiment" : "Edit Experiment", true);
            this.experiment = experiment;
            this.parentPanel = parentPanel;
            this.experimentDAO = new ExperimentDAO();
            initializeUI();
            if (experiment != null) {
                populateFields();
            }
        }
        
        private void initializeUI() {
            setLayout(new BorderLayout(10, 10));
            setSize(700, 600);
            setLocationRelativeTo(getOwner());
            
            // Main content panel with scroll pane
            JPanel contentPanel = new JPanel(new GridBagLayout());
            contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            JScrollPane scrollPane = new JScrollPane(contentPanel);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            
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
            
            // Objective
            gbc.gridx = 0; gbc.gridy = 1;
            contentPanel.add(new JLabel("Objective:"), gbc);
            gbc.gridx = 1;
            objectiveArea = new JTextArea(3, 20);
            objectiveArea.setLineWrap(true);
            objectiveArea.setWrapStyleWord(true);
            JScrollPane objectiveScroll = new JScrollPane(objectiveArea);
            contentPanel.add(objectiveScroll, gbc);
            
            // Methodology
            gbc.gridx = 0; gbc.gridy = 2;
            contentPanel.add(new JLabel("Methodology:"), gbc);
            gbc.gridx = 1;
            methodologyArea = new JTextArea(3, 20);
            methodologyArea.setLineWrap(true);
            methodologyArea.setWrapStyleWord(true);
            JScrollPane methodologyScroll = new JScrollPane(methodologyArea);
            contentPanel.add(methodologyScroll, gbc);
            
            // Procedure Details
            gbc.gridx = 0; gbc.gridy = 3;
            contentPanel.add(new JLabel("Procedure Details:"), gbc);
            gbc.gridx = 1;
            procedureArea = new JTextArea(3, 20);
            procedureArea.setLineWrap(true);
            procedureArea.setWrapStyleWord(true);
            JScrollPane procedureScroll = new JScrollPane(procedureArea);
            contentPanel.add(procedureScroll, gbc);
            
            // Results
            gbc.gridx = 0; gbc.gridy = 4;
            contentPanel.add(new JLabel("Results:"), gbc);
            gbc.gridx = 1;
            resultsArea = new JTextArea(3, 20);
            resultsArea.setLineWrap(true);
            resultsArea.setWrapStyleWord(true);
            JScrollPane resultsScroll = new JScrollPane(resultsArea);
            contentPanel.add(resultsScroll, gbc);
            
            // Conclusion
            gbc.gridx = 0; gbc.gridy = 5;
            contentPanel.add(new JLabel("Conclusion:"), gbc);
            gbc.gridx = 1;
            conclusionArea = new JTextArea(3, 20);
            conclusionArea.setLineWrap(true);
            conclusionArea.setWrapStyleWord(true);
            JScrollPane conclusionScroll = new JScrollPane(conclusionArea);
            contentPanel.add(conclusionScroll, gbc);
            
            // Status
            gbc.gridx = 0; gbc.gridy = 6;
            contentPanel.add(new JLabel("Status:"), gbc);
            gbc.gridx = 1;
            statusComboBox = new JComboBox<>(new String[]{"Planned", "In Progress", "Completed", "Cancelled"});
            contentPanel.add(statusComboBox, gbc);
            
            // Start Date
            gbc.gridx = 0; gbc.gridy = 7;
            contentPanel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc);
            gbc.gridx = 1;
            startDateField = new JTextField(25);
            startDateField.setText("2024-01-01");
            contentPanel.add(startDateField, gbc);
            
            // End Date
            gbc.gridx = 0; gbc.gridy = 8;
            contentPanel.add(new JLabel("End Date (YYYY-MM-DD):"), gbc);
            gbc.gridx = 1;
            endDateField = new JTextField(25);
            endDateField.setText("2024-12-31");
            contentPanel.add(endDateField, gbc);
            
            // Project ID
            gbc.gridx = 0; gbc.gridy = 9;
            contentPanel.add(new JLabel("Project ID:"), gbc);
            gbc.gridx = 1;
            projectIdSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
            contentPanel.add(projectIdSpinner, gbc);
            
            // Buttons
            gbc.gridx = 0; gbc.gridy = 10;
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
            
            add(scrollPane, BorderLayout.CENTER);
            
            // Event listeners
            saveButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    saveExperiment();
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
            titleField.setText(experiment.getTitle());
            objectiveArea.setText(experiment.getObjective() != null ? experiment.getObjective() : "");
            methodologyArea.setText(experiment.getMethodology() != null ? experiment.getMethodology() : "");
            procedureArea.setText(experiment.getProcedureDetails() != null ? experiment.getProcedureDetails() : "");
            resultsArea.setText(experiment.getResults() != null ? experiment.getResults() : "");
            conclusionArea.setText(experiment.getConclusion() != null ? experiment.getConclusion() : "");
            statusComboBox.setSelectedItem(experiment.getStatus());
            startDateField.setText(experiment.getStartDate());
            endDateField.setText(experiment.getEndDate());
            projectIdSpinner.setValue(experiment.getProjectId());
        }
        
        private void saveExperiment() {
            if (!validateInput()) {
                return;
            }
            
            String title = titleField.getText().trim();
            String objective = objectiveArea.getText().trim();
            String methodology = methodologyArea.getText().trim();
            String procedureDetails = procedureArea.getText().trim();
            String results = resultsArea.getText().trim();
            String conclusion = conclusionArea.getText().trim();
            String status = (String) statusComboBox.getSelectedItem();
            String startDate = startDateField.getText().trim();
            String endDate = endDateField.getText().trim();
            int projectId = (Integer) projectIdSpinner.getValue();
            
            boolean success;
            if (experiment == null) {
                // Add new experiment
                Experiment newExperiment = new Experiment();
                newExperiment.setTitle(title);
                newExperiment.setObjective(objective);
                newExperiment.setMethodology(methodology);
                newExperiment.setProcedureDetails(procedureDetails);
                newExperiment.setResults(results);
                newExperiment.setConclusion(conclusion);
                newExperiment.setStatus(status);
                newExperiment.setStartDate(startDate);
                newExperiment.setEndDate(endDate);
                newExperiment.setProjectId(projectId);
                newExperiment.setCreatedBy(1); // Default user ID
                
                success = experimentDAO.createExperiment(newExperiment);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Experiment created successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Error creating experiment. Please try again.");
                    return;
                }
            } else {
                // Update existing experiment
                experiment.setTitle(title);
                experiment.setObjective(objective);
                experiment.setMethodology(methodology);
                experiment.setProcedureDetails(procedureDetails);
                experiment.setResults(results);
                experiment.setConclusion(conclusion);
                experiment.setStatus(status);
                experiment.setStartDate(startDate);
                experiment.setEndDate(endDate);
                experiment.setProjectId(projectId);
                
                success = experimentDAO.updateExperiment(experiment);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Experiment updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Error updating experiment. Please try again.");
                    return;
                }
            }
            
            parentPanel.refreshTable();
            dispose();
        }
        
        private boolean validateInput() {
            if (titleField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter an experiment title.");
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
        JFrame frame = new JFrame("Research Platform - Experiment Management");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
        frame.setLocationRelativeTo(null);
        
        ExperimentsPanel experimentsPanel = new ExperimentsPanel();
        frame.add(experimentsPanel);
        
        frame.setVisible(true);
    }
}

// Experiment Model Class
class Experiment {
    private int id;
    private String title;
    private String objective;
    private String methodology;
    private String procedureDetails;
    private String results;
    private String conclusion;
    private String status;
    private String startDate;
    private String endDate;
    private int projectId;
    private int createdBy;
    private String createdAt;

    // Constructors
    public Experiment() {}

    public Experiment(int id, String title, String objective, String methodology, String procedureDetails, 
                     String results, String conclusion, String status, String startDate, String endDate, 
                     int projectId, int createdBy) {
        this.id = id;
        this.title = title;
        this.objective = objective;
        this.methodology = methodology;
        this.procedureDetails = procedureDetails;
        this.results = results;
        this.conclusion = conclusion;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.projectId = projectId;
        this.createdBy = createdBy;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getObjective() { return objective; }
    public void setObjective(String objective) { this.objective = objective; }
    public String getMethodology() { return methodology; }
    public void setMethodology(String methodology) { this.methodology = methodology; }
    public String getProcedureDetails() { return procedureDetails; }
    public void setProcedureDetails(String procedureDetails) { this.procedureDetails = procedureDetails; }
    public String getResults() { return results; }
    public void setResults(String results) { this.results = results; }
    public String getConclusion() { return conclusion; }
    public void setConclusion(String conclusion) { this.conclusion = conclusion; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}

// REAL Database DAO Implementation for Experiments
class ExperimentDAO {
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

    public List<Experiment> getAllExperiments() {
        List<Experiment> experiments = new ArrayList<>();
        String sql = "SELECT * FROM experiments";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Experiment experiment = extractExperimentFromResultSet(rs);
                experiments.add(experiment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return experiments;
    }
    
    public Experiment getExperimentById(int id) {
        String sql = "SELECT * FROM experiments WHERE id = ?";
        Experiment experiment = null;
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                experiment = extractExperimentFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return experiment;
    }
    
    public boolean createExperiment(Experiment experiment) {
        String sql = "INSERT INTO experiments (title, objective, methodology, procedure_details, results, " +
                    "conclusion, status, start_date, end_date, project_id, created_by) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, experiment.getTitle());
            pstmt.setString(2, experiment.getObjective());
            pstmt.setString(3, experiment.getMethodology());
            pstmt.setString(4, experiment.getProcedureDetails());
            pstmt.setString(5, experiment.getResults());
            pstmt.setString(6, experiment.getConclusion());
            pstmt.setString(7, experiment.getStatus());
            pstmt.setString(8, experiment.getStartDate());
            pstmt.setString(9, experiment.getEndDate());
            pstmt.setInt(10, experiment.getProjectId());
            pstmt.setInt(11, experiment.getCreatedBy());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        experiment.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean updateExperiment(Experiment experiment) {
        String sql = "UPDATE experiments SET title = ?, objective = ?, methodology = ?, procedure_details = ?, " +
                    "results = ?, conclusion = ?, status = ?, start_date = ?, end_date = ?, project_id = ?, " +
                    "created_by = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, experiment.getTitle());
            pstmt.setString(2, experiment.getObjective());
            pstmt.setString(3, experiment.getMethodology());
            pstmt.setString(4, experiment.getProcedureDetails());
            pstmt.setString(5, experiment.getResults());
            pstmt.setString(6, experiment.getConclusion());
            pstmt.setString(7, experiment.getStatus());
            pstmt.setString(8, experiment.getStartDate());
            pstmt.setString(9, experiment.getEndDate());
            pstmt.setInt(10, experiment.getProjectId());
            pstmt.setInt(11, experiment.getCreatedBy());
            pstmt.setInt(12, experiment.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean deleteExperiment(int id) {
        String sql = "DELETE FROM experiments WHERE id = ?";
        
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
    
    public List<Experiment> searchExperimentsByTitle(String searchTerm) {
        List<Experiment> experiments = new ArrayList<>();
        String sql = "SELECT * FROM experiments WHERE title LIKE ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + searchTerm + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Experiment experiment = extractExperimentFromResultSet(rs);
                experiments.add(experiment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return experiments;
    }
    
    public List<Experiment> getExperimentsByStatus(String status) {
        List<Experiment> experiments = new ArrayList<>();
        String sql = "SELECT * FROM experiments WHERE status = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Experiment experiment = extractExperimentFromResultSet(rs);
                experiments.add(experiment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return experiments;
    }
    
    private Experiment extractExperimentFromResultSet(ResultSet rs) throws SQLException {
        Experiment experiment = new Experiment();
        experiment.setId(rs.getInt("id"));
        experiment.setTitle(rs.getString("title"));
        experiment.setObjective(rs.getString("objective"));
        experiment.setMethodology(rs.getString("methodology"));
        experiment.setProcedureDetails(rs.getString("procedure_details"));
        experiment.setResults(rs.getString("results"));
        experiment.setConclusion(rs.getString("conclusion"));
        experiment.setStatus(rs.getString("status"));
        experiment.setStartDate(rs.getString("start_date"));
        experiment.setEndDate(rs.getString("end_date"));
        experiment.setProjectId(rs.getInt("project_id"));
        experiment.setCreatedBy(rs.getInt("created_by"));
        experiment.setCreatedAt(rs.getTimestamp("created_at") != null ? 
                               rs.getTimestamp("created_at").toString() : null);
        return experiment;
    }
}