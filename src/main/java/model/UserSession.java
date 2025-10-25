package model;

import com.google.api.client.auth.oauth2.Credential;

public class UserSession {

    private static Credential credential;
    private static String userEmail;
    private static String userName;

    public static void startSession(Credential cred, String email, String name) {
        credential = cred;
        userEmail = email;
        userName = name;
    }

    public static void clearSession() {
        credential = null;
        userEmail = null;
        userName = null;
    }

    public static Credential getCredential() {
        if (!isLoggedIn()) {
            throw new IllegalStateException("User is not logged in.");
        }
        return credential;
    }

    public static String getUserEmail() {
        return userEmail;
    }

    public static String getUserName() {
        return userName;
    }

    public static boolean isLoggedIn() {
        return credential != null && userEmail != null;
    }
}