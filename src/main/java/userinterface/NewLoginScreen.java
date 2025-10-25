package userinterface;

import email.GoogleAuthService;
import javax.swing.*;
import java.awt.*;

public class NewLoginScreen extends JFrame {

    public NewLoginScreen() {
        setTitle("Login to Email Client");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        JLabel infoLabel = new JLabel("Please sign in with your Google Account.");
        infoLabel.setBounds(250, 150, 400, 30);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        add(infoLabel);

        JButton loginButton = new JButton("Sign in with Google");
        loginButton.setBounds(270, 220, 250, 50);
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        add(loginButton);

        loginButton.addActionListener(e -> {
            loginButton.setText("Signing in... (Check browser)");
            loginButton.setEnabled(false);

            // Run in a background thread so the GUI doesn't freeze
            new Thread(() -> {
                try {
                    String userName = GoogleAuthService.authenticate();

                    if (userName != null) {
                        SwingUtilities.invokeLater(() -> {
                            dispose();
                            new DashboardScreen(userName).setVisible(true);
                        });
                    } else {
                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(this,
                                    "Login failed or was cancelled.",
                                    "Login Error", JOptionPane.ERROR_MESSAGE);
                            loginButton.setText("Sign in with Google");
                            loginButton.setEnabled(true);
                        });
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this,
                                "An error occurred during authentication.",
                                "Login Error", JOptionPane.ERROR_MESSAGE);
                        loginButton.setText("Sign in with Google");
                        loginButton.setEnabled(true);
                    });
                }
            }).start();
        });

        setVisible(true);
    }
}