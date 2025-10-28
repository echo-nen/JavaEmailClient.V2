// File: src/main/java/utils/EmailStorage.java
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
        // Replace special characters in email to make a valid file name
        String safeFilename = userEmail.replaceAll("[^a-zA-Z0-9.-]", "_");
        return safeFilename + "_sent.txt";
    }

    public static void saveSentEmail(Email email) {
        String filename = getSentItemsFilename();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            writer.write(email.toCSV());
            writer.newLine();

            // --- CRITICAL FIX: Explicitly flush and close the writer ---
            // The try-with-resources handles the close(), but we ensure the flush here.
            writer.flush();
            // The implicit close will ensure final data write.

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
            // This is normal, means the file hasn't been created yet.
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Show the newest emails first
        Collections.reverse(emails);
        return emails;
    }
}