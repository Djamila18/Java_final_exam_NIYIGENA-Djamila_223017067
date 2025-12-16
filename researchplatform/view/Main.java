
package Com.researchplatform.view;


import Com.researchplatform.view.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Simple approach - use default look and feel
        try {
            // Try to set system look and feel, but continue if it fails
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
        } catch (Exception e) {
            // Ignore error and use default look and feel
            System.out.println("Note: Using default look and feel");
        }
        
        // Start application - Java 1.7 compatible (no lambda)
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
        });
    }
}