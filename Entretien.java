import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un entretien technique effectué sur un véhicule de F1.
 */
public class Entretien implements Serializable {

    private static final long serialVersionUID = 5L;

    private int id;
    private int idVehicule;
    private String typeTravaux;              // Ex : "Révision moteur", "Changement boîte", "Vérification freins"
    private double duree;                    // Durée de l'entretien en heures
    private String date;                     // Format ISO : yyyy-MM-dd
    private String technicienResponsable;

    // -------------------------------------------------------------------------
    // Constructeurs
    // -------------------------------------------------------------------------

    public Entretien() {}

    public Entretien(int id, int idVehicule, String typeTravaux, double duree,
                     String date, String technicienResponsable) {
        this.id = id;
        this.idVehicule = idVehicule;
        this.typeTravaux = typeTravaux;
        this.duree = duree;
        this.date = date;
        this.technicienResponsable = technicienResponsable;
    }

    // -------------------------------------------------------------------------
    // Validation
    // -------------------------------------------------------------------------

    /**
     * Valide les données de l'entretien et retourne la liste des erreurs détectées.
     *
     * @return liste de messages d'erreur, vide si l'objet est valide
     */
    public List<String> validate() {
        List<String> erreurs = new ArrayList<>();

        if (id <= 0)
            erreurs.add("L'identifiant de l'entretien doit être un entier positif (valeur : " + id + ")");
        if (idVehicule <= 0)
            erreurs.add("L'identifiant du véhicule doit être un entier positif (valeur : " + idVehicule + ")");
        if (typeTravaux == null || typeTravaux.trim().isEmpty())
            erreurs.add("Le type de travaux est obligatoire");
        if (duree <= 0 || duree > 500)
            erreurs.add("La durée de l'entretien doit être comprise entre 0 et 500 heures (valeur : " + duree + ")");
        if (date == null || !date.matches("\\d{4}-\\d{2}-\\d{2}"))
            erreurs.add("La date doit être au format yyyy-MM-dd (valeur : " + date + ")");
        if (technicienResponsable == null || technicienResponsable.trim().isEmpty())
            erreurs.add("Le nom du technicien responsable est obligatoire");

        return erreurs;
    }

    // -------------------------------------------------------------------------
    // Getters / Setters
    // -------------------------------------------------------------------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdVehicule() { return idVehicule; }
    public void setIdVehicule(int idVehicule) { this.idVehicule = idVehicule; }

    public String getTypeTravaux() { return typeTravaux; }
    public void setTypeTravaux(String typeTravaux) { this.typeTravaux = typeTravaux; }

    public double getDuree() { return duree; }
    public void setDuree(double duree) { this.duree = duree; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTechnicienResponsable() { return technicienResponsable; }
    public void setTechnicienResponsable(String technicienResponsable) {
        this.technicienResponsable = technicienResponsable;
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Entretien{" +
                "id=" + id +
                ", idVehicule=" + idVehicule +
                ", typeTravaux='" + typeTravaux + '\'' +
                ", duree=" + duree +
                ", date='" + date + '\'' +
                ", technicienResponsable='" + technicienResponsable + '\'' +
                '}';
    }
}
