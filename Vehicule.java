import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un véhicule de Formule 1.
 */
public class Vehicule implements Serializable {

    private static final long serialVersionUID = 2L;

    private int id;
    private String modele;
    private String constructeur;
    private int puissance;
    private double poids;
    private String typeMoteur;
    private int anneeFabrication;
    private double cylindree;
    private String transmission;

    // -------------------------------------------------------------------------
    // Constructeurs
    // -------------------------------------------------------------------------

    public Vehicule() {}

    public Vehicule(int id, String modele, String constructeur, int puissance,
                    double poids, String typeMoteur, int anneeFabrication,
                    double cylindree, String transmission) {
        this.id = id;
        this.modele = modele;
        this.constructeur = constructeur;
        this.puissance = puissance;
        this.poids = poids;
        this.typeMoteur = typeMoteur;
        this.anneeFabrication = anneeFabrication;
        this.cylindree = cylindree;
        this.transmission = transmission;
    }

    // -------------------------------------------------------------------------
    // Validation
    // -------------------------------------------------------------------------

    /**
     * Valide les données du véhicule et retourne la liste des erreurs détectées.
     *
     * @return liste de messages d'erreur, vide si l'objet est valide
     */
    public List<String> validate() {
        List<String> erreurs = new ArrayList<>();

        if (id <= 0)
            erreurs.add("L'identifiant du véhicule doit être un entier positif (valeur : " + id + ")");
        if (modele == null || modele.trim().isEmpty())
            erreurs.add("Le modèle du véhicule est obligatoire");
        if (constructeur == null || constructeur.trim().isEmpty())
            erreurs.add("Le constructeur du véhicule est obligatoire");
        if (puissance < 500 || puissance > 1500)
            erreurs.add("La puissance doit être comprise entre 500 et 1500 CV (valeur : " + puissance + ")");
        if (poids < 700.0 || poids > 900.0)
            erreurs.add("Le poids du véhicule doit être compris entre 700 et 900 kg (valeur : " + poids + ")");
        if (typeMoteur == null || typeMoteur.trim().isEmpty())
            erreurs.add("Le type de moteur est obligatoire");
        if (anneeFabrication < 1950 || anneeFabrication > 2026)
            erreurs.add("L'année de fabrication doit être comprise entre 1950 et 2026 (valeur : " + anneeFabrication + ")");
        if (cylindree <= 0.0 || cylindree > 10.0)
            erreurs.add("La cylindrée doit être comprise entre 0 et 10 litres (valeur : " + cylindree + ")");
        if (transmission == null || transmission.trim().isEmpty())
            erreurs.add("Le type de transmission est obligatoire");

        return erreurs;
    }

    // -------------------------------------------------------------------------
    // Getters / Setters
    // -------------------------------------------------------------------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public String getConstructeur() { return constructeur; }
    public void setConstructeur(String constructeur) { this.constructeur = constructeur; }

    public int getPuissance() { return puissance; }
    public void setPuissance(int puissance) { this.puissance = puissance; }

    public double getPoids() { return poids; }
    public void setPoids(double poids) { this.poids = poids; }

    public String getTypeMoteur() { return typeMoteur; }
    public void setTypeMoteur(String typeMoteur) { this.typeMoteur = typeMoteur; }

    public int getAnneeFabrication() { return anneeFabrication; }
    public void setAnneeFabrication(int anneeFabrication) { this.anneeFabrication = anneeFabrication; }

    public double getCylindree() { return cylindree; }
    public void setCylindree(double cylindree) { this.cylindree = cylindree; }

    public String getTransmission() { return transmission; }
    public void setTransmission(String transmission) { this.transmission = transmission; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Vehicule{" +
                "id=" + id +
                ", modele='" + modele + '\'' +
                ", constructeur='" + constructeur + '\'' +
                ", puissance=" + puissance +
                ", poids=" + poids +
                ", typeMoteur='" + typeMoteur + '\'' +
                ", anneeFabrication=" + anneeFabrication +
                ", cylindree=" + cylindree +
                ", transmission='" + transmission + '\'' +
                '}';
    }
}
