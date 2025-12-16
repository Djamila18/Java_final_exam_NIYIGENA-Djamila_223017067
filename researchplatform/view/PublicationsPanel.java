package Com.researchplatform.view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;

public class PublicationsPanel extends JPanel {
    private JTable publicationsTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, refreshButton, viewButton;
    private JComboBox<String> statusFilter;
    private PublicationDAO publicationDAO;

    public PublicationsPanel() {
        this.publicationDAO = new PublicationDAO();
        initializeUI();
        loadPublications();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top panel with buttons and search
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonPanel.setBackground(Color.WHITE);
        
        addButton = createStyledButton("Add Publication", new Color(46, 204, 113));
        editButton = createStyledButton("Edit Publication", new Color(52, 152, 219));
        deleteButton = createStyledButton("Delete Publication", new Color(231, 76, 60));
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
        
        statusFilter = new JComboBox<>(new String[]{"All Status", "Draft", "Submitted", "Under Review", "Accepted", "Published"});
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
        String[] columns = {"ID", "Title", "Authors", "Journal", "Publication Date", "Status", "DOI"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        publicationsTable = new JTable(tableModel);
        publicationsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        publicationsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        publicationsTable.setRowHeight(25);
        publicationsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Set column widths
        publicationsTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        publicationsTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Title
        publicationsTable.getColumnModel().getColumn(2).setPreferredWidth(150); // Authors
        publicationsTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Journal
        publicationsTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Date
        publicationsTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // Status
        publicationsTable.getColumnModel().getColumn(6).setPreferredWidth(150); // DOI
        
        // Add renderer for status column
        publicationsTable.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
        
        JScrollPane scrollPane = new JScrollPane(publicationsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Research Publications"));
        
        // Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        // Add event listeners
        addButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showPublicationDialog(null);
            }
        });
        
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                editPublication();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                deletePublication();
            }
        });
        
        viewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                viewPublicationDetails();
            }
        });
        
        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadPublications();
            }
        });
        
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                searchPublications();
            }
        });
        
        // Add double-click listener to table
        publicationsTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewPublicationDetails();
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

    private void loadPublications() {
        tableModel.setRowCount(0);
        List<Publication> publications = publicationDAO.getAllPublications();
        
        for (Publication publication : publications) {
            Object[] row = {
                publication.getId(),
                publication.getTitle(),
                publication.getAuthors(),
                publication.getJournal(),
                publication.getPublicationDate(),
                publication.getStatus(),
                publication.getDoi()
            };
            tableModel.addRow(row);
        }
        
        if (publications.isEmpty()) {
            showInfo("No publications found. Click 'Add Publication' to create your first publication.");
        }
    }

    private void showPublicationDialog(Publication publication) {
        PublicationDialog dialog = new PublicationDialog(
            (Frame) SwingUtilities.getWindowAncestor(this), 
            publication, 
            this
        );
        dialog.setVisible(true);
    }

    private void editPublication() {
        int selectedRow = publicationsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a publication to edit.");
            return;
        }
        
        int publicationId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Publication publication = publicationDAO.getPublicationById(publicationId);
        if (publication != null) {
            showPublicationDialog(publication);
        } else {
            showError("Error loading publication details.");
        }
    }

    private void deletePublication() {
        int selectedRow = publicationsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a publication to delete.");
            return;
        }
        
        int publicationId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String publicationTitle = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete publication: " + publicationTitle + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = publicationDAO.deletePublication(publicationId);
            if (success) {
                loadPublications();
                showSuccess("Publication deleted successfully.");
            } else {
                showError("Error deleting publication. Please try again.");
            }
        }
    }

    private void viewPublicationDetails() {
        int selectedRow = publicationsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a publication to view details.");
            return;
        }
        
        int publicationId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Publication publication = publicationDAO.getPublicationById(publicationId);
        if (publication != null) {
            showPublicationDetailsDialog(publication);
        } else {
            showError("Error loading publication details.");
        }
    }

    private void searchPublications() {
        String searchTerm = searchField.getText().trim();
        String statusFilterValue = (String) statusFilter.getSelectedItem();
        
        tableModel.setRowCount(0);
        List<Publication> publications;
        
        if (!searchTerm.isEmpty() && !"All Status".equals(statusFilterValue)) {
            // Search by title/authors/journal and filter by status
            publications = publicationDAO.searchPublications(searchTerm);
            // Filter by status in code
            java.util.Iterator<Publication> iterator = publications.iterator();
            while (iterator.hasNext()) {
                Publication publication = iterator.next();
                if (!publication.getStatus().equals(statusFilterValue)) {
                    iterator.remove();
                }
            }
        } else if (!searchTerm.isEmpty()) {
            // Search by title/authors/journal only
            publications = publicationDAO.searchPublications(searchTerm);
        } else if (!"All Status".equals(statusFilterValue)) {
            // Filter by status only
            publications = publicationDAO.getPublicationsByStatus(statusFilterValue);
        } else {
            // Show all publications
            publications = publicationDAO.getAllPublications();
        }
        
        for (Publication publication : publications) {
            Object[] row = {
                publication.getId(),
                publication.getTitle(),
                publication.getAuthors(),
                publication.getJournal(),
                publication.getPublicationDate(),
                publication.getStatus(),
                publication.getDoi()
            };
            tableModel.addRow(row);
        }
        
        if (publications.isEmpty()) {
            showInfo("No publications found matching your search criteria.");
        }
    }

    private void showPublicationDetailsDialog(Publication publication) {
        final JDialog detailsDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Publication Details", true);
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
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        
        StringBuilder details = new StringBuilder();
        details.append("PUBLICATION DETAILS\n");
        details.append("===================\n\n");
        details.append("ID: ").append(publication.getId()).append("\n");
        details.append("Title: ").append(publication.getTitle()).append("\n");
        details.append("Authors: ").append(publication.getAuthors()).append("\n");
        details.append("Journal: ").append(publication.getJournal() != null ? publication.getJournal() : "Not specified").append("\n");
        details.append("Publication Date: ").append(publication.getPublicationDate() != null ? publication.getPublicationDate() : "Not specified").append("\n");
        details.append("Volume: ").append(publication.getVolume() != null ? publication.getVolume() : "Not specified").append("\n");
        details.append("Issue: ").append(publication.getIssue() != null ? publication.getIssue() : "Not specified").append("\n");
        details.append("Pages: ").append(publication.getPages() != null ? publication.getPages() : "Not specified").append("\n");
        details.append("DOI: ").append(publication.getDoi() != null ? publication.getDoi() : "Not specified").append("\n");
        details.append("Status: ").append(publication.getStatus()).append("\n");
        details.append("Project ID: ").append(publication.getProjectId() != 0 ? publication.getProjectId() : "Not assigned").append("\n");
        details.append("\nAbstract:\n");
        details.append(publication.getAbstractText() != null ? publication.getAbstractText() : "No abstract available");
        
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
        loadPublications();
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
                    case "Published":
                        c.setBackground(new Color(144, 238, 144)); // Light green
                        break;
                    case "Accepted":
                        c.setBackground(new Color(173, 216, 230)); // Light blue
                        break;
                    case "Under Review":
                        c.setBackground(new Color(255, 255, 224)); // Light yellow
                        break;
                    case "Submitted":
                        c.setBackground(new Color(255, 218, 185)); // Light orange
                        break;
                    case "Draft":
                        c.setBackground(new Color(221, 160, 221)); // Light purple
                        break;
                    default:
                        c.setBackground(Color.WHITE);
                }
                c.setForeground(Color.BLACK);
            }
            
            return c;
        }
    }

    // Inner Dialog Class for Add/Edit Publication
    private class PublicationDialog extends JDialog {
        private Publication publication;
        private PublicationsPanel parentPanel;
        private PublicationDAO publicationDAO;
        
        private JTextField titleField, authorsField, journalField, dateField;
        private JTextField volumeField, issueField, pagesField, doiField, projectIdField;
        private JTextArea abstractArea;
        private JComboBox<String> statusComboBox;
        private JButton saveButton, cancelButton;
        
        public PublicationDialog(Frame owner, Publication publication, PublicationsPanel parentPanel) {
            super(owner, publication == null ? "Add New Publication" : "Edit Publication", true);
            this.publication = publication;
            this.parentPanel = parentPanel;
            this.publicationDAO = new PublicationDAO();
            initializeUI();
            if (publication != null) {
                populateFields();
            }
        }
        
        private void initializeUI() {
            setLayout(new BorderLayout(10, 10));
            setSize(600, 700);
            setLocationRelativeTo(getOwner());
            
            // Main content panel with scroll pane
            JPanel contentPanel = new JPanel(new GridBagLayout());
            contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            
            int row = 0;
            
            // Title
            gbc.gridx = 0; gbc.gridy = row;
            contentPanel.add(new JLabel("Title*:"), gbc);
            gbc.gridx = 1;
            titleField = new JTextField(30);
            contentPanel.add(titleField, gbc);
            
            // Authors
            gbc.gridx = 0; gbc.gridy = ++row;
            contentPanel.add(new JLabel("Authors*:"), gbc);
            gbc.gridx = 1;
            authorsField = new JTextField(30);
            contentPanel.add(authorsField, gbc);
            
            // Journal
            gbc.gridx = 0; gbc.gridy = ++row;
            contentPanel.add(new JLabel("Journal:"), gbc);
            gbc.gridx = 1;
            journalField = new JTextField(30);
            contentPanel.add(journalField, gbc);
            
            // Publication Date
            gbc.gridx = 0; gbc.gridy = ++row;
            contentPanel.add(new JLabel("Publication Date:"), gbc);
            gbc.gridx = 1;
            dateField = new JTextField(30);
            dateField.setToolTipText("Format: YYYY-MM-DD or Month Year");
            contentPanel.add(dateField, gbc);
            
            // Volume, Issue, Pages in one row
            JPanel detailsPanel = new JPanel(new GridLayout(1, 3, 10, 5));
            detailsPanel.add(new JLabel("Volume:"));
            volumeField = new JTextField();
            detailsPanel.add(volumeField);
            
            detailsPanel.add(new JLabel("Issue:"));
            issueField = new JTextField();
            detailsPanel.add(issueField);
            
            detailsPanel.add(new JLabel("Pages:"));
            pagesField = new JTextField();
            detailsPanel.add(pagesField);
            
            gbc.gridx = 0; gbc.gridy = ++row;
            gbc.gridwidth = 2;
            contentPanel.add(detailsPanel, gbc);
            gbc.gridwidth = 1;
            
            // DOI
            gbc.gridx = 0; gbc.gridy = ++row;
            contentPanel.add(new JLabel("DOI:"), gbc);
            gbc.gridx = 1;
            doiField = new JTextField(30);
            contentPanel.add(doiField, gbc);
            
            // Project ID
            gbc.gridx = 0; gbc.gridy = ++row;
            contentPanel.add(new JLabel("Project ID:"), gbc);
            gbc.gridx = 1;
            projectIdField = new JTextField(30);
            projectIdField.setToolTipText("Optional - Associate with a project");
            contentPanel.add(projectIdField, gbc);
            
            // Status
            gbc.gridx = 0; gbc.gridy = ++row;
            contentPanel.add(new JLabel("Status:"), gbc);
            gbc.gridx = 1;
            statusComboBox = new JComboBox<>(new String[]{"Draft", "Submitted", "Under Review", "Accepted", "Published"});
            contentPanel.add(statusComboBox, gbc);
            
            // Abstract
            gbc.gridx = 0; gbc.gridy = ++row;
            contentPanel.add(new JLabel("Abstract:"), gbc);
            gbc.gridx = 1;
            abstractArea = new JTextArea(8, 30);
            abstractArea.setLineWrap(true);
            abstractArea.setWrapStyleWord(true);
            JScrollPane abstractScroll = new JScrollPane(abstractArea);
            contentPanel.add(abstractScroll, gbc);
            
            // Buttons
            gbc.gridx = 0; gbc.gridy = ++row;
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
            
            JScrollPane mainScroll = new JScrollPane(contentPanel);
            add(mainScroll, BorderLayout.CENTER);
            
            // Event listeners
            saveButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    savePublication();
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
            titleField.setText(publication.getTitle());
            authorsField.setText(publication.getAuthors());
            journalField.setText(publication.getJournal() != null ? publication.getJournal() : "");
            dateField.setText(publication.getPublicationDate() != null ? publication.getPublicationDate() : "");
            volumeField.setText(publication.getVolume() != null ? publication.getVolume() : "");
            issueField.setText(publication.getIssue() != null ? publication.getIssue() : "");
            pagesField.setText(publication.getPages() != null ? publication.getPages() : "");
            doiField.setText(publication.getDoi() != null ? publication.getDoi() : "");
            projectIdField.setText(publication.getProjectId() != 0 ? String.valueOf(publication.getProjectId()) : "");
            statusComboBox.setSelectedItem(publication.getStatus());
            abstractArea.setText(publication.getAbstractText() != null ? publication.getAbstractText() : "");
        }
        
        private void savePublication() {
            if (!validateInput()) {
                return;
            }
            
            String title = titleField.getText().trim();
            String authors = authorsField.getText().trim();
            String journal = journalField.getText().trim();
            String publicationDate = dateField.getText().trim();
            String volume = volumeField.getText().trim();
            String issue = issueField.getText().trim();
            String pages = pagesField.getText().trim();
            String doi = doiField.getText().trim();
            String status = (String) statusComboBox.getSelectedItem();
            String abstractText = abstractArea.getText().trim();
            
            int projectId = 0;
            if (!projectIdField.getText().trim().isEmpty()) {
                try {
                    projectId = Integer.parseInt(projectIdField.getText().trim());
                } catch (NumberFormatException e) {
                    showError("Project ID must be a valid number.");
                    return;
                }
            }
            
            boolean success;
            if (publication == null) {
                // Add new publication
                Publication newPublication = new Publication();
                newPublication.setTitle(title);
                newPublication.setAuthors(authors);
                newPublication.setJournal(journal);
                newPublication.setPublicationDate(publicationDate);
                newPublication.setVolume(volume);
                newPublication.setIssue(issue);
                newPublication.setPages(pages);
                newPublication.setDoi(doi);
                newPublication.setStatus(status);
                newPublication.setAbstractText(abstractText);
                newPublication.setProjectId(projectId);
                newPublication.setCreatedBy(1); // In real app, get from logged in user
                
                success = publicationDAO.createPublication(newPublication);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Publication created successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Error creating publication.");
                    return;
                }
            } else {
                // Update existing publication
                publication.setTitle(title);
                publication.setAuthors(authors);
                publication.setJournal(journal);
                publication.setPublicationDate(publicationDate);
                publication.setVolume(volume);
                publication.setIssue(issue);
                publication.setPages(pages);
                publication.setDoi(doi);
                publication.setStatus(status);
                publication.setAbstractText(abstractText);
                publication.setProjectId(projectId);
                
                success = publicationDAO.updatePublication(publication);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Publication updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Error updating publication.");
                    return;
                }
            }
            
            parentPanel.refreshTable();
            dispose();
        }
        
        private boolean validateInput() {
            if (titleField.getText().trim().isEmpty()) {
                showError("Please enter publication title.");
                return false;
            }
            
            if (authorsField.getText().trim().isEmpty()) {
                showError("Please enter authors.");
                return false;
            }
            
            return true;
        }
        
        private void showError(String message) {
            JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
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
        JFrame frame = new JFrame("Research Platform - Publication Management");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
        frame.setLocationRelativeTo(null);
        
        PublicationsPanel publicationsPanel = new PublicationsPanel();
        frame.add(publicationsPanel);
        
        frame.setVisible(true);
    }
}

// Publication Model Class
class Publication {
    private int id;
    private String title;
    private String authors;
    private String journal;
    private String publicationDate;
    private String volume;
    private String issue;
    private String pages;
    private String doi;
    private String abstractText;
    private String status;
    private int projectId;
    private int createdBy;
    private String createdAt;

    // Constructors
    public Publication() {}

    public Publication(int id, String title, String authors, String journal, String publicationDate, 
                      String volume, String issue, String pages, String doi, String abstractText, 
                      String status, int projectId, int createdBy) {
        this.id = id;
        this.title = title;
        this.authors = authors;
        this.journal = journal;
        this.publicationDate = publicationDate;
        this.volume = volume;
        this.issue = issue;
        this.pages = pages;
        this.doi = doi;
        this.abstractText = abstractText;
        this.status = status;
        this.projectId = projectId;
        this.createdBy = createdBy;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthors() { return authors; }
    public void setAuthors(String authors) { this.authors = authors; }
    public String getJournal() { return journal; }
    public void setJournal(String journal) { this.journal = journal; }
    public String getPublicationDate() { return publicationDate; }
    public void setPublicationDate(String publicationDate) { this.publicationDate = publicationDate; }
    public String getVolume() { return volume; }
    public void setVolume(String volume) { this.volume = volume; }
    public String getIssue() { return issue; }
    public void setIssue(String issue) { this.issue = issue; }
    public String getPages() { return pages; }
    public void setPages(String pages) { this.pages = pages; }
    public String getDoi() { return doi; }
    public void setDoi(String doi) { this.doi = doi; }
    public String getAbstractText() { return abstractText; }
    public void setAbstractText(String abstractText) { this.abstractText = abstractText; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}

// Database DAO Implementation for Publications
class PublicationDAO {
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

    public List<Publication> getAllPublications() {
        List<Publication> publications = new ArrayList<>();
        String sql = "SELECT * FROM publications ORDER BY publication_date DESC, created_at DESC";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Publication publication = extractPublicationFromResultSet(rs);
                publications.add(publication);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return publications;
    }
    
    public Publication getPublicationById(int id) {
        String sql = "SELECT * FROM publications WHERE id = ?";
        Publication publication = null;
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                publication = extractPublicationFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return publication;
    }
    
    public boolean createPublication(Publication publication) {
        String sql = "INSERT INTO publications (title, authors, journal, publication_date, volume, issue, pages, doi, abstract, status, project_id, created_by) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, publication.getTitle());
            pstmt.setString(2, publication.getAuthors());
            pstmt.setString(3, publication.getJournal());
            pstmt.setString(4, publication.getPublicationDate());
            pstmt.setString(5, publication.getVolume());
            pstmt.setString(6, publication.getIssue());
            pstmt.setString(7, publication.getPages());
            pstmt.setString(8, publication.getDoi());
            pstmt.setString(9, publication.getAbstractText());
            pstmt.setString(10, publication.getStatus());
            pstmt.setInt(11, publication.getProjectId());
            pstmt.setInt(12, publication.getCreatedBy());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        publication.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean updatePublication(Publication publication) {
        String sql = "UPDATE publications SET title = ?, authors = ?, journal = ?, publication_date = ?, " +
                    "volume = ?, issue = ?, pages = ?, doi = ?, abstract = ?, status = ?, project_id = ? " +
                    "WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, publication.getTitle());
            pstmt.setString(2, publication.getAuthors());
            pstmt.setString(3, publication.getJournal());
            pstmt.setString(4, publication.getPublicationDate());
            pstmt.setString(5, publication.getVolume());
            pstmt.setString(6, publication.getIssue());
            pstmt.setString(7, publication.getPages());
            pstmt.setString(8, publication.getDoi());
            pstmt.setString(9, publication.getAbstractText());
            pstmt.setString(10, publication.getStatus());
            pstmt.setInt(11, publication.getProjectId());
            pstmt.setInt(12, publication.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean deletePublication(int id) {
        String sql = "DELETE FROM publications WHERE id = ?";
        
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
    
    public List<Publication> searchPublications(String searchTerm) {
        List<Publication> publications = new ArrayList<>();
        String sql = "SELECT * FROM publications WHERE title LIKE ? OR authors LIKE ? OR journal LIKE ? OR abstract LIKE ? " +
                    "ORDER BY publication_date DESC, created_at DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + searchTerm + "%");
            pstmt.setString(2, "%" + searchTerm + "%");
            pstmt.setString(3, "%" + searchTerm + "%");
            pstmt.setString(4, "%" + searchTerm + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Publication publication = extractPublicationFromResultSet(rs);
                publications.add(publication);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return publications;
    }
    
    public List<Publication> getPublicationsByStatus(String status) {
        List<Publication> publications = new ArrayList<>();
        String sql = "SELECT * FROM publications WHERE status = ? ORDER BY publication_date DESC, created_at DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Publication publication = extractPublicationFromResultSet(rs);
                publications.add(publication);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return publications;
    }
    
    private Publication extractPublicationFromResultSet(ResultSet rs) throws SQLException {
        Publication publication = new Publication();
        publication.setId(rs.getInt("id"));
        publication.setTitle(rs.getString("title"));
        publication.setAuthors(rs.getString("authors"));
        publication.setJournal(rs.getString("journal"));
        publication.setPublicationDate(rs.getString("publication_date"));
        publication.setVolume(rs.getString("volume"));
        publication.setIssue(rs.getString("issue"));
        publication.setPages(rs.getString("pages"));
        publication.setDoi(rs.getString("doi"));
        publication.setAbstractText(rs.getString("abstract"));
        publication.setStatus(rs.getString("status"));
        publication.setProjectId(rs.getInt("project_id"));
        publication.setCreatedBy(rs.getInt("created_by"));
        publication.setCreatedAt(rs.getTimestamp("created_at") != null ? 
                               rs.getTimestamp("created_at").toString() : null);
        return publication;
    }
}