import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;
import java.util.logging.Logger;

/**
 * Classe ETL — Import de données F1 depuis un fichier Excel (.xlsx).
 *
 * Chaque méthode lit un onglet (Sheet) dédié et retourne les données
 * sous forme de List<String[]>, une entrée par ligne de données.
 *
 * Dépendance Maven requise :
 *   <dependency>
 *     <groupId>org.apache.poi</groupId>
 *     <artifactId>poi-ooxml</artifactId>
 *     <version>5.2.3</version>
 *   </dependency>
 */
public class ExcelImportClass {

    private static final Logger LOGGER = Logger.getLogger(ExcelImportClass.class.getName());

    // -----------------------------------------------------------------------
    // Noms des onglets Excel et colonnes attendues
    // -----------------------------------------------------------------------

    private static final String SHEET_PILOTES    = "Pilotes";
    private static final String SHEET_VEHICULES  = "Vehicules";
    private static final String SHEET_COURSES    = "Courses";
    private static final String SHEET_PITSTOPS   = "PitStops";
    private static final String SHEET_ENTRETIENS = "Entretiens";

    /** Colonnes attendues par onglet (utilisées pour validation + log) */
    private static final Map<String, String[]> COLONNES_ATTENDUES = new LinkedHashMap<>();
    static {
        COLONNES_ATTENDUES.put(SHEET_PILOTES,
            new String[]{"id","nom","prenom","age","poids","nationalite","equipe","numero","points","victoires","anneeDebut"});
        COLONNES_ATTENDUES.put(SHEET_VEHICULES,
            new String[]{"id","modele","constructeur","puissance","poids","typeMoteur","annee","cylindree","transmission"});
        COLONNES_ATTENDUES.put(SHEET_COURSES,
            new String[]{"id","nomGP","circuit","date","tours","vainqueur","tempsTotal"});
        COLONNES_ATTENDUES.put(SHEET_PITSTOPS,
            new String[]{"id","idPilote","tour","heure","duree","typeArret","pneumatiques"});
        COLONNES_ATTENDUES.put(SHEET_ENTRETIENS,
            new String[]{"id","idVehicule","typeTravaux","duree","date","technicien"});
    }

    // -----------------------------------------------------------------------
    // Statistiques d'import (cumulatives sur tous les appels)
    // -----------------------------------------------------------------------

    private final Map<String, Integer> stats = new LinkedHashMap<>();

    public ExcelImportClass() {
        stats.put("totalLignes",          0);
        stats.put("lignesVides",          0);
        stats.put("erreursLecture",       0);
        stats.put("lignesPilotes",        0);
        stats.put("lignesVehicules",      0);
        stats.put("lignesCourses",        0);
        stats.put("lignesPitStops",       0);
        stats.put("lignesEntretiens",     0);
    }

    // -----------------------------------------------------------------------
    // API publique — 5 méthodes d'import
    // -----------------------------------------------------------------------

    /**
     * Importe les données pilotes depuis l'onglet "Pilotes".
     * Colonnes : id, nom, prenom, age, poids, nationalite, equipe, numero,
     *            points, victoires, anneeDebut
     *
     * @param cheminFichier chemin absolu ou relatif vers le fichier .xlsx
     * @return liste de tableaux de Strings, un par ligne de données
     */
    public List<String[]> importerPilotes(String cheminFichier) {
        List<String[]> lignes = lireSheet(cheminFichier, SHEET_PILOTES);
        stats.put("lignesPilotes", stats.get("lignesPilotes") + lignes.size());
        return lignes;
    }

    /**
     * Importe les données véhicules depuis l'onglet "Vehicules".
     * Colonnes : id, modele, constructeur, puissance, poids, typeMoteur,
     *            annee, cylindree, transmission
     *
     * @param cheminFichier chemin absolu ou relatif vers le fichier .xlsx
     * @return liste de tableaux de Strings, un par ligne de données
     */
    public List<String[]> importerVehicules(String cheminFichier) {
        List<String[]> lignes = lireSheet(cheminFichier, SHEET_VEHICULES);
        stats.put("lignesVehicules", stats.get("lignesVehicules") + lignes.size());
        return lignes;
    }

    /**
     * Importe les données courses depuis l'onglet "Courses".
     * Colonnes : id, nomGP, circuit, date, tours, vainqueur, tempsTotal
     *
     * @param cheminFichier chemin absolu ou relatif vers le fichier .xlsx
     * @return liste de tableaux de Strings, un par ligne de données
     */
    public List<String[]> importerCourses(String cheminFichier) {
        List<String[]> lignes = lireSheet(cheminFichier, SHEET_COURSES);
        stats.put("lignesCourses", stats.get("lignesCourses") + lignes.size());
        return lignes;
    }

    /**
     * Importe les données pit stops depuis l'onglet "PitStops".
     * Colonnes : id, idPilote, tour, heure, duree, typeArret, pneumatiques
     *
     * @param cheminFichier chemin absolu ou relatif vers le fichier .xlsx
     * @return liste de tableaux de Strings, un par ligne de données
     */
    public List<String[]> importerPitStops(String cheminFichier) {
        List<String[]> lignes = lireSheet(cheminFichier, SHEET_PITSTOPS);
        stats.put("lignesPitStops", stats.get("lignesPitStops") + lignes.size());
        return lignes;
    }

    /**
     * Importe les données entretiens depuis l'onglet "Entretiens".
     * Colonnes : id, idVehicule, typeTravaux, duree, date, technicien
     *
     * @param cheminFichier chemin absolu ou relatif vers le fichier .xlsx
     * @return liste de tableaux de Strings, un par ligne de données
     */
    public List<String[]> importerEntretiens(String cheminFichier) {
        List<String[]> lignes = lireSheet(cheminFichier, SHEET_ENTRETIENS);
        stats.put("lignesEntretiens", stats.get("lignesEntretiens") + lignes.size());
        return lignes;
    }

    /**
     * Retourne les statistiques cumulatives de tous les imports effectués.
     *
     * @return Map contenant : totalLignes, lignesVides, erreursLecture,
     *         lignesPilotes, lignesVehicules, lignesCourses,
     *         lignesPitStops, lignesEntretiens
     */
    public Map<String, Integer> getStatistiquesImport() {
        return Collections.unmodifiableMap(stats);
    }

    // -----------------------------------------------------------------------
    // Moteur générique de lecture d'un onglet
    // -----------------------------------------------------------------------

    /**
     * Lit un onglet du fichier Excel et retourne les lignes de données
     * (hors ligne d'en-tête) sous forme de List<String[]>.
     *
     * Comportements :
     * - La première ligne est supposée être l'en-tête et est ignorée
     * - Les cellules numériques sont converties en String (sans ".0" pour les entiers)
     * - Les cellules de formule sont évaluées
     * - Les cellules null ou BLANK retournent une chaîne vide ""
     * - Les lignes entièrement vides sont comptées dans lignesVides et ignorées
     * - Chaque erreur de lecture d'une cellule est comptée dans erreursLecture
     *
     * @param cheminFichier chemin vers le fichier .xlsx
     * @param nomSheet      nom de l'onglet à lire
     * @return liste des lignes de données
     */
    private List<String[]> lireSheet(String cheminFichier, String nomSheet) {
        List<String[]> resultats = new ArrayList<>();
        String[]       colonnes  = COLONNES_ATTENDUES.getOrDefault(nomSheet, new String[]{});
        int            nbCols    = colonnes.length;

        LOGGER.info(String.format("[IMPORT] Début lecture Sheet '%s' — %d colonnes attendues", nomSheet, nbCols));

        try (FileInputStream fis      = new FileInputStream(cheminFichier);
             Workbook         workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(nomSheet);
            if (sheet == null) {
                LOGGER.warning(String.format("[IMPORT] ⚠️  Sheet '%s' introuvable dans '%s'", nomSheet, cheminFichier));
                stats.merge("erreursLecture", 1, Integer::sum);
                return resultats;
            }

            // Évaluateur de formules (pour les cellules de type FORMULA)
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

            int lignesTraitees = 0;
            int lignesVidesSheet = 0;

            for (Row row : sheet) {
                // Ignorer la première ligne (en-tête)
                if (row.getRowNum() == 0) {
                    verifierEnTete(row, colonnes, nomSheet);
                    continue;
                }

                // Lire toutes les cellules de la ligne
                String[] valeurs = new String[nbCols];
                boolean  ligneVide = true;

                for (int col = 0; col < nbCols; col++) {
                    Cell cell = row.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    String valeur = lireCellule(cell, evaluator, nomSheet, row.getRowNum(), col);
                    valeurs[col]  = valeur;
                    if (!valeur.isEmpty()) ligneVide = false;
                }

                if (ligneVide) {
                    lignesVidesSheet++;
                    stats.merge("lignesVides", 1, Integer::sum);
                    LOGGER.fine(String.format("[IMPORT] Ligne %d vide ignorée dans Sheet '%s'",
                        row.getRowNum(), nomSheet));
                    continue;
                }

                resultats.add(valeurs);
                lignesTraitees++;
            }

            stats.merge("totalLignes", lignesTraitees, Integer::sum);

            LOGGER.info(String.format(
                "[IMPORT] %d lignes importées depuis Sheet '%s' | Vides : %d",
                lignesTraitees, nomSheet, lignesVidesSheet));

        } catch (IOException e) {
            LOGGER.severe(String.format("[IMPORT] ❌ Erreur lecture fichier '%s' : %s",
                cheminFichier, e.getMessage()));
            stats.merge("erreursLecture", 1, Integer::sum);
        }

        return resultats;
    }

    // -----------------------------------------------------------------------
    // Lecture d'une cellule individuelle → String
    // -----------------------------------------------------------------------

    /**
     * Convertit une cellule Apache POI en String.
     *
     * Règles de conversion :
     * - null / BLANK → ""
     * - NUMERIC      → entier si valeur sans décimale, sinon double
     * - STRING       → valeur trimée
     * - BOOLEAN      → "true" / "false"
     * - FORMULA      → valeur calculée puis re-dispatchée
     * - ERROR        → "" + log warning
     *
     * @param cell      la cellule POI (peut être null)
     * @param evaluator évaluateur de formules du workbook
     * @param sheet     nom du sheet pour les logs
     * @param row       numéro de ligne pour les logs
     * @param col       numéro de colonne pour les logs
     * @return représentation String de la cellule
     */
    private String lireCellule(Cell cell, FormulaEvaluator evaluator,
                                String sheet, int row, int col) {
        if (cell == null) return "";

        try {
            CellType type = cell.getCellType();

            // Évaluer les formules avant de lire
            if (type == CellType.FORMULA) {
                try {
                    CellValue evaluated = evaluator.evaluate(cell);
                    type = evaluated.getCellType();
                    // Valeur numérique issue d'une formule
                    if (type == CellType.NUMERIC) {
                        return formaterNumerique(evaluated.getNumberValue());
                    }
                    if (type == CellType.STRING)  return evaluated.getStringValue().trim();
                    if (type == CellType.BOOLEAN) return String.valueOf(evaluated.getBooleanValue());
                } catch (Exception ex) {
                    LOGGER.warning(String.format(
                        "[IMPORT] Erreur évaluation formule Sheet='%s' R%dC%d : %s",
                        sheet, row, col, ex.getMessage()));
                    stats.merge("erreursLecture", 1, Integer::sum);
                    return "";
                }
            }

            switch (type) {
                case NUMERIC:
                    // POI stocke dates et nombres en NUMERIC
                    if (DateUtil.isCellDateFormatted(cell)) {
                        // Format date → ISO yyyy-MM-dd
                        java.util.Date d = cell.getDateCellValue();
                        return String.format("%tY-%<tm-%<td", d);
                    }
                    return formaterNumerique(cell.getNumericCellValue());

                case STRING:
                    return cell.getStringCellValue().trim();

                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());

                case BLANK:
                    return "";

                case ERROR:
                    LOGGER.warning(String.format(
                        "[IMPORT] Cellule en erreur Sheet='%s' R%dC%d (code=%d)",
                        sheet, row, col, cell.getErrorCellValue()));
                    stats.merge("erreursLecture", 1, Integer::sum);
                    return "";

                default:
                    return "";
            }
        } catch (Exception ex) {
            LOGGER.warning(String.format(
                "[IMPORT] Exception lecture cellule Sheet='%s' R%dC%d : %s",
                sheet, row, col, ex.getMessage()));
            stats.merge("erreursLecture", 1, Integer::sum);
            return "";
        }
    }

    // -----------------------------------------------------------------------
    // Formatage numérique : supprime le ".0" pour les entiers
    // -----------------------------------------------------------------------

    /**
     * Convertit un double en String propre :
     * - 26.0   → "26"
     * - 67.5   → "67.5"
     * - 575.5  → "575.5"
     */
    private String formaterNumerique(double valeur) {
        if (valeur == Math.floor(valeur) && !Double.isInfinite(valeur)) {
            return String.valueOf((long) valeur);
        }
        return String.valueOf(valeur);
    }

    // -----------------------------------------------------------------------
    // Vérification de l'en-tête
    // -----------------------------------------------------------------------

    /**
     * Compare la première ligne du sheet aux colonnes attendues et loggue
     * les écarts éventuels (colonne manquante, nom différent).
     */
    private void verifierEnTete(Row headerRow, String[] colonnesAttendues, String nomSheet) {
        if (headerRow == null || colonnesAttendues.length == 0) return;

        for (int i = 0; i < colonnesAttendues.length; i++) {
            Cell cell = headerRow.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
            String nomLu = (cell != null) ? cell.getStringCellValue().trim() : "";

            if (!colonnesAttendues[i].equalsIgnoreCase(nomLu)) {
                LOGGER.warning(String.format(
                    "[IMPORT] En-tête Sheet='%s' col %d : attendu='%s' trouvé='%s'",
                    nomSheet, i, colonnesAttendues[i], nomLu));
            }
        }
        LOGGER.fine(String.format("[IMPORT] En-tête Sheet '%s' vérifiée (%d colonnes)",
            nomSheet, colonnesAttendues.length));
    }

    // -----------------------------------------------------------------------
    // Main de test
    // -----------------------------------------------------------------------

    /**
     * Point d'entrée de test.
     * Lit le fichier "donnees_test_f1.xlsx" situé dans le répertoire courant
     * et affiche le nombre de lignes importées par onglet.
     *
     * Usage :
     *   java -cp ".;poi-ooxml-5.2.3.jar;poi-5.2.3.jar;poi-ooxml-schemas-5.2.3.jar;..." ExcelImportClass
     * ou avec un chemin explicite :
     *   java ... ExcelImportClass chemin/vers/donnees_test_f1.xlsx
     */
    public static void main(String[] args) {
        // Chemin du fichier Excel (argument ou valeur par défaut)
        String chemin = (args.length > 0) ? args[0] : "donnees_test_f1.xlsx";

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║  F1 ETL — Import Excel                       ║");
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.printf ("║  Fichier : %-34s ║%n", chemin);
        System.out.println("╚══════════════════════════════════════════════╝");
        System.out.println();

        ExcelImportClass importer = new ExcelImportClass();

        // ── Import des 5 onglets ──────────────────────────────────────────
        List<String[]> pilotes    = importer.importerPilotes(chemin);
        List<String[]> vehicules  = importer.importerVehicules(chemin);
        List<String[]> courses    = importer.importerCourses(chemin);
        List<String[]> pitStops   = importer.importerPitStops(chemin);
        List<String[]> entretiens = importer.importerEntretiens(chemin);

        // ── Rapport ──────────────────────────────────────────────────────
        System.out.println("┌─────────────────────────────────────────────┐");
        System.out.println("│  RAPPORT D'IMPORT                           │");
        System.out.println("├──────────────────────────────┬──────────────┤");
        System.out.printf ("│  %-28s │  %5d lignes │%n", "Sheet 'Pilotes'",    pilotes.size());
        System.out.printf ("│  %-28s │  %5d lignes │%n", "Sheet 'Vehicules'",  vehicules.size());
        System.out.printf ("│  %-28s │  %5d lignes │%n", "Sheet 'Courses'",    courses.size());
        System.out.printf ("│  %-28s │  %5d lignes │%n", "Sheet 'PitStops'",   pitStops.size());
        System.out.printf ("│  %-28s │  %5d lignes │%n", "Sheet 'Entretiens'", entretiens.size());
        System.out.println("├──────────────────────────────┴──────────────┤");

        Map<String, Integer> stats = importer.getStatistiquesImport();
        System.out.printf ("│  Total lignes importées     : %-13d │%n", stats.get("totalLignes"));
        System.out.printf ("│  Lignes vides ignorées      : %-13d │%n", stats.get("lignesVides"));
        System.out.printf ("│  Erreurs de lecture         : %-13d │%n", stats.get("erreursLecture"));
        System.out.println("└─────────────────────────────────────────────┘");
        System.out.println();

        // ── Aperçu de la première ligne de chaque dataset ────────────────
        afficherApercu("Pilotes",    pilotes,    new String[]{"id","nom","prenom","age","poids","nationalite","equipe","numero","points","victoires","anneeDebut"});
        afficherApercu("Vehicules",  vehicules,  new String[]{"id","modele","constructeur","puissance","poids","typeMoteur","annee","cylindree","transmission"});
        afficherApercu("Courses",    courses,    new String[]{"id","nomGP","circuit","date","tours","vainqueur","tempsTotal"});
        afficherApercu("PitStops",   pitStops,   new String[]{"id","idPilote","tour","heure","duree","typeArret","pneumatiques"});
        afficherApercu("Entretiens", entretiens, new String[]{"id","idVehicule","typeTravaux","duree","date","technicien"});
    }

    /** Affiche la première ligne d'un dataset importé avec les noms de colonnes. */
    private static void afficherApercu(String nom, List<String[]> data, String[] colonnes) {
        System.out.printf("── Aperçu '%s' (%d lignes) ──%n", nom, data.size());
        if (data.isEmpty()) {
            System.out.println("   (aucune donnée)");
        } else {
            String[] premiere = data.get(0);
            for (int i = 0; i < colonnes.length && i < premiere.length; i++) {
                System.out.printf("   %-18s : %s%n", colonnes[i], premiere[i]);
            }
        }
        System.out.println();
    }
}
