package Application;

import userinterface.NewLoginScreen;
import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Launch the new Google Sign-in screen
            new NewLoginScreen();
        });
    }
}