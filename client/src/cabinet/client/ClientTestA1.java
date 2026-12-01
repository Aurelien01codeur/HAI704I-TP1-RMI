package cabinet.client;

import cabinet.commun.Animal;
import java.lang.reflect.Proxy;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ClientTestA1 {
    public static void main(String[] args) {
        String hote = (args.length > 0) ? args[0] : "localhost";
        try {
            Registry registre = LocateRegistry.getRegistry(hote, 1099);
            Animal stubAnimal = (Animal) registre.lookup("PatientTest");

            System.out.println("Classe du stub : " + stubAnimal.getClass().getName());
            System.out.println("Proxy dynamique ? " + Proxy.isProxyClass(stubAnimal.getClass()));
            System.out.println("Nom recu : " + stubAnimal.getNom());
            System.out.println("Description : " + stubAnimal.getDescription());
        } catch (Exception e) {
            System.err.println("Erreur cote client : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
