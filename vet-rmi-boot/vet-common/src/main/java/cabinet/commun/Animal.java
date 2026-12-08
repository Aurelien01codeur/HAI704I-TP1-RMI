package cabinet.commun;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Animal extends Remote {
    String getNom() throws RemoteException;
    String getNomMaitre() throws RemoteException;
    String getRace() throws RemoteException;
    Espece getEspece() throws RemoteException;
    String getDescription() throws RemoteException;
    String getDossierSuivi() throws RemoteException;
    void setDossierSuivi(String nouveauDossier) throws RemoteException;
}
