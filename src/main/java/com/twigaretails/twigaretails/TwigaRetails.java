package com.twigaretails.twigaretails;

import com.twigaretails.config.DatabaseConnection;
import com.twigaretails.view.MainFrame;

import javax.swing.*;
import java.sql.Connection;
import java.sql.SQLException;

public class TwigaRetails {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("       TWIGA RETAILS");
        System.out.println("================================");

        try (Connection connection = DatabaseConnection.getConnection()) {

            System.out.println("Database connection successful!");
            System.out.println("Connected database: " + connection.getCatalog());

        } catch (SQLException e) {

            System.err.println("Database connection failed!");
            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    null,
                    "Unable to connect to the database.\n"
                            + e.getMessage(),
                    "Database Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();

                JOptionPane.showMessageDialog(
                        null,
                        "Unable to launch TwigaRetails:\n" + e.getMessage(),
                        "Application Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}