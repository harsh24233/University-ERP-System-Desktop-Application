package edu.univ.erp;
import edu.univ.erp.ui.auth.LoginFrame;
import edu.univ.erp.util.ConfigManager;

import javax.swing.*;

//entry point for university erp
public class Main {

    public static void main(String[] args) {
        try {
            ConfigManager config = ConfigManager.getInstance();
            config.validateConfiguration();
        }
        catch (Exception e) {
            System.out.println("FATAL: Configuration error!");
            System.out.println(e.getMessage());
            System.out.println("\nPlease check:");
            System.out.println("1. config.properties exists in src/main/resources/");
            System.out.println("2. Database credentials are correct");
            System.out.println("3. MySQL server is running");
            System.exit(1);
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }
        catch (Exception e) {
            System.out.println("Could not set look and feel: " + e.getMessage());
        }
        SwingUtilities.invokeLater(() -> {new LoginFrame();});
    }
}