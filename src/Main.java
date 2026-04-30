import database.DatabaseManager;
import ui.LoginFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // initialize database first
        try {
            DatabaseManager.getInstance();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage());
            return;
        }

        // open login window
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
            }
        });
    }
}
