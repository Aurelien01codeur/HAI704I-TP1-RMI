package cabinet.commun;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface Cabinet extends Remote {
    Animal rechercherAnimal(String nom) throws RemoteException;
    void enregistrerAnimal(String nom, String nomMaitre, String race, String espece) throws RemoteException;
    List<String> listerNomsAnimaux() throws RemoteException;
    void abonner(ObservateurCabinet observateur) throws RemoteException;
    void definirSeuilAlerte(int seuil) throws RemoteException;
}
