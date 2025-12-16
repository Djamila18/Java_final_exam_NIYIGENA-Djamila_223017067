package Com.researchplatform.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;

import Com.researchplatform.dao.DatabaseConnection;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JCheckBox showPasswordCheckBox;
    private JLabel statusLabel;
    private JProgressBar progressBar;

    public LoginFrame() {
        initializeUI();
        addEventListeners();
    }

    private void initializeUI() {
        try {
            setTitle("Research Platform - Login");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setSize(520, 680);
            setLocationRelativeTo(null);
            setResizable(false);

            JPanel mainPanel = new JPanel();
            mainPanel.setLayout(new BorderLayout());
            mainPanel.setBackground(Color.WHITE);
            mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

            // Header
            JPanel headerPanel = createHeaderPanel();
            
            // Form Panel
            JPanel formPanel = createFormPanel();
            
            // Footer
            JPanel footerPanel = createFooterPanel();

            mainPanel.add(headerPanel, BorderLayout.NORTH);
            mainPanel.add(formPanel, BorderLayout.CENTER);
            mainPanel.add(footerPanel, BorderLayout.SOUTH);

            add(mainPanel);
            setupPlaceholderBehavior();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error initializing UI: " + e.getMessage(), 
                "Initialization Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        JLabel iconLabel = new JLabel("🔬", JLabel.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 70));
        iconLabel.setForeground(new Color(41, 128, 185));

        JLabel titleLabel = new JLabel("Research Platform", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(41, 128, 185));

        JLabel subtitleLabel = new JLabel("Management System", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(127, 140, 141));

        headerPanel.add(iconLabel, BorderLayout.NORTH);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        return headerPanel;
    }
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = 2;

        // Username/Email Label
        JLabel userLabel = new JLabel("Username or Email:");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(new Color(44, 62, 80));
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(userLabel, gbc);

        // Username Field
        usernameField = new JTextField("Enter your username or email");
        usernameField.setForeground(Color.GRAY);
        usernameField.setPreferredSize(new Dimension(340, 44));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        gbc.gridy = 1;
        formPanel.add(usernameField, gbc);

        // Password Label
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setForeground(new Color(44, 62, 80));
        gbc.gridy = 2;
        formPanel.add(passLabel, gbc);

        // Password Field
        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(340, 44));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        gbc.gridy = 3;
        formPanel.add(passwordField, gbc);

        // Show Password Checkbox
        showPasswordCheckBox = new JCheckBox("Show Password");
        showPasswordCheckBox.setBackground(Color.WHITE);
        showPasswordCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridy = 4;
        formPanel.add(showPasswordCheckBox, gbc);

        // Status Label
        statusLabel = new JLabel(" ", JLabel.CENTER);
        statusLabel.setForeground(new Color(231, 76, 60));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridy = 5;
        formPanel.add(statusLabel, gbc);

        // Progress Bar
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        gbc.gridy = 6;
        formPanel.add(progressBar, gbc);

        // Login Button
        loginButton = new JButton("Sign In");
        loginButton.setBackground(new Color(41, 128, 185));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 7;
        formPanel.add(loginButton, gbc);
        
        return formPanel;
    }
    
    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JLabel noAccountLabel = new JLabel("Don't have an account? ");
        registerButton = new JButton("Register Now");
        registerButton.setForeground(new Color(52, 152, 219));
        registerButton.setContentAreaFilled(false);
        registerButton.setBorderPainted(false);
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        footerPanel.add(noAccountLabel);
        footerPanel.add(registerButton);
        
        return footerPanel;
    }
    
    private void setupPlaceholderBehavior() {
        usernameField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (usernameField.getText().equals("Enter your username or email")) {
                    usernameField.setText("");
                    usernameField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (usernameField.getText().isEmpty()) {
                    usernameField.setText("Enter your username or email");
                    usernameField.setForeground(Color.GRAY);
                }
            }
        });

        showPasswordCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (showPasswordCheckBox.isSelected()) {
                    passwordField.setEchoChar((char) 0);
                } else {
                    passwordField.setEchoChar('•');
                }
            }
        });
    }

    private void addEventListeners() {
        try {
            // Login action listener
            ActionListener loginListener = new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    performLogin();
                }
            };

            loginButton.addActionListener(loginListener);
            usernameField.addActionListener(loginListener);
            passwordField.addActionListener(loginListener);

            // Register button listener
            registerButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    openRegistration();
                }
            });
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error setting up event listeners: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performLogin() {
        try {
            final String input = usernameField.getText().trim();
            final String password = new String(passwordField.getPassword());

            // Validation
            if (input.isEmpty() || input.equals("Enter your username or email")) {
                statusLabel.setText("Please enter username or email");
                return;
            }
            if (password.isEmpty()) {
                statusLabel.setText("Please enter password");
                return;
            }

            statusLabel.setText("Authenticating...");
            progressBar.setVisible(true);
            loginButton.setEnabled(false);

            // Use SwingWorker for background task
            SwingWorker<Researcher, Void> worker = new SwingWorker<Researcher, Void>() {
                @Override
                protected Researcher doInBackground() throws Exception {
                    Thread.sleep(1000);
                    return authenticateUser(input, password);
                }

                @Override
                protected void done() {
                    try {
                        Researcher researcher = get();
                        progressBar.setVisible(false);
                        loginButton.setEnabled(true);

                        if (researcher != null) {
                            statusLabel.setForeground(new Color(46, 204, 113));
                            statusLabel.setText("Login successful!");
                            
                            // Open main application window with the authenticated researcher
                            openDashboard(researcher);
                            
                        } else {
                            statusLabel.setForeground(new Color(231, 76, 60));
                            statusLabel.setText("Invalid username or password");
                        }
                    } catch (Exception e) {
                        progressBar.setVisible(false);
                        loginButton.setEnabled(true);
                        statusLabel.setText("Login error occurred");
                        JOptionPane.showMessageDialog(LoginFrame.this,
                            "Error during login: " + e.getMessage(),
                            "Login Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error during login process: " + e.getMessage(),
                "Login Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openDashboard(Researcher researcher) {
        try {
            // Create dashboard with the authenticated researcher
            DashboardFrame dashboard = new DashboardFrame(researcher);
            dashboard.setVisible(true);
            this.dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error opening dashboard: " + e.getMessage(),
                "Navigation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Researcher authenticateUser(String input, String password) {
        java.sql.Connection conn = null;
        java.sql.PreparedStatement stmt = null;
        java.sql.ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM researchers WHERE (username = ? OR email = ?) AND password = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, input);
            stmt.setString(2, input);
            stmt.setString(3, password);
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                // Create and return Researcher object with all fields
                Researcher researcher = new Researcher();
                researcher.setId(rs.getInt("id"));
                researcher.setFullName(rs.getString("full_name"));
                researcher.setFirstName(rs.getString("first_name"));
                researcher.setLastName(rs.getString("last_name"));
                researcher.setUsername(rs.getString("username"));
                researcher.setEmail(rs.getString("email"));
                researcher.setDepartment(rs.getString("department"));
                researcher.setRole(rs.getString("role"));
                researcher.setCreatedAt(rs.getTimestamp("created_at") != null ? 
                                      rs.getTimestamp("created_at").toString() : null);
                return researcher;
            }
            return null;
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void openRegistration() {
        try {
            new RegisterFrame().setVisible(true);
            this.dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error opening registration: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void testDatabaseConnection() {
        try {
            System.out.println("Testing database connection...");
            
            // Test MySQL connection
            java.sql.Connection conn = DatabaseConnection.getConnection();
            if (conn != null) {
                System.out.println("✅ MySQL Database connected successfully!");
                
                // Test if researchers table exists
                java.sql.Statement stmt = conn.createStatement();
                java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM researchers");
                if (rs.next()) {
                    int count = rs.getInt("count");
                    System.out.println("✅ Researchers table exists with " + count + " records");
                }
                
                // Test with your credentials
                String testUsername = "a";
                String testPassword = "123456";
                String sql = "SELECT * FROM researchers WHERE username = ? AND password = ?";
                java.sql.PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, testUsername);
                pstmt.setString(2, testPassword);
                java.sql.ResultSet result = pstmt.executeQuery();
                
                if (result.next()) {
                    System.out.println("✅ Login test successful for user: " + testUsername);
                } else {
                    System.out.println("❌ Login test failed for user: " + testUsername);
                }
                
                conn.close();
            } else {
                System.out.println("❌ Database connection failed!");
            }
        } catch (Exception e) {
            System.out.println("❌ Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
            
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new LoginFrame().setVisible(true);
                }
            });
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error starting application: " + ex.getMessage(),
                "Startup Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}