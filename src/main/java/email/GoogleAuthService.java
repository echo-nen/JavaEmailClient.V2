// File: src/email/GoogleAuthService.java
package email;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.GmailScopes;
import com.google.api.services.gmail.model.Profile;
import model.UserSession;
import java.io.File;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

public class GoogleAuthService {

    private static final String APPLICATION_NAME = "My Java Email Client";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    // This will create a 'tokens' folder in your project's root directory (EmailClient/tokens)
    private static final String TOKENS_DIRECTORY_PATH = "tokens";

    // These are the permissions we ask for
    private static final List<String> SCOPES = List.of(
            GmailScopes.GMAIL_READONLY, // Read mail
            GmailScopes.GMAIL_SEND,     // Send mail
            GmailScopes.GMAIL_MODIFY,
            "https://mail.google.com/"
    );

    // --- PASTE YOUR CREDENTIALS HERE ---
    private static final String CLIENT_ID = "1004526151249-7o00k226ut2q8f7rppsej3fm80uod7rb.apps.googleusercontent.com";
    private static final String CLIENT_SECRET = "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";


    private static Credential getCredentials() throws IOException, GeneralSecurityException {
        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();

        // Build the flow using your Client ID and Secret
        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                HTTP_TRANSPORT, JSON_FACTORY, CLIENT_ID, CLIENT_SECRET, SCOPES)
                .setDataStoreFactory(new FileDataStoreFactory(new File(TOKENS_DIRECTORY_PATH)))
                .setAccessType("offline") // This gets the REFRESH TOKEN
                .build();

        // This opens the browser for the user to sign in
        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
        Credential credential = new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");

        return credential;
    }

    /**
     * Main authentication method. Opens browser, gets consent, and stores token.
     * @return The user's name (or null on failure).
     */
    public static String authenticate() {
        try {
            final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
            Credential credential = getCredentials(); // Calls the method above

            Gmail service = new Gmail.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
                    .setApplicationName(APPLICATION_NAME)
                    .build();

            // Get user's profile info
            Profile profile = service.users().getProfile("me").execute();
            String userEmail = profile.getEmailAddress();
            String userName = userEmail.split("@")[0]; // Simple way to get a "name"

            // Save the credential and user info to our global session
            UserSession.startSession(credential, userEmail, userName);

            return userName;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}