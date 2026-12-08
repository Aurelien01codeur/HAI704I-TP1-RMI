package cabinet.client;

import cabinet.commun.Espece;

// Placee uniquement dans client pour verifier l'echec de deserialisation cote serveur (A7)
public class Dauphin extends Espece {
    private static final long serialVersionUID = 1L;

    public Dauphin(int dureeVieMoyenne) {
        super("Dauphin", dureeVieMoyenne);
    }
}
