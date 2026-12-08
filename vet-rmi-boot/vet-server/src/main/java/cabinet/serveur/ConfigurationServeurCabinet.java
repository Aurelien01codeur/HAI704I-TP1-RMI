package cabinet.serveur;

import cabinet.commun.Cabinet;
import cabinet.commun.Espece;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ProprietesServeurCabinet.class)
public class ConfigurationServeurCabinet {

    @Bean
    public Registry registreRmi(ProprietesServeurCabinet proprietes) throws RemoteException {
        return LocateRegistry.createRegistry(proprietes.getPort());
    }

    @Bean
    public Cabinet serviceCabinet(Registry registreRmi, ProprietesServeurCabinet proprietes) throws RemoteException {
        CabinetImpl cabinet = new CabinetImpl();
        cabinet.enregistrerAnimal("Fury", "Auguste", "Malinois", new Espece("Chien", 12));
        cabinet.enregistrerAnimal("Rio", "Audrey", "Perroquet gris", new Espece("Oiseau", 50));
        // Publication du bean CabinetImpl sous le nom configure dans application.properties
        registreRmi.rebind(proprietes.getServiceName(), cabinet);
        return cabinet;
    }
}
