package cabinet.client;

public class LanceurClientCLI {
    public static void main(String[] args) {
        String hote = (args.length > 0) ? args[0] : "localhost";
        int port = 1099;

        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("[Argument invalide] Port '" + args[1] + "' incorrect, utilisation du port 1099.");
            }
        }

        LogiqueCabinetClient logique = new LogiqueCabinetClient(hote, port);
        logique.connecter();

        InterfaceConsoleCabinet console = new InterfaceConsoleCabinet(logique);
        try {
            console.demarrer();
        } finally {
            logique.arreterProprement();
        }
    }
}
