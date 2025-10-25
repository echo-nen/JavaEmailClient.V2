package userinterface;

import model.Email;
import utils.EmailStorage;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class SentItemsScreen extends JFrame {

    public SentItemsScreen(String username) {
        setTitle("Sent Items");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        JLabel titleLabel = new JLabel("Sent Emails");
        titleLabel.setBounds(350, 30, 200, 30);
        titleLabel.setFont(titleLabel.getFont().deriveFont(18f));
        add(titleLabel);

        String[] columns = {"To", "Subject", "Date"};

        List<Email> sentEmails = EmailStorage.loadSentEmails();

        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Email email : sentEmails) {
            Object[] rowData = {
                    email.getTo(),
                    email.getSubject(),
                    email.getFormattedDate()
            };
            tableModel.addRow(rowData);
        }

        JTable emailTable = new JTable(tableModel);
        emailTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        emailTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && emailTable.getSelectedRow() != -1) {
                // Get the selected email
                Email selectedEmail = sentEmails.get(emailTable.getSelectedRow());
                // Display it in a simple popup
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

        setVisible(true);
    }
}