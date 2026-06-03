import java.util.*;

/**
 * Données brutes volontairement erronées pour tester le système de correction F1.
 *
 * Chaque tableau String[] suit un ordre de champs documenté en tête de liste.
 * Les erreurs introduites sont commentées inline avec le tag [ERREUR:type].
 */
public class DonneesBrutes {

    // ======================================================================
    // PILOTES
    // Champs : id, nom, prenom, age, poids, nationalite, equipe,
    //          numeroVoiture, points, victoires, anneeDebut
    // ======================================================================

    /**
     * 8 pilotes avec erreurs variées :
     * - noms en casse incohérente
     * - âges manquants ("N/A", "", "-1")
     * - poids avec unité ("kg", "lbs")
     * - nationalités en code ISO court ou long
     * - points avec virgule décimale
     * - IDs en double (1 apparaît deux fois)
     */
    public static final List<String[]> PILOTES_BRUTS = new ArrayList<>();
    static {
        //                  id    nom              prenom     age    poids      nat    equipe                 n°   points    vict  debut  licence         categorie    tempsMoyen  meilleurTemps kmParc  penalites saison  statut    langue
        PILOTES_BRUTS.add(new String[]{"1",  "VERSTAPPEN",    "max",      "26",  "67 kg",   "NED", "Red Bull Racing",    "1",  "575,5",  "57", "2015", "FIA-2015-NL-001", "Formula 1", "92.45", "91.80", "12000", "1", "2024", "Actif", "Néerlandais"});
        // statut invalide (minuscules) ajouté ci-dessous
        PILOTES_BRUTS.add(new String[]{"2",  "hamilton",      "LEWIS",    "N/A", "73.2kg",  "GBR", "mercedes",           "44", "103,0",  "103","2007", "FIA-2007-GB-044", "Formula 1", "90.10", "89.50", "25000", "2", "2024", "actif", "Anglais"});
        PILOTES_BRUTS.add(new String[]{"3",  "LeCLeRc",       "charles",  "26",  "68 lbs",  "MON", "Ferrrari",           "16", "356,0",  "6",  "2019", "FIA-2019-MO-016", "Formula 1", "91.00", "90.50", "8000", "0", "2024", "Actif", "Français"});
        PILOTES_BRUTS.add(new String[]{"4",  "NORRIS lando",  "",         "",    "70 kg",   "GBR", "mclaren",            "4",  "310,5",  "3",  "2019", "FIA-2019-GB-004", "Formula 1", "93.75", "92.80", "5000", "0", "2024", "Actif", "Anglais"});
        PILOTES_BRUTS.add(new String[]{"1",  "perez",         "Sergio",   "34",  "63,5 kg", "MEX", "Red bull",           "11", "-20",    "9",  "2011", "FIA-2011-MX-011", "Formula 1", "95.00", "94.00", "14000", "3", "2024", "Actif", "Espagnol"});  // [ERREUR: id doublon, points négatifs]
        // tempsMoyenTour absurde (negatif) ajouté ci-dessous
        PILOTES_BRUTS.add(new String[]{"6",  "ALOnso",        "FERNANDO", "999", "68 kg",   "ES",  "Aston Martin",       "14", "62",     "32", "1899", "FIA-1899-ES-014", "Formula 1", "-5.0", "88.00", "30000", "5", "2024", "Retraité", "Espagnol"});  // [ERREUR: age hors plage, annee invalide, tempsMoyenTour négatif]
        PILOTES_BRUTS.add(new String[]{"7",  "s@!nz",         "C@rl0s",   "29",  "66 kg",   "ESP", "Ferrrari",           "55", "200,0",  "4",  "2015", "FIA-2015-ES-055", "Formula 1", "94.5", "93.0", "9000", "0", "2024", "Actif", "Espagnol"});  // [ERREUR: caractères invalides dans nom/prenom]
        // tempsMoyenTour non numérique / points tronqués; statut invalide example 'RETRAITE' uppercase accepted? we will add another invalid 'Active'
        PILOTES_BRUTS.add(new String[]{"8",  "",              "george",   "26",  "70 kg",   "UK",  "MERCEDES",           "63", "154,",   "2",  "2022", "FIA-2022-UK-063", "Formula 1", "999", "92.00", "2000", "0", "2024", "Active", "Anglais"});  // [ERREUR: nom vide, points tronqués, tempsMoyenTour absurde, statut invalide]
    }

    // ======================================================================
    // VEHICULES
    // Champs : id, modele, constructeur, puissance, poids, typeMoteur,
    //          anneeFabrication, cylindree, transmission
    // ======================================================================

    /**
     * 5 véhicules avec erreurs :
     * - puissances avec unités mélangées ("ch", "hp", "CV", "kW")
     * - poids en tonnes ("0.8t")
     * - années invalides
     * - constructeurs mal orthographiés
     */
    public static final List<String[]> VEHICULES_BRUTS = new ArrayList<>();
    static {
        //                   id    modele        constructeur   puissance    poids     typeMoteur  annee    cylindree  transmission
        VEHICULES_BRUTS.add(new String[]{"1", "RB20",        "Red bull",   "1000ch",   "798 kg",  "V6T",   "2024",   "1.6",   "Semi-automatique"});
        VEHICULES_BRUTS.add(new String[]{"2", "W15",         "MERCEDES",   "990hp",    "800 kg",  "V6",    "2024",   "1.6",   "Semi-auto"});
        VEHICULES_BRUTS.add(new String[]{"3", "SF-24",       "Ferrrari",   "1020CV",   "0.8t",    "V6T",   "20021",  "1.6",   "8 vitesses"});  // [ERREUR: poids en tonnes, annee invalide]
        VEHICULES_BRUTS.add(new String[]{"4", "MCL38",       "mclaren",    "750 kW",   "1759lbs", "HYBRID","2024",   "1.6",   "Semi-automatique"});  // [ERREUR: kW, lbs]
        VEHICULES_BRUTS.add(new String[]{"5", "AMR24",       "aston martin","950 PS",  "798 kg",  "ice",   "203",    "0",     ""});  // [ERREUR: annee invalide, cylindree=0, transmission vide]
    }

    // ======================================================================
    // COURSES
    // Champs : id, nomGrandPrix, circuit, date, nombreTours, vainqueur, tempsTotal
    // ======================================================================

    /**
     * 5 courses avec erreurs :
     * - dates en formats variés (dd/MM/yyyy, yyyy.MM.dd, MM-dd-yyyy)
     * - circuits en casse incohérente ou noms partiels
     * - vainqueurs en alias (VER, Max, 33)
     * - temps totaux avec unités ou invalides
     */
    public static final List<String[]> COURSES_BRUTES = new ArrayList<>();
    static {
        //                  id    nomGP                       circuit                   date          tours  vainqueur  tempsTotal
        COURSES_BRUTES.add(new String[]{"1", "Grand Prix de Monaco",     "MONACO grand prix",      "15/03/2024", "78",  "VER",  "5580.5"});   // [ERREUR: circuit avec suffixe, alias pilote]
        COURSES_BRUTES.add(new String[]{"2", "Grand Prix de Bahreïn",    "bahrain",                "2024.03.02", "57",  "Max",  "5412.0"});   // [ERREUR: format date yyyy.MM.dd, alias Max]
        COURSES_BRUTES.add(new String[]{"3", "Grand Prix d'Australie",   "MELBOURNE",              "03-24-2024", "58",  "33",   "5601.3"});   // [ERREUR: format MM-dd-yyyy, alias numéro]
        COURSES_BRUTES.add(new String[]{"4", "Grand Prix d'Espagne",     "barcelona CATALUÑA",     "23.06.2024", "66",  "VER",  "-100"});     // [ERREUR: circuit avec région, temps négatif]
        COURSES_BRUTES.add(new String[]{"5", "Grand Prix de Spa",        "spa-FRANCORCHAMPS",      "28/07/2024", "44",  "hamilton", "abc"});  // [ERREUR: casse circuit, temps non numérique]
    }

    // ======================================================================
    // PIT STOPS
    // Champs : id, idPilote, tour, heure, duree, typeArret, pneumatiquesMontes
    // ======================================================================

    /**
     * 6 pit stops avec erreurs :
     * - durées avec unités textuelles ("2.3s", "2 secondes", "0.04min")
     * - heures vides ou "00:00" (format incomplet)
     * - types de pneumatiques en casse incohérente
     * - tour invalide (0 ou négatif)
     */
    public static final List<String[]> PITSTOPS_BRUTS = new ArrayList<>();
    static {
        //                   id    idPilote  tour    heure         duree          typeArret       pneumatiques
        PITSTOPS_BRUTS.add(new String[]{"1", "1",  "23",  "14:32:10",   "2.3s",          "Pneumatiques",  "SOFT"});
        PITSTOPS_BRUTS.add(new String[]{"2", "2",  "30",  "15:10:45",   "2 secondes",    "pneumatiques",  "medium"});      // [ERREUR: duree textuelle, casse]
        PITSTOPS_BRUTS.add(new String[]{"3", "3",  "41",  "",           "0.04min",        "REPARATION",    "Hard"});        // [ERREUR: heure vide, duree en minutes]
        PITSTOPS_BRUTS.add(new String[]{"4", "4",  "0",   "00:00",      "3.5",           "Ravitaillement","INTERMEDIAIRE"}); // [ERREUR: tour=0, heure format HH:mm]
        PITSTOPS_BRUTS.add(new String[]{"5", "5",  "55",  "16:05:33",   "-1.5",          "Pneumatiques",  "pluie"});       // [ERREUR: duree négative, casse]
        PITSTOPS_BRUTS.add(new String[]{"6", "99", "12",  "13:20:00",   "2 min 10 sec",  "PNEUS",         ""});            // [ERREUR: idPilote inexistant, duree textuelle, pneumatiques vide]
    }

    // ======================================================================
    // ENTRETIENS
    // Champs : id, idVehicule, typeTravaux, duree, date, technicienResponsable
    // ======================================================================

    /**
     * 4 entretiens avec erreurs :
     * - dates absentes ("", "N/A") ou au mauvais format
     * - durées en format textuel ("45min", "1h30", "90 secondes")
     * - technicien manquant
     * - idVehicule invalide (-1)
     */
    public static final List<String[]> ENTRETIENS_BRUTS = new ArrayList<>();
    static {
        //                    id    idVehicule  typeTravaux               duree        date           technicien
        ENTRETIENS_BRUTS.add(new String[]{"1", "1",  "Révision moteur",        "45min",     "15/03/2024",  "Jean Dupont"});       // [ERREUR: duree en minutes texte, date format EU]
        ENTRETIENS_BRUTS.add(new String[]{"2", "2",  "Changement boîte de vitesses", "1h30", "N/A",        "Maria Garcia"});      // [ERREUR: duree texte, date absente]
        ENTRETIENS_BRUTS.add(new String[]{"3", "-1", "Vérification freins",    "90 secondes","",           ""});                   // [ERREUR: idVehicule négatif, date vide, technicien vide]
        ENTRETIENS_BRUTS.add(new String[]{"4", "4",  "Remplacement pneumatiques","2h 15min","2024.07.20",  "Tom Baker"});         // [ERREUR: duree texte mixte, date format yyyy.MM.dd]
    }

    // ======================================================================
    // Méthode d'affichage utilitaire
    // ======================================================================

    /**
     * Affiche une liste de données brutes avec ses entêtes dans la console.
     *
     * @param titre   libellé de la section
     * @param entetes noms des colonnes
     * @param liste   données brutes
     */
    public static void afficher(String titre, String[] entetes, List<String[]> liste) {
        System.out.println("\n========== " + titre + " ==========");
        System.out.println(String.join(" | ", entetes));
        System.out.println("-".repeat(80));
        for (String[] ligne : liste) {
            System.out.println(String.join(" | ", ligne));
        }
    }

    // ======================================================================
    // Main de démonstration
    // ======================================================================

    public static void main(String[] args) {
        afficher("PILOTES BRUTS",
            new String[]{"id","nom","prenom","age","poids","nat","equipe","n°","points","vict","debut"},
            PILOTES_BRUTS);

        afficher("VEHICULES BRUTS",
            new String[]{"id","modele","constructeur","puissance","poids","moteur","annee","cylindree","transmission"},
            VEHICULES_BRUTS);

        afficher("COURSES BRUTES",
            new String[]{"id","nomGP","circuit","date","tours","vainqueur","tempsTotal"},
            COURSES_BRUTES);

        afficher("PIT STOPS BRUTS",
            new String[]{"id","idPilote","tour","heure","duree","typeArret","pneumatiques"},
            PITSTOPS_BRUTS);

        afficher("ENTRETIENS BRUTS",
            new String[]{"id","idVehicule","typeTravaux","duree","date","technicien"},
            ENTRETIENS_BRUTS);
    }
}
