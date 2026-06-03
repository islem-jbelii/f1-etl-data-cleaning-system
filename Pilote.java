import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant un pilote de Formule 1.
 */
public class Pilote implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String nom;
    private String prenom;
    private int age;
    private double poids;
    private String nationalite;
    private String equipe;
    private int numeroVoiture;
    private double points;
    private int victoires;
    private int anneeDebut;
    // Nouveaux attributs (12-20)
    private String licence;
    private String categorie;
    private double tempsMoyenTour;
    private double meilleurTempsTour;
    private int kmParcourus;
    private int penalites;
    private int saison;
    private String statut;
    private String langue;

    // -------------------------------------------------------------------------
    // Constructeurs
    // -------------------------------------------------------------------------

    public Pilote() {}

    public Pilote(int id, String nom, String prenom, int age, double poids,
                  String nationalite, String equipe, int numeroVoiture,
                  double points, int victoires, int anneeDebut) {
        // conserve constructeur existant en appelant le constructeur complet
        this(id, nom, prenom, age, poids, nationalite, equipe, numeroVoiture,
                points, victoires, anneeDebut,
                null, // licence
                null, // categorie
                0.0,  // tempsMoyenTour
                0.0,  // meilleurTempsTour
                0,    // kmParcourus
                0,    // penalites
                0,    // saison
                null, // statut
                null  // langue
        );
    }

    public Pilote(int id, String nom, String prenom, int age, double poids,
                  String nationalite, String equipe, int numeroVoiture,
                  double points, int victoires, int anneeDebut,
                  String licence, String categorie, double tempsMoyenTour,
                  double meilleurTempsTour, int kmParcourus, int penalites,
                  int saison, String statut, String langue) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
        this.poids = poids;
        this.nationalite = nationalite;
        this.equipe = equipe;
        this.numeroVoiture = numeroVoiture;
        this.points = points;
        this.victoires = victoires;
        this.anneeDebut = anneeDebut;

        this.licence = licence;
        this.categorie = categorie;
        this.tempsMoyenTour = tempsMoyenTour;
        this.meilleurTempsTour = meilleurTempsTour;
        this.kmParcourus = kmParcourus;
        this.penalites = penalites;
        this.saison = saison;
        this.statut = statut;
        this.langue = langue;
    }

    // -------------------------------------------------------------------------
    // Validation
    // -------------------------------------------------------------------------

    /**
     * Valide les données du pilote et retourne la liste des erreurs détectées.
     *
     * @return liste de messages d'erreur, vide si l'objet est valide
     */
    public List<String> validate() {
        List<String> erreurs = new ArrayList<>();

        if (id <= 0)
            erreurs.add("L'identifiant du pilote doit être un entier positif (valeur : " + id + ")");
        if (nom == null || nom.trim().isEmpty())
            erreurs.add("Le nom du pilote est obligatoire");
        if (prenom == null || prenom.trim().isEmpty())
            erreurs.add("Le prénom du pilote est obligatoire");
        if (age < 18 || age > 60)
            erreurs.add("L'âge du pilote doit être compris entre 18 et 60 ans (valeur : " + age + ")");
        if (poids < 50.0 || poids > 120.0)
            erreurs.add("Le poids du pilote doit être compris entre 50 et 120 kg (valeur : " + poids + ")");
        if (nationalite == null || nationalite.trim().isEmpty())
            erreurs.add("La nationalité du pilote est obligatoire");
        if (equipe == null || equipe.trim().isEmpty())
            erreurs.add("L'équipe du pilote est obligatoire");
        if (numeroVoiture < 0 || numeroVoiture > 99)
            erreurs.add("Le numéro de voiture doit être compris entre 0 et 99 (valeur : " + numeroVoiture + ")");
        if (points < 0)
            erreurs.add("Les points ne peuvent pas être négatifs (valeur : " + points + ")");
        if (victoires < 0)
            erreurs.add("Le nombre de victoires ne peut pas être négatif (valeur : " + victoires + ")");
        if (anneeDebut < 1950 || anneeDebut > 2026)
            erreurs.add("L'année de début doit être comprise entre 1950 et 2026 (valeur : " + anneeDebut + ")");

        // Validation des nouveaux champs
        if (tempsMoyenTour < 60.0 || tempsMoyenTour > 250.0)
            erreurs.add("tempsMoyenTour doit être entre 60.0 et 250.0 secondes (valeur : " + tempsMoyenTour + ")");
        if (meilleurTempsTour < 60.0 || meilleurTempsTour > 250.0)
            erreurs.add("meilleurTempsTour doit être entre 60.0 et 250.0 secondes (valeur : " + meilleurTempsTour + ")");
        if (kmParcourus < 0)
            erreurs.add("kmParcourus doit être >= 0 (valeur : " + kmParcourus + ")");
        if (penalites < 0)
            erreurs.add("penalites doit être >= 0 (valeur : " + penalites + ")");
        if (saison < 2000 || saison > 2030)
            erreurs.add("saison doit être comprise entre 2000 et 2030 (valeur : " + saison + ")");
        if (statut != null && !statut.trim().isEmpty()) {
            String s = statut.trim();
            if (!s.equals("Actif") && !s.equals("Retraité") && !s.equals("Suspendu"))
                erreurs.add("statut invalide (valeurs autorisées : Actif, Retraité, Suspendu) (valeur : " + statut + ")");
        }

        return erreurs;
    }

    // -------------------------------------------------------------------------
    // Getters / Setters
    // -------------------------------------------------------------------------

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public double getPoids() { return poids; }
    public void setPoids(double poids) { this.poids = poids; }

    public String getNationalite() { return nationalite; }
    public void setNationalite(String nationalite) { this.nationalite = nationalite; }

    public String getEquipe() { return equipe; }
    public void setEquipe(String equipe) { this.equipe = equipe; }

    public int getNumeroVoiture() { return numeroVoiture; }
    public void setNumeroVoiture(int numeroVoiture) { this.numeroVoiture = numeroVoiture; }

    public double getPoints() { return points; }
    public void setPoints(double points) { this.points = points; }

    public int getVictoires() { return victoires; }
    public void setVictoires(int victoires) { this.victoires = victoires; }

    public int getAnneeDebut() { return anneeDebut; }
    public void setAnneeDebut(int anneeDebut) { this.anneeDebut = anneeDebut; }

    // --- Getters / Setters nouveaux attributs ---
    public String getLicence() { return licence; }
    public void setLicence(String licence) { this.licence = licence; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public double getTempsMoyenTour() { return tempsMoyenTour; }
    public void setTempsMoyenTour(double tempsMoyenTour) { this.tempsMoyenTour = tempsMoyenTour; }

    public double getMeilleurTempsTour() { return meilleurTempsTour; }
    public void setMeilleurTempsTour(double meilleurTempsTour) { this.meilleurTempsTour = meilleurTempsTour; }

    public int getKmParcourus() { return kmParcourus; }
    public void setKmParcourus(int kmParcourus) { this.kmParcourus = kmParcourus; }

    public int getPenalites() { return penalites; }
    public void setPenalites(int penalites) { this.penalites = penalites; }

    public int getSaison() { return saison; }
    public void setSaison(int saison) { this.saison = saison; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getLangue() { return langue; }
    public void setLangue(String langue) { this.langue = langue; }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        return "Pilote{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", age=" + age +
                ", poids=" + poids +
                ", nationalite='" + nationalite + '\'' +
                ", equipe='" + equipe + '\'' +
                ", numeroVoiture=" + numeroVoiture +
                ", points=" + points +
                ", victoires=" + victoires +
                ", anneeDebut=" + anneeDebut +
                ", licence='" + licence + '\'' +
                ", categorie='" + categorie + '\'' +
                ", tempsMoyenTour=" + tempsMoyenTour +
                ", meilleurTempsTour=" + meilleurTempsTour +
                ", kmParcourus=" + kmParcourus +
                ", penalites=" + penalites +
                ", saison=" + saison +
                ", statut='" + statut + '\'' +
                ", langue='" + langue + '\'' +
                '}';
    }
}
