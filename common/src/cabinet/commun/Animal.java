package cabinet.commun;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Animal extends Remote {
    String getNom() throws RemoteException;
    String getNomMaitre() throws RemoteException;
    String getRace() throws RemoteException;
    String getEspece() throws RemoteException;
    String getDescription() throws RemoteException;
}
