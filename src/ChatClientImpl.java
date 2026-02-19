import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;
import java.util.List;

public class ChatClientImpl extends UnicastRemoteObject
        implements ChatClient_itf {

    private String username;
    private ChatGUI gui;

    protected ChatClientImpl(String username, ChatGUI gui)
            throws RemoteException {
        super();
        this.username = username;
        this.gui = gui;
    }

    @Override
    public void receiveMessage(String message)
            throws RemoteException {
        gui.displayMessage(message);
    }

    @Override
    public void userJoined(String username)
            throws RemoteException {
        gui.addUser(username);
    }

    @Override
    public void userLeft(String username)
            throws RemoteException {
        gui.removeUser(username);
    }

    @Override
    public void receiveHistory(List<String> history)
            throws RemoteException {
        for (String msg : history) {
            gui.displayMessage(msg);
        }
    }

    @Override
    public void userTyping(String username)
            throws RemoteException {
        gui.showTyping(username);
    }
}
