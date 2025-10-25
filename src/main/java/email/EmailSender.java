package email;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;
import model.Email;
import model.UserSession;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Properties;
import org.apache.commons.codec.binary.Base64;

public class EmailSender {

    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    private static MimeMessage createEmail(String to, String subject, String bodyText)
            throws MessagingException {

        String from = UserSession.getUserEmail(); // Get from our session

        Properties props = new Properties();
        Session session = Session.getDefaultInstance(props, null);
        MimeMessage email = new MimeMessage(session);

        email.setFrom(new InternetAddress(from));
        email.addRecipient(jakarta.mail.Message.RecipientType.TO, new InternetAddress(to));
        email.setSubject(subject);
        email.setText(bodyText);
        return email;
    }

    private static Message createMessageWithEmail(MimeMessage email)
            throws MessagingException, IOException {

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        email.writeTo(buffer);
        byte[] bytes = buffer.toByteArray();
        String encodedEmail = Base64.encodeBase64URLSafeString(bytes);

        Message message = new Message();
        message.setRaw(encodedEmail);
        return message;
    }

    public static boolean sendEmail(String to, String subject, String body) {
        try {
            // Get the user's stored credential from the session
            final HttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
            Gmail service = new Gmail.Builder(HTTP_TRANSPORT, JSON_FACTORY, UserSession.getCredential())
                    .setApplicationName("My Java Email Client")
                    .build();

            MimeMessage mimeMessage = createEmail(to, subject, body);

            Message message = createMessageWithEmail(mimeMessage);

            message = service.users().messages().send("me", message).execute();

            System.out.println("Message sent. ID: " + message.getId());
            Email emailToSave = new Email(to, subject, body, System.currentTimeMillis());
            utils.EmailStorage.saveSentEmail(emailToSave);
            return true;

        } catch (MessagingException | IOException | GeneralSecurityException e) {
            e.printStackTrace();
            return false;
        }
    }
}