package cabinet.client;

import cabinet.commun.Cabinet;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ProprietesClientCabinet.class)
public class ConfigurationClientCabinet {

    @Bean
    public Cabinet stubCabinet(ProprietesClientCabinet proprietes) {
        try {
            Registry registre = LocateRegistry.getRegistry(proprietes.getHost(), proprietes.getPort());
            return (Cabinet) registre.lookup(proprietes.getServiceName());
        } catch (Exception e) {
            return null;
        }
    }
}
