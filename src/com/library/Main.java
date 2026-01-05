package com.library;

import com.library.ui.WelcomeFrame;
import com.library.util.DatabaseConnection;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Check database connection before starting
        if (DatabaseConnection.getConnection() == null) {
            System.out.println("CRITICAL ERROR: Cannot connect to database. Exiting.");
            return;
        }

        // Launch the GUI
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new WelcomeFrame().setVisible(true);
            }
        });
    }
}
