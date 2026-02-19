import javax.swing.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ChatClientMain {

    public static void main(String[] args) {

        try {

            // Ask username with dialog
            String username = JOptionPane.showInputDialog(
                    null,
                    "Enter your username:",
                    "Login",
                    JOptionPane.PLAIN_MESSAGE
            );

            // If cancel or empty
            if (username == null || username.trim().isEmpty()) {
                System.exit(0);
            }

            username = username.trim();

            // Create GUI
            ChatGUI gui = new ChatGUI(username);

            // Connect to registry
            Registry registry =
                    LocateRegistry.getRegistry("localhost", 1099);

            ChatServer_itf server =
                    (ChatServer_itf) registry.lookup("ChatServer");

            // Create client
            ChatClientImpl client =
                    new ChatClientImpl(username, gui);

            gui.setServer(server);

            // Join chat
            server.join(username, client);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
