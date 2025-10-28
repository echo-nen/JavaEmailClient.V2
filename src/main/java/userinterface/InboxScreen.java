package userinterface;

import email.EmailReceiver;
import model.Email;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class InboxScreen extends JFrame {

    private List<Email> receivedEmails;

    public InboxScreen(String username) {
        setTitle("Inbox");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        JLabel titleLabel = new JLabel("Your Inbox");
        titleLabel.setBounds(350, 30, 200, 30);
        titleLabel.setFont(titleLabel.getFont().deriveFont(18f));
        add(titleLabel);

        // Load Real Data (using the current 10-email limit)
        receivedEmails = EmailReceiver.checkInbox();

        // 1. Define table columns
        String[] columns = {"From", "Subject", "Date"};

        // 2. Create a table model and populate it
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Email email : receivedEmails) {
            Object[] rowData = {
                    email.getTo(),
                    email.getSubject(),
                    email.getFormattedDate()
            };
            tableModel.addRow(rowData);
        }

        // 4. Create the JTable with our new model
        JTable emailTable = new JTable(tableModel);
        emailTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // --- Reverted click listener to show simple read-only dialog ---
        emailTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && emailTable.getSelectedRow() != -1) {
                // Get the selected email
                Email selectedEmail = receivedEmails.get(emailTable.getSelectedRow());

                JTextArea readOnlyBody = new JTextArea(selectedEmail.getBody());
                readOnlyBody.setEditable(false);
                readOnlyBody.setLineWrap(true);
                readOnlyBody.setWrapStyleWord(true);
                JScrollPane bodyScrollPane = new JScrollPane(readOnlyBody);
                bodyScrollPane.setPreferredSize(new java.awt.Dimension(400, 250));

                JOptionPane.showMessageDialog(
                        this,
                        bodyScrollPane,
                        "Subject: " + selectedEmail.getSubject(),
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        JScrollPane scrollPane = new JScrollPane(emailTable);
        scrollPane.setBounds(100, 80, 650, 300);
        add(scrollPane);

        JButton backButton = new JButton("Back to Dashboard");
        backButton.setBounds(335, 400, 180, 40);
        add(backButton);

        backButton.addActionListener(e -> {
            dispose();
            new DashboardScreen(username).setVisible(true);
        });

        // setVisible is omitted here as it is called by DashboardScreen
    }
}