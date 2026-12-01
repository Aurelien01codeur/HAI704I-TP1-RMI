package cabinet.client;

import cabinet.commun.Animal;
import java.lang.reflect.Proxy;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ClientCabinet {
    public static void main(String[] args) {
        String hote = (args.length > 0) ? args[0] : "localhost";
        try {
            Registry registre = LocateRegistry.getRegistry(hote, 1099);
            Animal animal = (Animal) registre.lookup("Animal");

            System.out.println("Classe du stub : " + animal.getClass().getName());
            System.out.println("Proxy dynamique ? " + Proxy.isProxyClass(animal.getClass()));
            System.out.println("Nom : " + animal.getNom());
            System.out.println("Fiche : " + animal.getDescription());
        } catch (Exception e) {
            System.err.println("Erreur client : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
