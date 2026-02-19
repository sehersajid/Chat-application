import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ChatServerMain {

    public static void main(String[] args) {
        try {

            // Get already running registry
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);

            ChatServerImpl server = new ChatServerImpl();

            registry.rebind("ChatServer", server);

            System.out.println("Chat server ready.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
