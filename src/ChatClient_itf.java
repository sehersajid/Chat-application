import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ChatClient_itf extends Remote {

    void receiveMessage(String message) throws RemoteException;

    void userJoined(String username) throws RemoteException;

    void userLeft(String username) throws RemoteException;

    void receiveHistory(List<String> history) throws RemoteException;

    void userTyping(String username) throws RemoteException;
}