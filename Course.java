import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant une course de Formule 1 (Grand Prix).
 */
public class Course implements Serializable {

    private static final long serialVersionUID = 3L;

    private int id;
    private String nomGrandPrix;
    private String circuit;
    private String date;          // Format ISO : yyyy-MM-dd
    private int nombreTours;
    private String vainqueur;
    private double tempsTotal;    // Durée totale de la course en secondes

    // -------------------------------------------------------------------------
    // Constructeurs
    // -------------------------------------------------------------------------

    public Course() {}

    public Course(int id, String nomGrandPrix, String circuit, String date,
                  int nombreTours, String vainqueur, double tempsTotal) {
        this.id = id;
        this.nomGrandPrix = nomGrandPrix;
        this.circuit = circuit;
        this.date = date;
        this.nombreTours = nombreTours;
        this.vainqueur = vainqueur;
        this.tempsTotal = tempsTotal;
    }

    // -------------------------------------------------------------------------
    // Validation
    // -------------------------------------------------------------------------

    /**
     * Valide les données de la course et retourne la liste des erreurs détectées.
     *
     * @return liste de messages d'erreur, vide si l'objet est valide
     */
    public List<String> validate() {
        List<String> erreurs = new ArrayList<>();

        if (id <= 0)
            erreurs.add("L'identifiant de la course doit être un entier positif (valeur : " + id + ")");
        if (nomGrandPrix == null || nomGrandPrix.trim().isEmpty())
            erreurs.add("Le nom du Grand Prix est obligatoire");
        if (circuit == null || circuit.trim().isEmpty())
            erreurs.add("Le nom du circuit est obligatoire");
        if (date == null || !date.matches("\\d{4}-\\d{2}-\\d{2}"))
            erreurs.add("La date doit être au format yyyy-MM-dd (valeur : " + date + ")");
        if (nombreTours < 1 || nombreTours > 100)
            erreurs.add("Le nombre de tours doit être compris entre 1 et 100 (valeur : " + nombreTours + ")");
        if (vainqueur == null || vainqueur.trim().isEmpty())
            erreurs.add("Le nom du vainqueur est obligatoire");
        if (tempsTotal <= 0)
            erreurs.add("Le temps total de la course doit être positif (valeur : " + tempsTotal + ")");

        return erreurs;
    }

    // -------------------------------------------------------------------------
    // Getters / Setters
    // -------------------------------------------------------------------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNomGrandPrix() { return nomGrandPrix; }
    public void setNomGrandPrix(String nomGrandPrix) { this.nomGrandPrix = nomGrandPrix; }

    public String getCircuit() { return circuit; }
    public void setCircuit(String circuit) { this.circuit = circuit; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public int getNombreTours() { return nombreTours; }
    public void setNombreTours(int nombreTours) { this.nombreTours = nombreTours; }

    public String getVainqueur() { return vainqueur; }
    public void setVainqueur(String vainqueur) { this.vainqueur = vainqueur; }

    public double getTempsTotal() { return tempsTotal; }
    public void setTempsTotal(double tempsTotal) { this.tempsTotal = tempsTotal; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", nomGrandPrix='" + nomGrandPrix + '\'' +
                ", circuit='" + circuit + '\'' +
                ", date='" + date + '\'' +
                ", nombreTours=" + nombreTours +
                ", vainqueur='" + vainqueur + '\'' +
                ", tempsTotal=" + tempsTotal +
                '}';
    }
}
