import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ChatServer_itf extends Remote {

    void join(String username, ChatClient_itf client) throws RemoteException;

    void leave(String username) throws RemoteException;

    void sendMessage(String from, String to, String message) throws RemoteException;

    void typing(String from, String to) throws RemoteException;

    List<String> getHistory() throws RemoteException;
}