package userinterface;

import model.UserSession;
import javax.swing.*;
import java.awt.*;

public class DashboardScreen extends JFrame {

    public DashboardScreen(String username) {
        setTitle("Dashboard");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        JLabel welcomeLabel = new JLabel("Welcome, " + username + "!");
        welcomeLabel.setBounds(300, 80, 300, 30);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        add(welcomeLabel);

        int buttonWidth = 150;
        int startX = (850 - (buttonWidth * 4 + 20 * 3)) / 2; // Center the buttons
        int yPos = 180;
        int gap = 20;

        JButton inboxButton = new JButton("Inbox");
        inboxButton.setBounds(startX, yPos, buttonWidth, 40);
        add(inboxButton);

        JButton composeButton = new JButton("Compose");
        composeButton.setBounds(startX + buttonWidth + gap, yPos, buttonWidth, 40);
        add(composeButton);

        JButton sentItemsButton = new JButton("Sent Items");
        sentItemsButton.setBounds(startX + (buttonWidth + gap) * 2, yPos, buttonWidth, 40);
        add(sentItemsButton);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBounds(startX + (buttonWidth + gap) * 3, yPos, buttonWidth, 40);
        add(logoutButton);

        inboxButton.addActionListener(e -> {
            dispose();
            // Show a "loading" message while the inbox is checked
            JOptionPane loadingPane = new JOptionPane("Loading Inbox...",
                    JOptionPane.INFORMATION_MESSAGE,
                    JOptionPane.DEFAULT_OPTION, null,
                    new Object[]{}, null);

            JDialog loadingDialog = loadingPane.createDialog(this, "Loading");
            loadingDialog.setModal(false);
            loadingDialog.setVisible(true);

            new Thread(() -> {
                InboxScreen inboxScreen = new InboxScreen(username);

                SwingUtilities.invokeLater(() -> {
                    loadingDialog.dispose();
                    inboxScreen.setVisible(true);
                });
            }).start();
        });

        composeButton.addActionListener(e -> {
            dispose();
            new ComposeEmailScreen(UserSession.getUserName()).setVisible(true);
        });

        sentItemsButton.addActionListener(e -> {
            dispose();
            new SentItemsScreen(UserSession.getUserName()).setVisible(true);
        });

        logoutButton.addActionListener(e -> {
            UserSession.clearSession();
            dispose();
            new NewLoginScreen().setVisible(true);
        });

        setVisible(true);
    }
}