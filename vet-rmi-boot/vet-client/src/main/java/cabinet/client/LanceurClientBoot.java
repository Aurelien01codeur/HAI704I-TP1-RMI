package cabinet.client;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LanceurClientBoot {

    public static void main(String[] args) {
        ConfigurableApplicationContext contexte = SpringApplication.run(LanceurClientBoot.class, args);
        // Ferme proprement le contexte Spring et propage le code de sortie
        System.exit(SpringApplication.exit(contexte));
    }

    @Bean
    public CommandLineRunner runner(LogiqueCabinetClient logique, InterfaceConsoleCabinet console) {
        return args -> {
            if (!logique.estConnecte()) {
                logique.connecter();
            }
            try {
                console.demarrer();
            } finally {
                logique.arreterProprement();
            }
        };
    }
}
