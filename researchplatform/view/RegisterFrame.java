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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class RegisterFrame extends JFrame {
    private JTextField fullNameField;
    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField departmentField;
    private JComboBox<String> roleComboBox;
    private JButton registerButton;
    private JButton backToLoginButton;
    private JCheckBox showPasswordCheckBox;
    private JCheckBox agreeTermsCheckBox;
    private JLabel statusLabel;
    private JProgressBar progressBar;
   
    public RegisterFrame() {
        initializeUI();
        addEventListeners();
    }
   
    private void initializeUI() {
        try {
            setTitle("Research Platform Management System - Register");
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setSize(600, 750);
            setLocationRelativeTo(null);
            setResizable(false);
           
            JPanel mainPanel = new JPanel();
            mainPanel.setLayout(new BorderLayout());
            mainPanel.setBackground(Color.WHITE);
            mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
           
            JPanel headerPanel = createHeaderPanel();
            JPanel formPanel = createFormPanel();
            JPanel footerPanel = createFooterPanel();
           
            mainPanel.add(headerPanel, BorderLayout.NORTH);
            mainPanel.add(new JScrollPane(formPanel), BorderLayout.CENTER);
            mainPanel.add(footerPanel, BorderLayout.SOUTH);
           
            add(mainPanel);
           
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error initializing registration UI: " + e.getMessage(),
                "Initialization Error", JOptionPane.ERROR_MESSAGE);
        }
    }
   
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
       
        JLabel iconLabel = new JLabel("🔬", JLabel.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        iconLabel.setForeground(new Color(41, 128, 185));
       
        JLabel titleLabel = new JLabel("Create Account", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(41, 128, 185));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
       
        JLabel subtitleLabel = new JLabel("Join our research community", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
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
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
       
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.gridwidth = 2;
       
        int row = 0;
       
        // Full Name
        gbc.gridy = row++;
        JLabel fullNameLabel = new JLabel("Full Name:");
        fullNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        fullNameLabel.setForeground(new Color(44, 62, 80));
        formPanel.add(fullNameLabel, gbc);
       
        gbc.gridy = row++;
        fullNameField = new JTextField();
        fullNameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        fullNameField.setPreferredSize(new Dimension(300, 40));
        fullNameField.setBorder(createFieldBorder());
        addPlaceholderBehavior(fullNameField, "Enter your full name");
        formPanel.add(fullNameField, gbc);
       
        // Username
        gbc.gridy = row++;
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        usernameLabel.setForeground(new Color(44, 62, 80));
        formPanel.add(usernameLabel, gbc);
       
        gbc.gridy = row++;
        usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setPreferredSize(new Dimension(300, 40));
        usernameField.setBorder(createFieldBorder());
        addPlaceholderBehavior(usernameField, "Choose a username");
        formPanel.add(usernameField, gbc);
       
        // Email
        gbc.gridy = row++;
        JLabel emailLabel = new JLabel("Email Address:");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emailLabel.setForeground(new Color(44, 62, 80));
        formPanel.add(emailLabel, gbc);
       
        gbc.gridy = row++;
        emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emailField.setPreferredSize(new Dimension(300, 40));
        emailField.setBorder(createFieldBorder());
        addPlaceholderBehavior(emailField, "Enter your email address");
        formPanel.add(emailField, gbc);
       
        // Department
        gbc.gridy = row++;
        JLabel departmentLabel = new JLabel("Department:");
        departmentLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        departmentLabel.setForeground(new Color(44, 62, 80));
        formPanel.add(departmentLabel, gbc);
       
        gbc.gridy = row++;
        departmentField = new JTextField();
        departmentField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        departmentField.setPreferredSize(new Dimension(300, 40));
        departmentField.setBorder(createFieldBorder());
        addPlaceholderBehavior(departmentField, "e.g., Computer Science, Biology");
        formPanel.add(departmentField, gbc);
       
        // Role
        gbc.gridy = row++;
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        roleLabel.setForeground(new Color(44, 62, 80));
        formPanel.add(roleLabel, gbc);
       
        gbc.gridy = row++;
        String[] roles = {"Select your role", "Researcher", "Professor", "Student", "Research Assistant", "Lab Technician"};
        roleComboBox = new JComboBox<>(roles);
        roleComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleComboBox.setPreferredSize(new Dimension(300, 40));
        roleComboBox.setBackground(Color.WHITE);
        formPanel.add(roleComboBox, gbc);
       
        // Password
        gbc.gridy = row++;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passwordLabel.setForeground(new Color(44, 62, 80));
        formPanel.add(passwordLabel, gbc);
       
        gbc.gridy = row++;
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setPreferredSize(new Dimension(300, 40));
        passwordField.setBorder(createFieldBorder());
        formPanel.add(passwordField, gbc);
       
        // Confirm Password
        gbc.gridy = row++;
        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        confirmPasswordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        confirmPasswordLabel.setForeground(new Color(44, 62, 80));
        formPanel.add(confirmPasswordLabel, gbc);
       
        gbc.gridy = row++;
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        confirmPasswordField.setPreferredSize(new Dimension(300, 40));
        confirmPasswordField.setBorder(createFieldBorder());
        formPanel.add(confirmPasswordField, gbc);
       
        // Show Password Checkbox
        gbc.gridy = row++;
        showPasswordCheckBox = new JCheckBox("Show Passwords");
        showPasswordCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPasswordCheckBox.setBackground(Color.WHITE);
        showPasswordCheckBox.setForeground(new Color(127, 140, 141));
        showPasswordCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                char echoChar = showPasswordCheckBox.isSelected() ? (char) 0 : '•';
                passwordField.setEchoChar(echoChar);
                confirmPasswordField.setEchoChar(echoChar);
            }
        });
        formPanel.add(showPasswordCheckBox, gbc);
       
        // Terms and Conditions
        gbc.gridy = row++;
        agreeTermsCheckBox = new JCheckBox("I agree to the Terms and Conditions and Privacy Policy");
        agreeTermsCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        agreeTermsCheckBox.setBackground(Color.WHITE);
        agreeTermsCheckBox.setForeground(new Color(127, 140, 141));
        formPanel.add(agreeTermsCheckBox, gbc);
       
        // Status Label
        gbc.gridy = row++;
        statusLabel = new JLabel(" ", JLabel.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(231, 76, 60));
        formPanel.add(statusLabel, gbc);
       
        // Progress Bar
        gbc.gridy = row++;
        progressBar = new JProgressBar();
        progressBar.setVisible(false);
        progressBar.setIndeterminate(true);
        formPanel.add(progressBar, gbc);
       
        // Register Button
        gbc.gridy = row++;
        registerButton = new JButton("Create Account");
        registerButton.setBackground(new Color(46, 204, 113));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        registerButton.setFocusPainted(false);
        registerButton.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        registerButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
       
        registerButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                registerButton.setBackground(new Color(46, 204, 113).darker());
            }
           
            @Override
            public void mouseExited(MouseEvent evt) {
                registerButton.setBackground(new Color(46, 204, 113));
            }
        });
       
        formPanel.add(registerButton, gbc);
       
        return formPanel;
    }
   
    private Border createFieldBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 212, 218), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        );
    }
   
    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel();
        footerPanel.setLayout(new BorderLayout());
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
       
        JLabel haveAccountLabel = new JLabel("Already have an account?", JLabel.CENTER);
        haveAccountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        haveAccountLabel.setForeground(new Color(127, 140, 141));
       
        backToLoginButton = new JButton("Sign In");
        backToLoginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backToLoginButton.setForeground(new Color(52, 152, 219));
        backToLoginButton.setBackground(Color.WHITE);
        backToLoginButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        backToLoginButton.setFocusPainted(false);
        backToLoginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
       
        backToLoginButton.setContentAreaFilled(false);
        backToLoginButton.setBorderPainted(false);
       
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(haveAccountLabel);
        buttonPanel.add(backToLoginButton);
       
        footerPanel.add(buttonPanel, BorderLayout.CENTER);
       
        return footerPanel;
    }
   
    private void addPlaceholderBehavior(final JTextField textField, final String placeholder) {
        textField.setText(placeholder);
        textField.setForeground(Color.GRAY);
       
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (textField.getText().equals(placeholder)) {
                    textField.setText("");
                    textField.setForeground(Color.BLACK);
                }
            }
           
            @Override
            public void focusLost(FocusEvent e) {
                if (textField.getText().isEmpty()) {
                    textField.setText(placeholder);
                    textField.setForeground(Color.GRAY);
                }
            }
        });
    }
   
    private void addEventListeners() {
        try {
            registerButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    performRegistration();
                }
            });
           
            backToLoginButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    goBackToLogin();
                }
            });
           
            setupRealTimeValidation();
           
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error setting up event listeners: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
   
    private void setupRealTimeValidation() {
        emailField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { validateEmail(); }
            @Override
            public void removeUpdate(DocumentEvent e) { validateEmail(); }
            @Override
            public void changedUpdate(DocumentEvent e) { validateEmail(); }
           
            private void validateEmail() {
                String text = emailField.getText();
                if (!text.equals("Enter your email address") && !text.isEmpty()) {
                    if (isValidEmail(text)) {
                        setFieldBorder(emailField, new Color(46, 204, 113));
                    } else {
                        setFieldBorder(emailField, new Color(231, 76, 60));
                    }
                }
            }
        });
       
        confirmPasswordField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { validatePasswordMatch(); }
            @Override
            public void removeUpdate(DocumentEvent e) { validatePasswordMatch(); }
            @Override
            public void changedUpdate(DocumentEvent e) { validatePasswordMatch(); }
           
            private void validatePasswordMatch() {
                String password = new String(passwordField.getPassword());
                String confirmPassword = new String(confirmPasswordField.getPassword());
               
                if (!confirmPassword.isEmpty() && !password.isEmpty()) {
                    if (password.equals(confirmPassword)) {
                        setFieldBorder(confirmPasswordField, new Color(46, 204, 113));
                    } else {
                        setFieldBorder(confirmPasswordField, new Color(231, 76, 60));
                    }
                }
            }
        });
    }
   
    private void setFieldBorder(JTextField field, Color color) {
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }
   
    private boolean isValidEmail(String email) {
        return email.contains("@") && email.contains(".") && email.length() > 5;
    }
   
    private boolean isValidPassword(String password) {
        return password.length() >= 6;
    }
   
    private void performRegistration() {
        try {
            final String fullName = fullNameField.getText().trim();
            final String username = usernameField.getText().trim();
            final String email = emailField.getText().trim();
            final String password = new String(passwordField.getPassword());
            final String confirmPassword = new String(confirmPasswordField.getPassword());
            final String department = departmentField.getText().trim();
            final String role = (String) roleComboBox.getSelectedItem();
           
            statusLabel.setText(" ");
           
            if (fullName.isEmpty() || fullName.equals("Enter your full name") ||
                username.isEmpty() || username.equals("Choose a username") ||
                email.isEmpty() || email.equals("Enter your email address") ||
                password.isEmpty() || confirmPassword.isEmpty() ||
                department.isEmpty() || department.equals("e.g., Computer Science, Biology") ||
                role.equals("Select your role")) {
               
                statusLabel.setText("Please fill in all required fields");
                return;
            }
           
            if (!isValidEmail(email)) {
                statusLabel.setText("Please enter a valid email address");
                emailField.requestFocus();
                return;
            }
           
            if (!isValidPassword(password)) {
                statusLabel.setText("Password must be at least 6 characters long");
                passwordField.requestFocus();
                return;
            }
           
            if (!password.equals(confirmPassword)) {
                statusLabel.setText("Passwords do not match");
                confirmPasswordField.requestFocus();
                return;
            }
           
            if (!agreeTermsCheckBox.isSelected()) {
                statusLabel.setText("You must agree to the Terms and Conditions");
                agreeTermsCheckBox.requestFocus();
                return;
            }
           
            progressBar.setVisible(true);
            registerButton.setEnabled(false);
            statusLabel.setText("Creating your account...");
           
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    Thread.sleep(1500);
                    return registerUser(fullName, username, email, password, department, role);
                }
               
                @Override
                protected void done() {
                    try {
                        Boolean success = get();
                        progressBar.setVisible(false);
                        registerButton.setEnabled(true);
                       
                        if (success) {
                            statusLabel.setForeground(new Color(46, 204, 113));
                            statusLabel.setText("Account created successfully! Redirecting to login...");
                           
                            JOptionPane.showMessageDialog(RegisterFrame.this,
                                "Account created successfully!\nYou can now login with your credentials.",
                                "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
                           
                            Timer timer = new Timer(2000, new ActionListener() {
                                @Override
                                public void actionPerformed(ActionEvent e) {
                                    goBackToLogin();
                                }
                            });
                            timer.setRepeats(false);
                            timer.start();
                           
                        } else {
                            statusLabel.setForeground(new Color(231, 76, 60));
                            statusLabel.setText("Username or email already exists");
                        }
                    } catch (Exception ex) {
                        progressBar.setVisible(false);
                        registerButton.setEnabled(true);
                        statusLabel.setText("Registration error occurred");
                        JOptionPane.showMessageDialog(RegisterFrame.this,
                            "Error during registration: " + ex.getMessage(),
                            "Registration Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
           
            worker.execute();
           
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error during registration process: " + e.getMessage(),
                "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }
   
    private boolean registerUser(String fullName, String username, String email, String password,
                               String department, String role) {
        java.sql.Connection conn = null;
        java.sql.PreparedStatement stmt = null;
        java.sql.ResultSet rs = null;
       
        try {
            conn = Com.researchplatform.dao.DatabaseConnection.getConnection();
           
            String checkSql = "SELECT id FROM researchers WHERE username = ? OR email = ?";
            stmt = conn.prepareStatement(checkSql);
            stmt.setString(1, username.toLowerCase()); // Case-insensitive check
            stmt.setString(2, email.toLowerCase()); // Case-insensitive check
            rs = stmt.executeQuery();
           
            if (rs.next()) {
                return false;
            }
           
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
           
            // Split full_name into first and last
            String firstName = "";
            String lastName = "";
            if (fullName.contains(" ")) {
                int spaceIndex = fullName.indexOf(" ");
                firstName = fullName.substring(0, spaceIndex);
                lastName = fullName.substring(spaceIndex + 1);
            } else {
                firstName = fullName;
            }
           
            String insertSql = "INSERT INTO researchers (full_name, first_name, last_name, username, email, password, department, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            stmt = conn.prepareStatement(insertSql);
            stmt.setString(1, fullName);
            stmt.setString(2, firstName);
            stmt.setString(3, lastName);
            stmt.setString(4, username);
            stmt.setString(5, email);
            stmt.setString(6, password);
            stmt.setString(7, department);
            stmt.setString(8, role);
           
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
           
        } catch (Exception e) {
            e.printStackTrace();
            return false;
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
   
    private void goBackToLogin() {
        try {
            new LoginFrame().setVisible(true);
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error returning to login: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
   
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
           
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new RegisterFrame().setVisible(true);
                }
            });
           
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error starting registration: " + e.getMessage(),
                "Startup Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}