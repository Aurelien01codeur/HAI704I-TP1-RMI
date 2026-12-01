package cabinet.commun;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ObservateurCabinet extends Remote {
    void notifierEvenement(String message) throws RemoteException;
}
