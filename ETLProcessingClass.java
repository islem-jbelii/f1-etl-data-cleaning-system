import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class ETLProcessingClass {

    private static final Logger LOGGER = Logger.getLogger(ETLProcessingClass.class.getName());

    // Raw data loaded from Excel
    private List<String[]> lignesPilotes    = new ArrayList<>();
    private List<String[]> lignesVehicules  = new ArrayList<>();
    private List<String[]> lignesCourses    = new ArrayList<>();
    private List<String[]> lignesPitStops   = new ArrayList<>();
    private List<String[]> lignesEntretiens = new ArrayList<>();

    // Corrected objects
    private List<Pilote>    pilotesCorriges    = new ArrayList<>();
    private List<Vehicule>  vehiculesCorriges  = new ArrayList<>();
    private List<Course>    coursesCorriges    = new ArrayList<>();
    private List<PitStop>   pitStopsCorriges   = new ArrayList<>();
    private List<Entretien> entretiensCorriges = new ArrayList<>();

    // Import statistics
    private Map<String,Integer> statsImport = new LinkedHashMap<>();

    // Transform counters
    private int totalCorrections = 0;
    private int totalErreurs = 0;
    private int totalDoublons = 0;

    // Erreurs par catégorie
    private final Map<String,Integer> erreursParCategorie = new LinkedHashMap<>();

    public ETLProcessingClass() {
        // initialize erreurs categories
        erreursParCategorie.put("Pilotes", 0);
        erreursParCategorie.put("Vehicules", 0);
        erreursParCategorie.put("Courses", 0);
        erreursParCategorie.put("PitStops", 0);
        erreursParCategorie.put("Entretiens", 0);
    }

    // ------------------------- 1. EXTRACT ------------------------------
    public void extract(String cheminExcel) {
        ExcelImportClass etl = new ExcelImportClass();
        this.lignesPilotes    = etl.importerPilotes(cheminExcel);
        this.lignesVehicules  = etl.importerVehicules(cheminExcel);
        this.lignesCourses    = etl.importerCourses(cheminExcel);
        this.lignesPitStops   = etl.importerPitStops(cheminExcel);
        this.lignesEntretiens = etl.importerEntretiens(cheminExcel);

        this.statsImport = etl.getStatistiquesImport().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a,b)->b, LinkedHashMap::new));

        System.out.println("[ETL][EXTRACT] Sheet Pilotes : " + this.lignesPilotes.size() + " lignes");
        System.out.println("[ETL][EXTRACT] Sheet Vehicules : " + this.lignesVehicules.size() + " lignes");
        System.out.println("[ETL][EXTRACT] Sheet Courses : " + this.lignesCourses.size() + " lignes");
        System.out.println("[ETL][EXTRACT] Sheet PitStops : " + this.lignesPitStops.size() + " lignes");
        System.out.println("[ETL][EXTRACT] Sheet Entretiens : " + this.lignesEntretiens.size() + " lignes");

        int total = statsImport.getOrDefault("totalLignes",
                this.lignesPilotes.size() + this.lignesVehicules.size() + this.lignesCourses.size()
                        + this.lignesPitStops.size() + this.lignesEntretiens.size());
        System.out.println("[ETL][EXTRACT] Total chargé : " + total + " lignes");
    }

    // ------------------------- 2. TRANSFORM ----------------------------
    public void transform() {
        CorrectionDonnees cd = new CorrectionDonnees();

        // Pilotes
        List<Integer> idsPilotes = lignesPilotes.stream()
                .map(r -> parseIntSafe(r[0], -1)).collect(Collectors.toList());
        cd.supprimerDoublonId(idsPilotes);
        Set<Integer> vus = new LinkedHashSet<>();
        int erreursTot = 0;
        int nbAvecErr = 0;
        for (String[] r : lignesPilotes) {
            int idBrut = parseIntSafe(r[0], -1);
            if (!vus.add(idBrut)) { totalDoublons++; erreursTot++; continue; }
            String nom    = cd.corrigerNom(r[1].trim().isEmpty() ? "INCONNU" : r[1]);
            String prenom = cd.corrigerNom(r[2].trim().isEmpty() ? "INCONNU" : r[2]);
            int      age       = cd.corrigerAgeManquant(r[3]);
            double   poids     = cd.extrairePoids(r[4]);
            String   nat       = cd.normaliserNationalite(r[5]);
            String   equipe    = cd.corrigerConstructeur(r[6]);
            int      numVoit   = parseIntSafe(r[7], 0);
            double   points    = cd.corrigerPoints(r[8]);
            int      victoires = parseIntSafe(r[9], 0);
            int      annee     = cd.validerAnnee(r[10]);

            Pilote p = new Pilote(idBrut, nom, prenom, age, poids, nat,
                                  equipe, numVoit, points, victoires, annee);
            List<String> errs = p.validate();
            erreursTot += errs.size();
            if (!errs.isEmpty()) { nbAvecErr++; erreursParCategorie.merge("Pilotes", errs.size(), Integer::sum); errs.forEach(e->LOGGER.warning(e)); }
            pilotesCorriges.add(p);
            totalCorrections++;
        }

        // Vehicules
        erreursTot = 0; nbAvecErr = 0; vus.clear();
        for (String[] r : lignesVehicules) {
            int id = parseIntSafe(r[0], -1);
            if (!vus.add(id)) { totalDoublons++; erreursTot++; continue; }
            String modele       = r[1].trim().isEmpty() ? "INCONNU" : r[1].trim();
            String constructeur = cd.corrigerConstructeur(r[2]);
            int    puissance    = cd.normaliserPuissance(r[3]);
            double poids        = cd.convertirPoidsVehicule(r[4]);
            String typeMoteur   = cd.expandTypeMoteur(r[5]);
            int    annee        = cd.validerAnnee(r[6]);
            double cylindree    = parseDoubleSafe(r[7], 0.0);
            String transmission = r[8].trim().isEmpty() ? "Semi-automatique" : r[8];

            Vehicule v = new Vehicule(id, modele, constructeur, puissance,
                                      poids, typeMoteur, annee, cylindree, transmission);
            List<String> errs = v.validate();
            totalErreurs += errs.size();
            if (!errs.isEmpty()) { nbAvecErr++; erreursParCategorie.merge("Vehicules", errs.size(), Integer::sum); errs.forEach(e->LOGGER.warning(e)); }
            vehiculesCorriges.add(v);
            totalCorrections++;
        }

        // Courses
        Map<String, String> aliasVainqueurs = new LinkedHashMap<>();
        aliasVainqueurs.put("VER", "Verstappen"); aliasVainqueurs.put("33", "Verstappen");
        aliasVainqueurs.put("MAX", "Verstappen"); aliasVainqueurs.put("HAM", "Hamilton");
        aliasVainqueurs.put("hamilton", "Hamilton");

        erreursTot = 0; nbAvecErr = 0; vus.clear();
        for (String[] r : lignesCourses) {
            int id = parseIntSafe(r[0], -1);
            if (!vus.add(id)) { totalDoublons++; erreursTot++; continue; }
            String nomGP       = r[1].trim();
            String circuit     = cd.normaliserCircuit(r[2].toLowerCase());
            String date        = cd.normaliserDate(r[3]);
            int    nbTours     = cd.corrigerNombreTours(r[4]);
            String vainqueur   = cd.resoudreAliasPilote(r[5], aliasVainqueurs);
            double tempsTotal  = cd.corrigerPoints(r[6]);

            Course c = new Course(id, nomGP, circuit, date, nbTours, vainqueur, tempsTotal);
            List<String> errs = c.validate();
            totalErreurs += errs.size();
            if (!errs.isEmpty()) { nbAvecErr++; erreursParCategorie.merge("Courses", errs.size(), Integer::sum); errs.forEach(e->LOGGER.warning(e)); }
            coursesCorriges.add(c);
            totalCorrections++;
        }

        // PitStops
        erreursTot = 0; nbAvecErr = 0; vus.clear();
        for (String[] r : lignesPitStops) {
            int id = parseIntSafe(r[0], -1);
            if (!vus.add(id)) { totalDoublons++; erreursTot++; continue; }
            int    idPilote     = parseIntSafe(r[1], -1);
            int    tour         = cd.corrigerNombreTours(r[2]);
            String heure        = normaliserHeure(r[3]);
            double duree        = cd.normaliserDuree(r[4]);
            String typeArret    = cd.corrigerNom(r[5]);
            String pneumatiques = r[6].trim().isEmpty() ? "INCONNU" : cd.corrigerNom(r[6]);

            PitStop ps = new PitStop(id, idPilote, tour, heure, duree, typeArret, pneumatiques);
            List<String> errs = ps.validate();
            totalErreurs += errs.size();
            if (!errs.isEmpty()) { nbAvecErr++; erreursParCategorie.merge("PitStops", errs.size(), Integer::sum); errs.forEach(e->LOGGER.warning(e)); }
            pitStopsCorriges.add(ps);
            totalCorrections++;
        }

        // Entretiens
        erreursTot = 0; nbAvecErr = 0; vus.clear();
        for (String[] r : lignesEntretiens) {
            int id = parseIntSafe(r[0], -1);
            if (!vus.add(id)) { totalDoublons++; erreursTot++; continue; }
            int    idVehicule  = parseIntSafe(r[1], -1);
            String typeTravaux = r[2].trim().isEmpty() ? "Travaux non spécifiés" : r[2];
            double dureeSecondes = cd.normaliserDuree(r[3]);
            double dureeHeures   = Math.round((dureeSecondes / 3600.0) * 100.0) / 100.0;
            String date          = cd.normaliserDate(r[4]);
            String technicien    = r[5].trim().isEmpty() ? "INCONNU" : cd.corrigerNom(r[5]);

            Entretien e = new Entretien(id, idVehicule, typeTravaux, dureeHeures, date, technicien);
            List<String> errs = e.validate();
            totalErreurs += errs.size();
            if (!errs.isEmpty()) { nbAvecErr++; erreursParCategorie.merge("Entretiens", errs.size(), Integer::sum); errs.forEach(er->LOGGER.warning(er)); }
            entretiensCorriges.add(e);
            totalCorrections++;
        }

        System.out.println("[ETL][TRANSFORM] " + totalCorrections + " corrections appliquées");
    }

    // ------------------------- 3. LOAD ---------------------------------
    public void load(String dossierSortie) {
        // assure dossier
        File out = new File(dossierSortie);
        if (!out.exists()) out.mkdirs();

        String cheminJson = new File(out, "donnees_corrigees.json").getAbsolutePath();
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(cheminJson), StandardCharsets.UTF_8))) {
            Locale.setDefault(Locale.US);
            pw.println("{");
            writeJsonArray(pw, "pilotes", pilotesCorriges, p -> String.format("{\"id\":%d,\"nom\":%s}", p.getId(), jsonStr(p.getNom())));
            pw.println("}");
        } catch (IOException ex) {
            LOGGER.severe("Erreur export JSON : " + ex.getMessage());
        }

        // copy corrections_log.txt if exists in workspace root
        File srcLog = new File("corrections_log.txt");
        File destLog = new File(out, "corrections_log.txt");
        try {
            if (srcLog.exists()) {
                try (FileInputStream fis = new FileInputStream(srcLog);
                     FileOutputStream fos = new FileOutputStream(destLog)) {
                    byte[] buf = new byte[8192]; int r;
                    while ((r = fis.read(buf)) > 0) fos.write(buf,0,r);
                }
            } else {
                // create empty log file
                try (PrintWriter pw = new PrintWriter(destLog, "UTF-8")) { pw.println("[ETL] Pas de log source disponible"); }
            }
            System.out.println("[ETL][LOAD] Export JSON terminé");
        } catch (IOException e) {
            LOGGER.warning("Impossible d'écrire corrections_log.txt : " + e.getMessage());
        }
    }

    // ------------------------- 4. STATS --------------------------------
    public DashboardStats genererStatistiques() {
        int totalImporte = statsImport.getOrDefault("totalLignes",
                lignesPilotes.size() + lignesVehicules.size() + lignesCourses.size() + lignesPitStops.size() + lignesEntretiens.size());
        int totalPropres = (pilotesCorriges.size() - countWithErrors(pilotesCorriges))
                + (vehiculesCorriges.size() - countWithErrors(vehiculesCorriges))
                + (coursesCorriges.size() - countWithErrors(coursesCorriges))
                + (pitStopsCorriges.size() - countWithErrors(pitStopsCorriges))
                + (entretiensCorriges.size() - countWithErrors(entretiensCorriges));

        double taux = (totalImporte > 0) ? (totalPropres * 100.0 / totalImporte) : 0.0;

        DashboardStats ds = new DashboardStats();
        ds.totalImporte = totalImporte;
        ds.totalPropres = totalPropres;
        ds.totalErreurs = totalErreurs;
        ds.nbDoublons = totalDoublons;
        ds.tauxQualite = Math.round(taux * 10.0) / 10.0;
        ds.erreursParCategorie = new LinkedHashMap<>(erreursParCategorie);
        return ds;
    }

    // ------------------------- 5. EXECUTER ------------------------------
    public void executerPipeline(String cheminExcel, String dossierSortie) {
        extract(cheminExcel);
        transform();
        load(dossierSortie);
        DashboardStats s = genererStatistiques();

        String ligne = "══════════════════════════════════════";
        System.out.println(ligne);
        System.out.println("     RAPPORT ETL F1 — SYSTÈME");
        System.out.println(ligne);
        System.out.printf("Total importé    : %d lignes%n", s.totalImporte);
        System.out.printf("Données propres  : %d lignes%n", s.totalPropres);
        System.out.printf("Erreurs détect.  : %d%n", s.totalErreurs);
        System.out.printf("Doublons         : %d%n", s.nbDoublons);
        System.out.printf("Taux de qualité  : %.1f %% %n", s.tauxQualite);
        System.out.println(ligne);
    }

    // ------------------------- Helpers ---------------------------------
    private interface JsonWriter<T> { String write(T t); }

    private <T> void writeJsonArray(PrintWriter pw, String key, List<T> list, JsonWriter<T> w) {
        pw.printf("  \"%s\": [\n", key);
        for (int i=0;i<list.size();i++) {
            pw.print("    "); pw.print(w.write(list.get(i)));
            if (i < list.size()-1) pw.print(",");
            pw.println();
        }
        pw.println("  ],");
    }

    private String jsonStr(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\").replace("\"","\\\"") + "\"";
    }

    private int parseIntSafe(String s, int defaut) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return defaut; }
    }
    private double parseDoubleSafe(String s, double defaut) {
        try { return Double.parseDouble(s.trim().replace(',','.')); } catch (Exception e) { return defaut; }
    }

    private String normaliserHeure(String heure) {
        if (heure == null || heure.trim().isEmpty()) return "00:00:00";
        String h = heure.trim();
        if (h.matches("\\d{2}:\\d{2}")) return h + ":00";
        if (h.matches("\\d{2}:\\d{2}:\\d{2}")) return h;
        return "00:00:00";
    }

    private <T> int countWithErrors(List<T> list) {
        // best-effort: attempt to call 'validate' via known types
        int c = 0;
        for (T t : list) {
            try {
                List<String> errs = null;
                if (t instanceof Pilote) errs = ((Pilote) t).validate();
                else if (t instanceof Vehicule) errs = ((Vehicule) t).validate();
                else if (t instanceof Course) errs = ((Course) t).validate();
                else if (t instanceof PitStop) errs = ((PitStop) t).validate();
                else if (t instanceof Entretien) errs = ((Entretien) t).validate();
                if (errs != null && !errs.isEmpty()) c++;
            } catch (Exception ex) { /* ignore */ }
        }
        return c;
    }

    // DashboardStats interne
    public static class DashboardStats {
        public int totalImporte;
        public int totalPropres;
        public int totalErreurs;
        public int nbDoublons;
        public double tauxQualite;
        public Map<String,Integer> erreursParCategorie;
    }
}
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class ETLProcessingClass {

    private static final Logger LOGGER = Logger.getLogger("F1CorrectionSystem");

    // Raw data
    private List<String[]> lignesPilotes    = new ArrayList<>();
    private List<String[]> lignesVehicules  = new ArrayList<>();
    private List<String[]> lignesCourses    = new ArrayList<>();
    private List<String[]> lignesPitStops   = new ArrayList<>();
    private List<String[]> lignesEntretiens = new ArrayList<>();

    // Corrected objects
    private List<Pilote>    pilotesCorriges    = new ArrayList<>();
    private List<Vehicule>  vehiculesCorriges  = new ArrayList<>();
    private List<Course>    coursesCorriges    = new ArrayList<>();
    private List<PitStop>   pitStopsCorriges   = new ArrayList<>();
    private List<Entretien> entretiensCorriges = new ArrayList<>();

    // Counters
    private int totalCorrections = 0;
    private int totalDoublons     = 0;

    // Import stats
    private Map<String,Integer> importStats = new LinkedHashMap<>();

    // Transform per-entity error counts
    private Map<String,Integer> erreursParCategorie = new LinkedHashMap<>();

    public ETLProcessingClass() {
        erreursParCategorie.put("Pilotes", 0);
        erreursParCategorie.put("Vehicules", 0);
        erreursParCategorie.put("Courses", 0);
        erreursParCategorie.put("PitStops", 0);
        erreursParCategorie.put("Entretiens", 0);
    }

    // ------------------------- 1. EXTRACT -------------------------------
    public void extract(String cheminExcel) {
        ExcelImportClass etl = new ExcelImportClass();

        lignesPilotes    = etl.importerPilotes(cheminExcel);
        lignesVehicules  = etl.importerVehicules(cheminExcel);
        lignesCourses    = etl.importerCourses(cheminExcel);
        lignesPitStops   = etl.importerPitStops(cheminExcel);
        lignesEntretiens = etl.importerEntretiens(cheminExcel);

        importStats = new LinkedHashMap<>(etl.getStatistiquesImport());

        System.out.println("[ETL][EXTRACT] Sheet Pilotes : " + lignesPilotes.size() + " lignes");
        System.out.println("[ETL][EXTRACT] Sheet Vehicules : " + lignesVehicules.size() + " lignes");
        System.out.println("[ETL][EXTRACT] Sheet Courses : " + lignesCourses.size() + " lignes");
        System.out.println("[ETL][EXTRACT] Sheet PitStops : " + lignesPitStops.size() + " lignes");
        System.out.println("[ETL][EXTRACT] Sheet Entretiens : " + lignesEntretiens.size() + " lignes");

        int totalCharge = importStats.getOrDefault("totalLignes", 0);
        System.out.println("[ETL][EXTRACT] Total chargé : " + totalCharge + " lignes");
    }

    // ------------------------- 2. TRANSFORM -----------------------------
    public void transform() {
        CorrectionDonnees cd = new CorrectionDonnees();

        // Pilotes
        int erreursPilotes = 0;
        int nbAvecErreursP  = 0;
        List<Integer> idsPilotes = lignesPilotes.stream().map(r -> parseIntSafe(r[0], -1)).collect(Collectors.toList());
        cd.supprimerDoublonId(idsPilotes);
        Set<Integer> idVus = new LinkedHashSet<>();
        for (String[] r : lignesPilotes) {
            int idBrut = parseIntSafe(r[0], -1);
            if (!idVus.add(idBrut)) { totalDoublons++; erreursPilotes++; continue; }
            String nom    = cd.corrigerNom(r[1].trim().isEmpty() ? "INCONNU" : r[1]);
            String prenom = cd.corrigerNom(r[2].trim().isEmpty() ? "INCONNU" : r[2]);
            int      age       = cd.corrigerAgeManquant(r[3]);
            double   poids     = cd.extrairePoids(r[4]);
            String   nat       = cd.normaliserNationalite(r[5]);
            String   equipe    = cd.corrigerConstructeur(r[6]);
            int      numVoit   = parseIntSafe(r[7], 0);
            double   points    = cd.corrigerPoints(r[8]);
            int      victoires = parseIntSafe(r[9], 0);
            int      annee     = cd.validerAnnee(r[10]);

            Pilote p = new Pilote(idBrut, nom, prenom, age, poids, nat,
                                  equipe, numVoit, points, victoires, annee);
            List<String> errs = p.validate();
            erreursPilotes += errs.size();
            if (!errs.isEmpty()) { nbAvecErreursP++; errs.forEach(e -> LOGGER.warning("[VALIDATION][Pilote id="+idBrut+"] "+e)); }
            pilotesCorriges.add(p);
            totalCorrections++;
        }
        erreursParCategorie.put("Pilotes", erreursPilotes);

        // Vehicules
        int erreursVeh = 0; int nbAvecErrV = 0;
        for (String[] r : lignesVehicules) {
            int    id           = parseIntSafe(r[0], -1);
            String modele       = r[1].trim().isEmpty() ? "INCONNU" : r[1].trim();
            String constructeur = cd.corrigerConstructeur(r[2]);
            int    puissance    = cd.normaliserPuissance(r[3]);
            double poids        = cd.convertirPoidsVehicule(r[4]);
            String typeMoteur   = cd.expandTypeMoteur(r[5]);
            int    annee        = cd.validerAnnee(r[6]);
            double cylindree    = parseDoubleSafe(r[7], 0.0);
            String transmission = r[8].trim().isEmpty() ? "Semi-automatique" : r[8];

            Vehicule v = new Vehicule(id, modele, constructeur, puissance,
                                      poids, typeMoteur, annee, cylindree, transmission);
            List<String> errs = v.validate();
            erreursVeh += errs.size();
            if (!errs.isEmpty()) { nbAvecErrV++; errs.forEach(e -> LOGGER.warning("[VALIDATION][Vehicule id="+id+"] "+e)); }
            vehiculesCorriges.add(v);
            totalCorrections++;
        }
        erreursParCategorie.put("Vehicules", erreursVeh);

        // Courses
        int erreursCourses = 0; int nbAvecErrC = 0;
        Map<String, String> aliasVainqueurs = new LinkedHashMap<>();
        aliasVainqueurs.put("VER", "Verstappen"); aliasVainqueurs.put("33", "Verstappen");
        aliasVainqueurs.put("MAX", "Verstappen"); aliasVainqueurs.put("HAM", "Hamilton");
        aliasVainqueurs.put("hamilton", "Hamilton");
        for (String[] r : lignesCourses) {
            int    id          = parseIntSafe(r[0], -1);
            String nomGP       = r[1].trim();
            String circuit     = cd.normaliserCircuit(r[2].toLowerCase());
            String date        = cd.normaliserDate(r[3]);
            int    nbTours     = cd.corrigerNombreTours(r[4]);
            String vainqueur   = cd.resoudreAliasPilote(r[5], aliasVainqueurs);
            double tempsTotal  = cd.corrigerPoints(r[6]);

            Course c = new Course(id, nomGP, circuit, date, nbTours, vainqueur, tempsTotal);
            List<String> errs = c.validate();
            erreursCourses += errs.size();
            if (!errs.isEmpty()) { nbAvecErrC++; errs.forEach(e -> LOGGER.warning("[VALIDATION][Course id="+id+"] "+e)); }
            coursesCorriges.add(c);
            totalCorrections++;
        }
        erreursParCategorie.put("Courses", erreursCourses);

        // PitStops
        int erreursPS = 0; int nbAvecErrPS = 0;
        for (String[] r : lignesPitStops) {
            int    id           = parseIntSafe(r[0], -1);
            int    idPilote     = parseIntSafe(r[1], -1);
            int    tour         = cd.corrigerNombreTours(r[2]);
            String heure        = normaliserHeure(r[3]);
            double duree        = cd.normaliserDuree(r[4]);
            String typeArret    = cd.corrigerNom(r[5]);
            String pneumatiques = r[6].trim().isEmpty() ? "INCONNU" : cd.corrigerNom(r[6]);

            PitStop ps = new PitStop(id, idPilote, tour, heure, duree, typeArret, pneumatiques);
            List<String> errs = ps.validate();
            erreursPS += errs.size();
            if (!errs.isEmpty()) { nbAvecErrPS++; errs.forEach(e -> LOGGER.warning("[VALIDATION][PitStop id="+id+"] "+e)); }
            pitStopsCorriges.add(ps);
            totalCorrections++;
        }
        erreursParCategorie.put("PitStops", erreursPS);

        // Entretiens
        int erreursEnt = 0; int nbAvecErrE = 0;
        for (String[] r : lignesEntretiens) {
            int    id          = parseIntSafe(r[0], -1);
            int    idVehicule  = parseIntSafe(r[1], -1);
            String typeTravaux = r[2].trim().isEmpty() ? "Travaux non spécifiés" : r[2];
            double dureeSecondes = cd.normaliserDuree(r[3]);
            double dureeHeures   = Math.round((dureeSecondes / 3600.0) * 100.0) / 100.0;
            String date          = cd.normaliserDate(r[4]);
            String technicien    = r[5].trim().isEmpty() ? "INCONNU" : cd.corrigerNom(r[5]);

            Entretien e = new Entretien(id, idVehicule, typeTravaux, dureeHeures, date, technicien);
            List<String> errs = e.validate();
            erreursEnt += errs.size();
            if (!errs.isEmpty()) { nbAvecErrE++; errs.forEach(er -> LOGGER.warning("[VALIDATION][Entretien id="+id+"] "+er)); }
            entretiensCorriges.add(e);
            totalCorrections++;
        }
        erreursParCategorie.put("Entretiens", erreursEnt);

        System.out.println("[ETL][TRANSFORM] " + totalCorrections + " corrections appliquées");
    }

    // ------------------------- 3. LOAD ----------------------------------
    public void load(String dossierSortie) {
        try {
            Path out = Paths.get(dossierSortie);
            if (!Files.exists(out)) Files.createDirectories(out);

            // Export JSON
            Path json = out.resolve("donnees_corrigees.json");
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(json.toFile()), StandardCharsets.UTF_8))) {
                pw.println("{");
                pw.println("  \"pilotes\": [");
                for (int i = 0; i < pilotesCorriges.size(); i++) {
                    Pilote p = pilotesCorriges.get(i);
                    pw.printf("    {\"id\":%d,\"nom\":%s,\"prenom\":%s,\"age\":%d,\"poids\":%.2f,\"nationalite\":%s,\"equipe\":%s,\"numeroVoiture\":%d,\"points\":%.1f,\"victoires\":%d,\"anneeDebut\":%d}%s%n",
                            p.getId(), jsonStr(p.getNom()), jsonStr(p.getPrenom()), p.getAge(),
                            p.getPoids(), jsonStr(p.getNationalite()), jsonStr(p.getEquipe()),
                            p.getNumeroVoiture(), p.getPoints(), p.getVictoires(), p.getAnneeDebut(),
                            i < pilotesCorriges.size() - 1 ? "," : "");
                }
                pw.println("  ],");

                pw.println("  \"vehicules\": [");
                for (int i = 0; i < vehiculesCorriges.size(); i++) {
                    Vehicule v = vehiculesCorriges.get(i);
                    pw.printf("    {\"id\":%d,\"modele\":%s,\"constructeur\":%s,\"puissance\":%d,\"poids\":%.2f,\"typeMoteur\":%s,\"anneeFabrication\":%d,\"cylindree\":%.1f,\"transmission\":%s}%s%n",
                            v.getId(), jsonStr(v.getModele()), jsonStr(v.getConstructeur()), v.getPuissance(),
                            v.getPoids(), jsonStr(v.getTypeMoteur()), v.getAnneeFabrication(),
                            v.getCylindree(), jsonStr(v.getTransmission()),
                            i < vehiculesCorriges.size() - 1 ? "," : "");
                }
                pw.println("  ],");

                pw.println("  \"courses\": [");
                for (int i = 0; i < coursesCorriges.size(); i++) {
                    Course c = coursesCorriges.get(i);
                    pw.printf("    {\"id\":%d,\"nomGrandPrix\":%s,\"circuit\":%s,\"date\":%s,\"nombreTours\":%d,\"vainqueur\":%s,\"tempsTotal\":%.2f}%s%n",
                            c.getId(), jsonStr(c.getNomGrandPrix()), jsonStr(c.getCircuit()), jsonStr(c.getDate()), c.getNombreTours(), jsonStr(c.getVainqueur()), c.getTempsTotal(), i < coursesCorriges.size() - 1 ? "," : "");
                }
                pw.println("  ],");

                pw.println("  \"pitStops\": [");
                for (int i = 0; i < pitStopsCorriges.size(); i++) {
                    PitStop ps = pitStopsCorriges.get(i);
                    pw.printf("    {\"id\":%d,\"idPilote\":%d,\"tour\":%d,\"heure\":%s,\"duree\":%.2f,\"typeArret\":%s,\"pneumatiquesMontes\":%s}%s%n",
                            ps.getId(), ps.getIdPilote(), ps.getTour(), jsonStr(ps.getHeure()), ps.getDuree(), jsonStr(ps.getTypeArret()), jsonStr(ps.getPneumatiquesMontes()), i < pitStopsCorriges.size() - 1 ? "," : "");
                }
                pw.println("  ],");

                pw.println("  \"entretiens\": [");
                for (int i = 0; i < entretiensCorriges.size(); i++) {
                    Entretien e = entretiensCorriges.get(i);
                    pw.printf("    {\"id\":%d,\"idVehicule\":%d,\"typeTravaux\":%s,\"duree\":%.2f,\"date\":%s,\"technicienResponsable\":%s}%s%n",
                            e.getId(), e.getIdVehicule(), jsonStr(e.getTypeTravaux()), e.getDuree(), jsonStr(e.getDate()), jsonStr(e.getTechnicienResponsable()), i < entretiensCorriges.size() - 1 ? "," : "");
                }
                pw.println("  ]");
                pw.println("}");
            }

            // Copy existing corrections_log.txt if present (Main.setupLogger writes to absolute path)
            Path sourceLog = Paths.get("c:", "Users", "USER", "Desktop", "projet_java", "corrections_log.txt");
            Path destLog = out.resolve("corrections_log.txt");
            if (Files.exists(sourceLog)) {
                Files.copy(sourceLog, destLog, StandardCopyOption.REPLACE_EXISTING);
            } else {
                // Create a simple log file
                List<String> lines = Arrays.asList("ETL log\n", "Export effectué\n");
                Files.write(destLog, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }

            System.out.println("[ETL][LOAD] Export JSON terminé");

        } catch (IOException ex) {
            LOGGER.severe("[ETL][LOAD] Erreur export : " + ex.getMessage());
        }
    }

    // ------------------------- 4. STATS ---------------------------------
    public DashboardStats genererStatistiques() {
        int totalImporte = importStats.getOrDefault("totalLignes", 0);
        int totalPropres = (pilotesCorriges.size() - erreursParCategorie.getOrDefault("Pilotes", 0))
                + (vehiculesCorriges.size() - erreursParCategorie.getOrDefault("Vehicules", 0))
                + (coursesCorriges.size() - erreursParCategorie.getOrDefault("Courses", 0))
                + (pitStopsCorriges.size() - erreursParCategorie.getOrDefault("PitStops", 0))
                + (entretiensCorriges.size() - erreursParCategorie.getOrDefault("Entretiens", 0));
        int totalErreurs = erreursParCategorie.values().stream().mapToInt(Integer::intValue).sum();
        int nbDoublons = totalDoublons;
        double tauxQualite = (totalImporte > 0) ? (totalPropres * 100.0 / totalImporte) : 0.0;

        DashboardStats ds = new DashboardStats(totalImporte, totalPropres, totalErreurs, nbDoublons, tauxQualite, new LinkedHashMap<>(erreursParCategorie));
        return ds;
    }

    // ------------------------- 5. EXECUTER -------------------------------
    public void executerPipeline(String cheminExcel, String dossierSortie) {
        extract(cheminExcel);
        transform();
        load(dossierSortie);

        DashboardStats s = genererStatistiques();

        System.out.println("════════════════════════════════════");
        System.out.println("     RAPPORT ETL F1 — SYSTÈME");
        System.out.println("════════════════════════════════════");
        System.out.printf("Total importé    : %d lignes%n", s.totalImporte);
        System.out.printf("Données propres  : %d lignes%n", s.totalPropres);
        System.out.printf("Erreurs détect.  : %d%n", s.totalErreurs);
        System.out.printf("Doublons         : %d%n", s.nbDoublons);
        System.out.printf("Taux de qualité  : %.1f %% %n", s.tauxQualite);
        System.out.println("════════════════════════════════════");
    }

    // ------------------------- UTILITAIRES ------------------------------
    private static int parseIntSafe(String s, int defaut) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return defaut; }
    }

    private static double parseDoubleSafe(String s, double defaut) {
        try { return Double.parseDouble(s.trim().replace(',', '.')); }
        catch (Exception e) { return defaut; }
    }

    private static String normaliserHeure(String heure) {
        if (heure == null || heure.trim().isEmpty()) return "00:00:00";
        String h = heure.trim();
        if (h.matches("\\d{2}:\\d{2}"))        return h + ":00";
        if (h.matches("\\d{2}:\\d{2}:\\d{2}")) return h;
        return "00:00:00";
    }

    private static String jsonStr(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\")
                       .replace("\"", "\\\"")
                       .replace("\n", "\\n")
                       .replace("\r", "\\r") + "\"";
    }

    // ------------------------- DashboardStats ---------------------------
    public static class DashboardStats {
        public final int totalImporte;
        public final int totalPropres;
        public final int totalErreurs;
        public final int nbDoublons;
        public final double tauxQualite;
        public final Map<String,Integer> erreursParCategorie;

        public DashboardStats(int totalImporte, int totalPropres, int totalErreurs, int nbDoublons, double tauxQualite, Map<String,Integer> erreursParCategorie) {
            this.totalImporte = totalImporte;
            this.totalPropres = totalPropres;
            this.totalErreurs = totalErreurs;
            this.nbDoublons = nbDoublons;
            this.tauxQualite = tauxQualite;
            this.erreursParCategorie = erreursParCategorie;
        }
    }
}
