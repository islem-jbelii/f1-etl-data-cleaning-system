import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un arrêt aux stands (pit stop) durant une course de F1.
 */
public class PitStop implements Serializable {

    private static final long serialVersionUID = 4L;

    private int id;
    private int idPilote;
    private int tour;
    private String heure;               // Format HH:mm:ss
    private double duree;               // Durée du pit stop en secondes
    private String typeArret;           // Ex : "Pneumatiques", "Ravitaillement", "Réparation"
    private String pneumatiquesMontes;  // Ex : "Soft", "Medium", "Hard", "Intermédiaire", "Pluie"

    // -------------------------------------------------------------------------
    // Constructeurs
    // -------------------------------------------------------------------------

    public PitStop() {}

    public PitStop(int id, int idPilote, int tour, String heure,
                   double duree, String typeArret, String pneumatiquesMontes) {
        this.id = id;
        this.idPilote = idPilote;
        this.tour = tour;
        this.heure = heure;
        this.duree = duree;
        this.typeArret = typeArret;
        this.pneumatiquesMontes = pneumatiquesMontes;
    }

    // -------------------------------------------------------------------------
    // Validation
    // -------------------------------------------------------------------------

    /**
     * Valide les données du pit stop et retourne la liste des erreurs détectées.
     *
     * @return liste de messages d'erreur, vide si l'objet est valide
     */
    public List<String> validate() {
        List<String> erreurs = new ArrayList<>();

        if (id <= 0)
            erreurs.add("L'identifiant du pit stop doit être un entier positif (valeur : " + id + ")");
        if (idPilote <= 0)
            erreurs.add("L'identifiant du pilote doit être un entier positif (valeur : " + idPilote + ")");
        if (tour < 1 || tour > 100)
            erreurs.add("Le numéro de tour doit être compris entre 1 et 100 (valeur : " + tour + ")");
        if (heure == null || !heure.matches("\\d{2}:\\d{2}:\\d{2}"))
            erreurs.add("L'heure doit être au format HH:mm:ss (valeur : " + heure + ")");
        if (duree < 1.5 || duree > 120.0)
            erreurs.add("La durée du pit stop doit être comprise entre 1.5 et 120 secondes (valeur : " + duree + ")");
        if (typeArret == null || typeArret.trim().isEmpty())
            erreurs.add("Le type d'arrêt est obligatoire");
        if (pneumatiquesMontes == null || pneumatiquesMontes.trim().isEmpty())
            erreurs.add("Le type de pneumatiques montés est obligatoire");

        return erreurs;
    }

    // -------------------------------------------------------------------------
    // Getters / Setters
    // -------------------------------------------------------------------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdPilote() { return idPilote; }
    public void setIdPilote(int idPilote) { this.idPilote = idPilote; }

    public int getTour() { return tour; }
    public void setTour(int tour) { this.tour = tour; }

    public String getHeure() { return heure; }
    public void setHeure(String heure) { this.heure = heure; }

    public double getDuree() { return duree; }
    public void setDuree(double duree) { this.duree = duree; }

    public String getTypeArret() { return typeArret; }
    public void setTypeArret(String typeArret) { this.typeArret = typeArret; }

    public String getPneumatiquesMontes() { return pneumatiquesMontes; }
    public void setPneumatiquesMontes(String pneumatiquesMontes) { this.pneumatiquesMontes = pneumatiquesMontes; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "PitStop{" +
                "id=" + id +
                ", idPilote=" + idPilote +
                ", tour=" + tour +
                ", heure='" + heure + '\'' +
                ", duree=" + duree +
                ", typeArret='" + typeArret + '\'' +
                ", pneumatiquesMontes='" + pneumatiquesMontes + '\'' +
                '}';
    }
}
