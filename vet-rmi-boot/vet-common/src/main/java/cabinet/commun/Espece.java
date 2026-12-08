package cabinet.commun;

import java.io.Serializable;

public class Espece implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nom;
    private int dureeVieMoyenne;

    public Espece(String nom, int dureeVieMoyenne) {
        this.nom = nom;
        this.dureeVieMoyenne = dureeVieMoyenne;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getDureeVieMoyenne() {
        return dureeVieMoyenne;
    }

    public void setDureeVieMoyenne(int dureeVieMoyenne) {
        this.dureeVieMoyenne = dureeVieMoyenne;
    }

    @Override
    public String toString() {
        return nom + " (esperance de vie : " + dureeVieMoyenne + " ans)";
    }
}
