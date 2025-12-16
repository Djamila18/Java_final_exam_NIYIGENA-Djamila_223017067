package Com.researchplatform.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class DashboardFrame extends JFrame {
    private Researcher currentUser;
    private JTabbedPane tabbedPane;
    
    public DashboardFrame(Researcher researcher) {
        this.currentUser = researcher;
        initializeUI();
    }
    
    private void initializeUI() {
        try {
            setTitle("Research Platform - Dashboard");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setSize(1200, 800);
            setLocationRelativeTo(null);
            
            // Main panel
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(Color.WHITE);
            
            // Header
            JPanel headerPanel = createHeader();
            
            // Tabbed pane
            tabbedPane = new JTabbedPane();
            tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            
            // Add tabs using your existing panels
            try {
                tabbedPane.addTab("📊 Projects", new ProjectsPanel());
            } catch (Exception e) {
                tabbedPane.addTab("📊 Projects", createErrorPanel("Projects"));
            }
            
            try {
                tabbedPane.addTab("📝 Publications", new PublicationsPanel());
            } catch (Exception e) {
                tabbedPane.addTab("📝 Publications", createErrorPanel("Publications"));
            }
            
            try {
                tabbedPane.addTab("💾 Datasets", new DatasetsPanel());
            } catch (Exception e) {
                tabbedPane.addTab("💾 Datasets", createErrorPanel("Datasets"));
            }
            
            try {
                tabbedPane.addTab("🔬 Experiments", new ExperimentsPanel());
            } catch (Exception e) {
                tabbedPane.addTab("🔬 Experiments", createErrorPanel("Experiments"));
            }
            
            try {
                tabbedPane.addTab("💰 Funding", new FundingPanel());
            } catch (Exception e) {
                tabbedPane.addTab("💰 Funding", createErrorPanel("Funding"));
            }
            
            try {
                tabbedPane.addTab("👥 Researchers", new ResearchersPanel());
            } catch (Exception e) {
                tabbedPane.addTab("👥 Researchers", createErrorPanel("Researchers"));
            }
            
            mainPanel.add(headerPanel, BorderLayout.NORTH);
            mainPanel.add(tabbedPane, BorderLayout.CENTER);
            
            add(mainPanel);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Dashboard Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel createHeader() {
        try {
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(Color.WHITE);
            headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
            
            // User info
            String userName = currentUser != null ? currentUser.getFullName() : "User";
            String userRole = currentUser != null ? currentUser.getRole() : "Role";
            
            JLabel userLabel = new JLabel(userName + " - " + userRole);
            userLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            userLabel.setForeground(new Color(41, 128, 185));
            
            // Logout button
            final JButton logoutButton = new JButton("Logout");
            logoutButton.setBackground(new Color(231, 76, 60));
            logoutButton.setForeground(Color.WHITE);
            logoutButton.setFocusPainted(false);
            logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
            logoutButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
            
            logoutButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    logout();
                }
            });
            
            // Hover effect
            logoutButton.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent evt) {
                    logoutButton.setBackground(new Color(231, 76, 60).darker());
                }
                public void mouseExited(MouseEvent evt) {
                    logoutButton.setBackground(new Color(231, 76, 60));
                }
            });
            
            JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            logoutPanel.setBackground(Color.WHITE);
            logoutPanel.add(logoutButton);
            
            headerPanel.add(userLabel, BorderLayout.WEST);
            headerPanel.add(logoutPanel, BorderLayout.EAST);
            
            return headerPanel;
            
        } catch (Exception e) {
            // Fallback header if error occurs
            JPanel fallbackHeader = new JPanel(new BorderLayout());
            fallbackHeader.setBackground(Color.WHITE);
            fallbackHeader.add(new JLabel("Research Platform"), BorderLayout.WEST);
            
            JButton logoutBtn = new JButton("Logout");
            logoutBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    logout();
                }
            });
            fallbackHeader.add(logoutBtn, BorderLayout.EAST);
            
            return fallbackHeader;
        }
    }
    
    private JPanel createErrorPanel(String tabName) {
        try {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBackground(Color.WHITE);
            panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
            
            JLabel label = new JLabel(tabName + " Panel - Coming Soon", JLabel.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 18));
            label.setForeground(Color.GRAY);
            
            panel.add(label, BorderLayout.CENTER);
            return panel;
            
        } catch (Exception e) {
            // Ultimate fallback
            JPanel panel = new JPanel();
            panel.add(new JLabel("Feature unavailable"));
            return panel;
        }
    }
    
    private void logout() {
        try {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Logout from Research Platform?", "Confirm Logout", 
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Logout error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Test researcher
            final Researcher testResearcher = new Researcher();
            testResearcher.setId(1);
            testResearcher.setFirstName("Test");
            testResearcher.setLastName("User");
            testResearcher.setRole("Researcher");
            
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new DashboardFrame(testResearcher).setVisible(true);
                }
            });
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, 
                "Startup error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}