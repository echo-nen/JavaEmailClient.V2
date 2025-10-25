package model;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Email {
    private String to;
    private String subject;
    private String body;
    private long timestamp;

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public Email(String to, String subject, String body, long timestamp) {
        this.to = to;
        this.subject = subject;
        this.body = body;
        this.timestamp = timestamp;
    }

    // Getters
    public String getTo() { return to; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public long getTimestamp() { return timestamp; }

    public String getFormattedDate() {
        return DATE_FORMAT.format(new Date(timestamp));
    }

    public String toCSV() {
        String safeBody = body.replace("\n", "<br>"); // Replace newlines
        return String.format("%s,%s,%s,%d", to, subject, safeBody, timestamp);
    }


    public static Email fromCSV(String csvLine) {
        try {
            String[] parts = csvLine.split(",", 4);
            if (parts.length < 4) return null;

            String to = parts[0];
            String subject = parts[1];
            String safeBody = parts[2];
            long timestamp = Long.parseLong(parts[3]);

            String body = safeBody.replace("<br>", "\n");
            return new Email(to, subject, body, timestamp);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}