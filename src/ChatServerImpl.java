import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;
import java.util.*;
import java.io.*;

public class ChatServerImpl extends UnicastRemoteObject implements ChatServer_itf {

    private Map<String, ChatClient_itf> clients;
    private List<String> history;

    protected ChatServerImpl() throws RemoteException {
        clients = new HashMap<>();
        loadHistory();
    }

    // ================= JOIN =================
    @Override
    public synchronized void join(String username, ChatClient_itf client)
            throws RemoteException {

        // Send existing users to the NEW client
        for (String user : clients.keySet()) {
            client.userJoined(user);
        }

        // Add new client
        clients.put(username, client);

        // Notify others that a new user joined
        for (Map.Entry<String, ChatClient_itf> entry : clients.entrySet()) {
            if (!entry.getKey().equals(username)) {
                entry.getValue().userJoined(username);
            }
        }

        // Send history to new client
        client.receiveHistory(history);

        // ===== SYSTEM MESSAGE =====
        String joinMsg = ">> " + username + " joined the chat.";
        history.add(joinMsg);
        saveHistory();

        // Broadcast join message to everyone
        for (ChatClient_itf c : clients.values()) {
            c.receiveMessage(joinMsg);
        }
    }

    // ================= LEAVE =================
    @Override
    public synchronized void leave(String username) throws RemoteException {

        // Remove client
        clients.remove(username);

        // ===== SYSTEM MESSAGE =====
        String leaveMsg = ">> " + username + " left the chat.";
        history.add(leaveMsg);
        saveHistory();

        // Notify remaining users
        for (ChatClient_itf c : clients.values()) {
            c.userLeft(username);
            c.receiveMessage(leaveMsg);
        }
    }

    // ================= MESSAGE =================
    @Override
    public synchronized void sendMessage(String from, String to, String message)
            throws RemoteException {

        String formatted = from + " : " + message;

        history.add(formatted);
        saveHistory();

        if (to.equals("ALL")) {

            for (ChatClient_itf c : clients.values()) {
                c.receiveMessage(formatted);
            }

        } else if (clients.containsKey(to)) {

            // Private message
            clients.get(to).receiveMessage(formatted);

            // Also show message to sender
            if (clients.containsKey(from)) {
                clients.get(from).receiveMessage(formatted);
            }
        }
    }

    // ================= TYPING =================
    @Override
    public synchronized void typing(String from, String to)
            throws RemoteException {

        if (to.equals("ALL")) {

            for (Map.Entry<String, ChatClient_itf> entry : clients.entrySet()) {
                if (!entry.getKey().equals(from)) {
                    entry.getValue().userTyping(from);
                }
            }

        } else if (clients.containsKey(to)) {

            clients.get(to).userTyping(from);
        }
    }

    @Override
    public List<String> getHistory() {
        return history;
    }

    // ================= PERSISTENCE =================
    private void saveHistory() {

        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream("history.ser"))) {

            oos.writeObject(history);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadHistory() {

        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream("history.ser"))) {

            history = (List<String>) ois.readObject();

        } catch (Exception e) {
            history = new ArrayList<>();
        }
    }
}
