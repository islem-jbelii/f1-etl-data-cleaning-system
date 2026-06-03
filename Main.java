import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.logging.*;
import java.util.stream.Collectors;

/**
 * Point d'entrée principal du système de correction de données F1.
 *
 * Pipeline :
 *  1. Initialisation du logger (console + fichier corrections_log.txt)
 *  2. Chargement des données via ExcelImportClass (fichier .xlsx)
 *  3. Application des 20 corrections via CorrectionDonnees
 *  4. Reconstruction des objets entités (Pilote, Vehicule, Course, PitStop, Entretien)
 *  5. Validation post-correction via validate()
 *  6. Affichage du rapport console formaté + KPIs qualité
 *  7. Export JSON dans donnees_corrigees.json
 */
public class Main {

    // -----------------------------------------------------------------------
    // Logger partagé
    // -----------------------------------------------------------------------
    private static final Logger LOGGER = Logger.getLogger("F1CorrectionSystem");

    /** Chemin par défaut du fichier Excel source */
    private static final String FICHIER_EXCEL_DEFAUT = "donnees_test_f1.xlsx";

    // -----------------------------------------------------------------------
    // Compteurs globaux
    // -----------------------------------------------------------------------
    private static int totalCorrections = 0;
    private static int totalDoublons    = 0;  // doublons détectés sur tous les sheets

    public static void main(String[] args) {
        // Chemin du fichier Excel : argument CLI ou valeur par défaut
        String cheminExcel = (args.length > 0) ? args[0] : FICHIER_EXCEL_DEFAUT;

        // === 1. Initialisation du logger =====================================
        setupLogger();
        LOGGER.info("=== Démarrage du système de correction F1 ===");

        // === 2. Exécuter pipeline ETL via ETLProcessingClass ==================
        ETLProcessingClass etlProcessor = new ETLProcessingClass();
        etlProcessor.executerPipeline(cheminExcel, "output");

        LOGGER.info("=== Fin du traitement F1 ===");
    }

    // =======================================================================
    // Conteneur de résultat
    // =======================================================================

    /** Contient la liste d'objets corrigés + compteurs pour le rapport. */
    private static class ResultatCorrection<T> {
        final List<T> objets;
        final int nbCorrigesAvecErreurs;   // objets qui avaient ≥1 erreur avant correction
        final int nbErreursTotales;         // somme des erreurs détectées sur les bruts
        final int total;

        ResultatCorrection(List<T> objets, int nbCorrigesAvecErreurs,
                           int nbErreursTotales, int total) {
            this.objets = objets;
            this.nbCorrigesAvecErreurs = nbCorrigesAvecErreurs;
            this.nbErreursTotales = nbErreursTotales;
            this.total = total;
        }
    }

    // =======================================================================
    // 3-4a. Correction des PILOTES
    // =======================================================================

    private static ResultatCorrection<Pilote> corrigerPilotes(CorrectionDonnees cd,
                                                               List<String[]> lignes) {
        LOGGER.info("--- Correction des pilotes ---");
        List<Pilote> pilotes = new ArrayList<>();
        int erreursTotales = 0;
        int nbAvecErreurs  = 0;

        // Dédoublonnage des IDs en amont
        List<Integer> ids = lignes.stream()
                .map(r -> parseIntSafe(r[0], -1))
                .collect(Collectors.toList());
        cd.supprimerDoublonId(ids);  // loggue les doublons

        Set<Integer> idVus = new LinkedHashSet<>();

        for (String[] r : lignes) {
            int idBrut = parseIntSafe(r[0], -1);

            // Ignorer les doublons
            if (!idVus.add(idBrut)) {
                LOGGER.warning("[DOUBLON] Pilote id=" + idBrut + " déjà traité — ligne ignorée");
                erreursTotales++;
                totalDoublons++;
                continue;
            }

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
            erreursTotales += errs.size();
            if (!errs.isEmpty()) {
                nbAvecErreurs++;
                errs.forEach(e -> LOGGER.warning("[VALIDATION][Pilote id=" + idBrut + "] " + e));
            }
            pilotes.add(p);
            totalCorrections++;
        }
        return new ResultatCorrection<>(pilotes, nbAvecErreurs, erreursTotales, lignes.size());
    }

    // =======================================================================
    // 3-4b. Correction des VEHICULES
    // =======================================================================

    private static ResultatCorrection<Vehicule> corrigerVehicules(CorrectionDonnees cd,
                                                                    List<String[]> lignes) {
        LOGGER.info("--- Correction des véhicules ---");
        List<Vehicule> vehicules = new ArrayList<>();
        int erreursTotales = 0;
        int nbAvecErreurs  = 0;

        for (String[] r : lignes) {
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
            erreursTotales += errs.size();
            if (!errs.isEmpty()) {
                nbAvecErreurs++;
                errs.forEach(e -> LOGGER.warning("[VALIDATION][Vehicule id=" + id + "] " + e));
            }
            vehicules.add(v);
            totalCorrections++;
        }
        return new ResultatCorrection<>(vehicules, nbAvecErreurs, erreursTotales, lignes.size());
    }

    // =======================================================================
    // 3-4c. Correction des COURSES
    // =======================================================================

    private static ResultatCorrection<Course> corrigerCourses(CorrectionDonnees cd,
                                                               List<String[]> lignes) {
        LOGGER.info("--- Correction des courses ---");
        List<Course> courses = new ArrayList<>();
        int erreursTotales = 0;
        int nbAvecErreurs  = 0;

        Map<String, String> aliasVainqueurs = new LinkedHashMap<>();
        aliasVainqueurs.put("VER", "Verstappen"); aliasVainqueurs.put("33", "Verstappen");
        aliasVainqueurs.put("MAX", "Verstappen"); aliasVainqueurs.put("HAM", "Hamilton");
        aliasVainqueurs.put("hamilton", "Hamilton");

        for (String[] r : lignes) {
            int    id          = parseIntSafe(r[0], -1);
            String nomGP       = r[1].trim();
            String circuit     = cd.normaliserCircuit(r[2].toLowerCase());
            String date        = cd.normaliserDate(r[3]);
            int    nbTours     = cd.corrigerNombreTours(r[4]);
            String vainqueur   = cd.resoudreAliasPilote(r[5], aliasVainqueurs);
            double tempsTotal  = cd.corrigerPoints(r[6]);

            Course c = new Course(id, nomGP, circuit, date, nbTours, vainqueur, tempsTotal);

            List<String> errs = c.validate();
            erreursTotales += errs.size();
            if (!errs.isEmpty()) {
                nbAvecErreurs++;
                errs.forEach(e -> LOGGER.warning("[VALIDATION][Course id=" + id + "] " + e));
            }
            courses.add(c);
            totalCorrections++;
        }
        return new ResultatCorrection<>(courses, nbAvecErreurs, erreursTotales, lignes.size());
    }

    // =======================================================================
    // 3-4d. Correction des PIT STOPS
    // =======================================================================

    private static ResultatCorrection<PitStop> corrigerPitStops(CorrectionDonnees cd,
                                                                  List<String[]> lignes) {
        LOGGER.info("--- Correction des pit stops ---");
        List<PitStop> pitStops = new ArrayList<>();
        int erreursTotales = 0;
        int nbAvecErreurs  = 0;

        for (String[] r : lignes) {
            int    id           = parseIntSafe(r[0], -1);
            int    idPilote     = parseIntSafe(r[1], -1);
            int    tour         = cd.corrigerNombreTours(r[2]);
            String heure        = normaliserHeure(r[3]);
            double duree        = cd.normaliserDuree(r[4]);
            String typeArret    = cd.corrigerNom(r[5]);
            String pneumatiques = r[6].trim().isEmpty() ? "INCONNU" : cd.corrigerNom(r[6]);

            PitStop ps = new PitStop(id, idPilote, tour, heure, duree, typeArret, pneumatiques);

            List<String> errs = ps.validate();
            erreursTotales += errs.size();
            if (!errs.isEmpty()) {
                nbAvecErreurs++;
                errs.forEach(e -> LOGGER.warning("[VALIDATION][PitStop id=" + id + "] " + e));
            }
            pitStops.add(ps);
            totalCorrections++;
        }
        return new ResultatCorrection<>(pitStops, nbAvecErreurs, erreursTotales, lignes.size());
    }

    // =======================================================================
    // 3-4e. Correction des ENTRETIENS
    // =======================================================================

    private static ResultatCorrection<Entretien> corrigerEntretiens(CorrectionDonnees cd,
                                                                      List<String[]> lignes) {
        LOGGER.info("--- Correction des entretiens ---");
        List<Entretien> entretiens = new ArrayList<>();
        int erreursTotales = 0;
        int nbAvecErreurs  = 0;

        for (String[] r : lignes) {
            int    id          = parseIntSafe(r[0], -1);
            int    idVehicule  = parseIntSafe(r[1], -1);
            String typeTravaux = r[2].trim().isEmpty() ? "Travaux non spécifiés" : r[2];
            double dureeSecondes = cd.normaliserDuree(r[3]);
            double dureeHeures   = Math.round((dureeSecondes / 3600.0) * 100.0) / 100.0;
            String date          = cd.normaliserDate(r[4]);
            String technicien    = r[5].trim().isEmpty() ? "INCONNU" : cd.corrigerNom(r[5]);

            Entretien e = new Entretien(id, idVehicule, typeTravaux, dureeHeures, date, technicien);

            List<String> errs = e.validate();
            erreursTotales += errs.size();
            if (!errs.isEmpty()) {
                nbAvecErreurs++;
                errs.forEach(er -> LOGGER.warning("[VALIDATION][Entretien id=" + id + "] " + er));
            }
            entretiens.add(e);
            totalCorrections++;
        }
        return new ResultatCorrection<>(entretiens, nbAvecErreurs, erreursTotales, lignes.size());
    }

    // =======================================================================
    // 5. Rapport console formaté
    // =======================================================================

        private static void afficherRapport(
            ResultatCorrection<Pilote>    rP,
            ResultatCorrection<Vehicule>  rV,
            ResultatCorrection<Course>    rC,
            ResultatCorrection<PitStop>   rPS,
            ResultatCorrection<Entretien> rE,
            int totalCharge,
            int lignesVides) {

        String ligne  = "═══════════════════════════════════════";
        String tiret  = "───────────────────────────────────────";

        System.out.println("\n" + ligne);
        System.out.println("   RAPPORT DE CORRECTION F1 2024");
        System.out.println(ligne);
        System.out.printf("📊 PILOTES    : %d/%d corrigés (%d erreurs résiduelles)%n",
                rP.total - rP.nbCorrigesAvecErreurs, rP.total, rP.nbErreursTotales);
        System.out.printf("🚗 VEHICULES  : %d/%d corrigés (%d erreurs résiduelles)%n",
                rV.total - rV.nbCorrigesAvecErreurs, rV.total, rV.nbErreursTotales);
        System.out.printf("🏁 COURSES    : %d/%d corrigés (%d erreurs résiduelles)%n",
                rC.total - rC.nbCorrigesAvecErreurs, rC.total, rC.nbErreursTotales);
        System.out.printf("⏱  PIT STOPS  : %d/%d corrigés (%d erreurs résiduelles)%n",
                rPS.total - rPS.nbCorrigesAvecErreurs, rPS.total, rPS.nbErreursTotales);
        System.out.printf("🔧 ENTRETIENS : %d/%d corrigés (%d erreurs résiduelles)%n",
                rE.total - rE.nbCorrigesAvecErreurs, rE.total, rE.nbErreursTotales);
        System.out.println(tiret);
        System.out.printf("✅ TOTAL : %d corrections appliquées%n", totalCorrections);

        // KPIs additionnels demandés
        int donneesPropres = (rP.total - rP.nbCorrigesAvecErreurs)
            + (rV.total - rV.nbCorrigesAvecErreurs)
            + (rC.total - rC.nbCorrigesAvecErreurs)
            + (rPS.total - rPS.nbCorrigesAvecErreurs)
            + (rE.total - rE.nbCorrigesAvecErreurs);
        double tauxQualite = (totalCharge > 0) ? (donneesPropres * 100.0 / totalCharge) : 0.0;
        System.out.printf("🔎 Taux de qualité : %.2f%% (%d/%d)%n", tauxQualite, donneesPropres, totalCharge);
        System.out.printf("⚠️ Nombre de doublons détectés : %d%n", totalDoublons);

        System.out.println(ligne + "\n");

        // Détail des objets corrigés
        System.out.println("── Détail PILOTES ──────────────────────");
        rP.objets.forEach(System.out::println);
        System.out.println("\n── Détail VEHICULES ────────────────────");
        rV.objets.forEach(System.out::println);
        System.out.println("\n── Détail COURSES ──────────────────────");
        rC.objets.forEach(System.out::println);
        System.out.println("\n── Détail PIT STOPS ────────────────────");
        rPS.objets.forEach(System.out::println);
        System.out.println("\n── Détail ENTRETIENS ───────────────────");
        rE.objets.forEach(System.out::println);
    }

    // =======================================================================
    // 6. Export JSON (implémentation manuelle — sans dépendance externe)
    // =======================================================================

    private static void exporterJson(List<Pilote> pilotes, List<Vehicule> vehicules,
                                     List<Course> courses, List<PitStop> pitStops,
                                     List<Entretien> entretiens) {
        String chemin = "c:\\Users\\USER\\Desktop\\projet_java\\donnees_corrigees.json";
        // Force le séparateur décimal anglais dans le JSON, indépendamment de la locale JVM
        Locale.setDefault(Locale.US);
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(chemin), StandardCharsets.UTF_8))) {

            pw.println("{");
            pw.println("  \"pilotes\": [");
            for (int i = 0; i < pilotes.size(); i++) {
                Pilote p = pilotes.get(i);
                pw.printf("    {\"id\":%d,\"nom\":%s,\"prenom\":%s,\"age\":%d," +
                          "\"poids\":%.2f,\"nationalite\":%s,\"equipe\":%s," +
                          "\"numeroVoiture\":%d,\"points\":%.1f,\"victoires\":%d,\"anneeDebut\":%d}%s%n",
                    p.getId(), jsonStr(p.getNom()), jsonStr(p.getPrenom()), p.getAge(),
                    p.getPoids(), jsonStr(p.getNationalite()), jsonStr(p.getEquipe()),
                    p.getNumeroVoiture(), p.getPoints(), p.getVictoires(), p.getAnneeDebut(),
                    i < pilotes.size() - 1 ? "," : "");
            }
            pw.println("  ],");

            pw.println("  \"vehicules\": [");
            for (int i = 0; i < vehicules.size(); i++) {
                Vehicule v = vehicules.get(i);
                pw.printf("    {\"id\":%d,\"modele\":%s,\"constructeur\":%s,\"puissance\":%d," +
                          "\"poids\":%.2f,\"typeMoteur\":%s,\"anneeFabrication\":%d," +
                          "\"cylindree\":%.1f,\"transmission\":%s}%s%n",
                    v.getId(), jsonStr(v.getModele()), jsonStr(v.getConstructeur()), v.getPuissance(),
                    v.getPoids(), jsonStr(v.getTypeMoteur()), v.getAnneeFabrication(),
                    v.getCylindree(), jsonStr(v.getTransmission()),
                    i < vehicules.size() - 1 ? "," : "");
            }
            pw.println("  ],");

            pw.println("  \"courses\": [");
            for (int i = 0; i < courses.size(); i++) {
                Course c = courses.get(i);
                pw.printf("    {\"id\":%d,\"nomGrandPrix\":%s,\"circuit\":%s,\"date\":%s," +
                          "\"nombreTours\":%d,\"vainqueur\":%s,\"tempsTotal\":%.2f}%s%n",
                    c.getId(), jsonStr(c.getNomGrandPrix()), jsonStr(c.getCircuit()),
                    jsonStr(c.getDate()), c.getNombreTours(), jsonStr(c.getVainqueur()),
                    c.getTempsTotal(), i < courses.size() - 1 ? "," : "");
            }
            pw.println("  ],");

            pw.println("  \"pitStops\": [");
            for (int i = 0; i < pitStops.size(); i++) {
                PitStop ps = pitStops.get(i);
                pw.printf("    {\"id\":%d,\"idPilote\":%d,\"tour\":%d,\"heure\":%s," +
                          "\"duree\":%.2f,\"typeArret\":%s,\"pneumatiquesMontes\":%s}%s%n",
                    ps.getId(), ps.getIdPilote(), ps.getTour(), jsonStr(ps.getHeure()),
                    ps.getDuree(), jsonStr(ps.getTypeArret()), jsonStr(ps.getPneumatiquesMontes()),
                    i < pitStops.size() - 1 ? "," : "");
            }
            pw.println("  ],");

            pw.println("  \"entretiens\": [");
            for (int i = 0; i < entretiens.size(); i++) {
                Entretien e = entretiens.get(i);
                pw.printf("    {\"id\":%d,\"idVehicule\":%d,\"typeTravaux\":%s," +
                          "\"duree\":%.2f,\"date\":%s,\"technicienResponsable\":%s}%s%n",
                    e.getId(), e.getIdVehicule(), jsonStr(e.getTypeTravaux()),
                    e.getDuree(), jsonStr(e.getDate()), jsonStr(e.getTechnicienResponsable()),
                    i < entretiens.size() - 1 ? "," : "");
            }
            pw.println("  ]");
            pw.println("}");

            System.out.println("📁 Export JSON  → " + chemin);
            LOGGER.info("Export JSON terminé : " + chemin);

        } catch (IOException ex) {
            LOGGER.severe("Erreur export JSON : " + ex.getMessage());
        }
    }

    // =======================================================================
    // Initialisation du Logger (console + fichier)
    // =======================================================================

    private static void setupLogger() {
        String cheminLog = "c:\\Users\\USER\\Desktop\\projet_java\\corrections_log.txt";
        try {
            // Supprime les handlers par défaut
            Logger root = Logger.getLogger("");
            for (Handler h : root.getHandlers()) root.removeHandler(h);

            // Handler console
            ConsoleHandler console = new ConsoleHandler();
            console.setLevel(Level.ALL);
            console.setFormatter(new SimpleFormatter() {
                @Override public String format(LogRecord r) {
                    return String.format("[%s] %s%n",
                            r.getLevel().getName(), r.getMessage());
                }
            });

            // Handler fichier
            FileHandler fichier = new FileHandler(cheminLog, false);
            fichier.setLevel(Level.ALL);
            fichier.setEncoding("UTF-8");
            fichier.setFormatter(new SimpleFormatter() {
                @Override public String format(LogRecord r) {
                    return String.format("[%tF %tT][%s] %s%n",
                            r.getMillis(), r.getMillis(),
                            r.getLevel().getName(), r.getMessage());
                }
            });

            LOGGER.setLevel(Level.ALL);
            LOGGER.addHandler(console);
            LOGGER.addHandler(fichier);
            LOGGER.setUseParentHandlers(false);

            System.out.println("📋 Log fichier  → " + cheminLog);

        } catch (IOException ex) {
            System.err.println("Impossible d'initialiser le fichier de log : " + ex.getMessage());
        }
    }

    // =======================================================================
    // Utilitaires
    // =======================================================================

    /** Parse un entier ou retourne la valeur par défaut. */
    private static int parseIntSafe(String s, int defaut) {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException | NullPointerException e) { return defaut; }
    }

    /** Parse un double ou retourne la valeur par défaut. */
    private static double parseDoubleSafe(String s, double defaut) {
        try { return Double.parseDouble(s.trim().replace(',', '.')); }
        catch (NumberFormatException | NullPointerException e) { return defaut; }
    }

    /**
     * Normalise une heure vers HH:mm:ss.
     * Gère : "", "HH:mm" → "HH:mm:00", "HH:mm:ss" inchangé.
     */
    private static String normaliserHeure(String heure) {
        if (heure == null || heure.trim().isEmpty()) return "00:00:00";
        String h = heure.trim();
        if (h.matches("\\d{2}:\\d{2}"))        return h + ":00";
        if (h.matches("\\d{2}:\\d{2}:\\d{2}")) return h;
        return "00:00:00";
    }

    /** Échappement JSON minimal pour les chaînes. */
    private static String jsonStr(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\")
                       .replace("\"", "\\\"")
                       .replace("\n", "\\n")
                       .replace("\r", "\\r") + "\"";
    }
}
