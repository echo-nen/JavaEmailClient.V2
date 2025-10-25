package email;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import model.Email;
import model.UserSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.io.IOException;

public class EmailReceiver {

    public static List<Email> checkInbox() {
        List<Email> receivedEmails = new ArrayList<>();
        Properties props = new Properties();

        // Set IMAP properties for Gmail
        props.put("mail.store.protocol", "imap");
        props.put("mail.imap.host", "imap.gmail.com");
        props.put("mail.imap.port", "993");
        props.put("mail.imap.ssl.enable", "true");
        props.put("mail.imap.auth.mechanisms", "XOAUTH2"); // We're using OAuth

        try {
            Session session = Session.getInstance(props);
            Store store = session.getStore("imap");

            String userEmail = UserSession.getUserEmail();
            UserSession.getCredential().refreshToken();
            // We get the Access Token from the Credential we saved in our session
            String accessToken = UserSession.getCredential().getAccessToken();

            store.connect("imap.gmail.com", userEmail, accessToken);

            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);

            // Fetch the 20 newest messages
            int messageCount = inbox.getMessageCount();
            int start = Math.max(1, messageCount - 19); // Get 20, or fewer if inbox is small
            Message[] messages = inbox.getMessages(start, messageCount);

            // Loop through them in reverse
            for (int i = messages.length - 1; i >= 0; i--) {
                Message msg = messages[i];

                // Get the "From" address
                String from = "Unknown";
                if (msg.getFrom() != null && msg.getFrom().length > 0) {
                    from = ((InternetAddress) msg.getFrom()[0]).getAddress();
                }

                String subject = msg.getSubject();
                String body = getTextFromMessage(msg);

                long timestamp = msg.getReceivedDate().getTime();

                receivedEmails.add(new Email(from, subject, body, timestamp));
            }

            inbox.close(false);
            store.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return receivedEmails;
    }

    private static String getTextFromMessage(Message message) throws MessagingException, IOException {
        if (message.isMimeType("text/plain")) {
            return (String) message.getContent();
        }

        if (message.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) message.getContent();
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart bodyPart = multipart.getBodyPart(i);
                if (bodyPart.isMimeType("text/plain")) {
                    return (String) bodyPart.getContent();
                }
            }
        }

        // Fallback for simple messages or if no plain text part is found
        return (String) message.getContent().toString();
    }
}