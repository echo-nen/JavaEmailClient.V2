package userinterface;

import email.EmailSender;
import model.UserSession;
import javax.swing.*;
import java.awt.*;

public class ComposeEmailScreen extends JFrame {

    private JTextField toField;
    private JTextField subjectField;
    private JTextArea bodyArea;

    // This is the original, single constructor
    public ComposeEmailScreen(String senderName) {
        setTitle("Compose Email");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        JLabel toLabel = new JLabel("To:");
        toLabel.setBounds(100, 60, 120, 30);
        add(toLabel);

        toField = new JTextField();
        toField.setBounds(250, 60, 500, 30);
        add(toField);

        JLabel subjectLabel = new JLabel("Subject:");
        subjectLabel.setBounds(100, 110, 120, 30);
        add(subjectLabel);

        subjectField = new JTextField();
        subjectField.setBounds(250, 110, 500, 30);
        add(subjectField);

        JLabel bodyLabel = new JLabel("Body:");
        bodyLabel.setBounds(100, 160, 120, 30);
        add(bodyLabel);

        bodyArea = new JTextArea();
        JScrollPane scrollPane = new JScrollPane(bodyArea);
        scrollPane.setBounds(250, 160, 500, 180);
        add(scrollPane);

        JButton sendButton = new JButton("Send");
        sendButton.setBounds(250, 370, 180, 40);
        add(sendButton);

        JButton backButton = new JButton("Back to Dashboard");
        backButton.setBounds(470, 370, 180, 40);
        add(backButton);

        sendButton.addActionListener(e -> {
            String to = toField.getText().trim();
            String subject = subjectField.getText().trim();
            String body = bodyArea.getText().trim();

            if (to.isEmpty() || subject.isEmpty() || body.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields must be filled.");
                return;
            }

            sendButton.setText("Sending...");
            sendButton.setEnabled(false);

            // Reverting to the original thread structure
            new Thread(() -> {
                boolean success = EmailSender.sendEmail(to, subject, body);

                SwingUtilities.invokeLater(() -> {
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Email sent successfully!");
                        toField.setText("");
                        subjectField.setText("");
                        bodyArea.setText("");
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to send email.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                    sendButton.setText("Send");
                    sendButton.setEnabled(true);
                });
            }).start();
        });

        backButton.addActionListener(e -> {
            dispose();
            new DashboardScreen(UserSession.getUserName()).setVisible(true);
        });

        setVisible(true);
    }
}