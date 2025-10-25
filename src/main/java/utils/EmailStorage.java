package utils;

import model.Email;
import model.UserSession;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EmailStorage {

    private static String getSentItemsFilename() {
        String userEmail = UserSession.getUserEmail();
        String safeFilename = userEmail.replaceAll("[^a-zA-Z0-9.-]", "_");
        return safeFilename + "_sent.txt";
    }

    public static void saveSentEmail(Email email) {
        String filename = getSentItemsFilename();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            writer.write(email.toCSV());
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<Email> loadSentEmails() {
        String filename = getSentItemsFilename();
        List<Email> emails = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Email email = Email.fromCSV(line);
                if (email != null) {
                    emails.add(email);
                }
            }
        } catch (FileNotFoundException e) {
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Show the newest emails first
        Collections.reverse(emails);
        return emails;
    }
}