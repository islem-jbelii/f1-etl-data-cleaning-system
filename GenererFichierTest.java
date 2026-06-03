import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Utilitaire de génération du fichier Excel de test "donnees_test_f1.xlsx".
 * Contient 5 onglets avec des données réalistes incluant quelques erreurs
 * volontaires pour tester ExcelImportClass + CorrectionDonnees.
 *
 * Compilation et exécution (après avoir ajouté poi-ooxml-5.2.3.jar au classpath) :
 *   javac -cp ".;lib/*" GenererFichierTest.java
 *   java  -cp ".;lib/*" GenererFichierTest
 */
public class GenererFichierTest {

    public static void main(String[] args) {
        String chemin = "donnees_test_f1.xlsx";

        try (Workbook wb = new XSSFWorkbook()) {

            // Styles
            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_RED.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font headerFontColor = wb.createFont();
            headerFontColor.setBold(true);
            headerFontColor.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFontColor);

            CellStyle numStyle = wb.createCellStyle();
            DataFormat fmt = wb.createDataFormat();
            numStyle.setDataFormat(fmt.getFormat("0.##"));

            // ── Sheet Pilotes ──────────────────────────────────────────
            Sheet pilotes = wb.createSheet("Pilotes");
            creerLigne(pilotes, 0, headerStyle,
                "id","nom","prenom","age","poids","nationalite","equipe","numero","points","victoires","anneeDebut");
            // Données : quelques erreurs volontaires
            creerLigne(pilotes, 1, null, "1","VERSTAPPEN","max","26","67 kg","NED","Red Bull Racing","1","575,5","57","2015");
            creerLigne(pilotes, 2, null, "2","hamilton","LEWIS","N/A","73.2kg","GBR","mercedes","44","103,0","103","2007");
            creerLigne(pilotes, 3, null, "3","LeCLeRc","charles","26","68 lbs","MON","Ferrrari","16","356,0","6","2019");
            creerLigne(pilotes, 4, null, "4","NORRIS lando","","","70 kg","GBR","mclaren","4","310,5","3","2019");
            creerLigne(pilotes, 5, null, "1","perez","Sergio","34","63,5 kg","MEX","Red bull","11","-20","9","2011");  // doublon id=1
            creerLigne(pilotes, 6, null, "6","ALOnso","FERNANDO","999","68 kg","ES","Aston Martin","14","62","32","1899");
            creerLigne(pilotes, 7, null, "7","s@!nz","C@rl0s","29","66 kg","ESP","Ferrrari","55","200,0","4","2015");
            creerLigne(pilotes, 8, null, "8","","george","26","70 kg","UK","MERCEDES","63","154,","2","2022");
            creerLigne(pilotes, 9, null, "", "", "", "", "", "", "", "", "", "", "");  // ligne vide

            autoSizeColonnes(pilotes, 11);

            // ── Sheet Vehicules ────────────────────────────────────────
            Sheet vehicules = wb.createSheet("Vehicules");
            creerLigne(vehicules, 0, headerStyle,
                "id","modele","constructeur","puissance","poids","typeMoteur","annee","cylindree","transmission");
            creerLigne(vehicules, 1, null, "1","RB20","Red bull","1000ch","798 kg","V6T","2024","1.6","Semi-automatique");
            creerLigne(vehicules, 2, null, "2","W15","MERCEDES","990hp","800 kg","V6","2024","1.6","Semi-auto");
            creerLigne(vehicules, 3, null, "3","SF-24","Ferrrari","1020CV","0.8t","V6T","20021","1.6","8 vitesses");
            creerLigne(vehicules, 4, null, "4","MCL38","mclaren","750 kW","1759lbs","HYBRID","2024","1.6","Semi-automatique");
            creerLigne(vehicules, 5, null, "5","AMR24","aston martin","950 PS","798 kg","ice","203","0","");
            autoSizeColonnes(vehicules, 9);

            // ── Sheet Courses ──────────────────────────────────────────
            Sheet courses = wb.createSheet("Courses");
            creerLigne(courses, 0, headerStyle,
                "id","nomGP","circuit","date","tours","vainqueur","tempsTotal");
            creerLigne(courses, 1, null, "1","Grand Prix de Monaco","MONACO grand prix","15/03/2024","78","VER","5580.5");
            creerLigne(courses, 2, null, "2","Grand Prix de Bahreïn","bahrain","2024.03.02","57","Max","5412.0");
            creerLigne(courses, 3, null, "3","Grand Prix d'Australie","MELBOURNE","03-24-2024","58","33","5601.3");
            creerLigne(courses, 4, null, "4","Grand Prix d'Espagne","barcelona CATALUÑA","23.06.2024","66","VER","-100");
            creerLigne(courses, 5, null, "5","Grand Prix de Spa","spa-FRANCORCHAMPS","28/07/2024","44","hamilton","abc");
            autoSizeColonnes(courses, 7);

            // ── Sheet PitStops ─────────────────────────────────────────
            Sheet pitStops = wb.createSheet("PitStops");
            creerLigne(pitStops, 0, headerStyle,
                "id","idPilote","tour","heure","duree","typeArret","pneumatiques");
            creerLigne(pitStops, 1, null, "1","1","23","14:32:10","2.3s","Pneumatiques","SOFT");
            creerLigne(pitStops, 2, null, "2","2","30","15:10:45","2 secondes","pneumatiques","medium");
            creerLigne(pitStops, 3, null, "3","3","41","","0.04min","REPARATION","Hard");
            creerLigne(pitStops, 4, null, "4","4","0","00:00","3.5","Ravitaillement","INTERMEDIAIRE");
            creerLigne(pitStops, 5, null, "5","5","55","16:05:33","-1.5","Pneumatiques","pluie");
            creerLigne(pitStops, 6, null, "6","99","12","13:20:00","2 min 10 sec","PNEUS","");
            autoSizeColonnes(pitStops, 7);

            // ── Sheet Entretiens ───────────────────────────────────────
            Sheet entretiens = wb.createSheet("Entretiens");
            creerLigne(entretiens, 0, headerStyle,
                "id","idVehicule","typeTravaux","duree","date","technicien");
            creerLigne(entretiens, 1, null, "1","1","Révision moteur","45min","15/03/2024","Jean Dupont");
            creerLigne(entretiens, 2, null, "2","2","Changement boîte de vitesses","1h30","N/A","Maria Garcia");
            creerLigne(entretiens, 3, null, "3","-1","Vérification freins","90 secondes","","");
            creerLigne(entretiens, 4, null, "4","4","Remplacement pneumatiques","2h 15min","2024.07.20","Tom Baker");
            autoSizeColonnes(entretiens, 6);

            // ── Écriture du fichier ────────────────────────────────────
            try (FileOutputStream fos = new FileOutputStream(chemin)) {
                wb.write(fos);
            }

            System.out.println("✅ Fichier généré : " + chemin);
            System.out.println("   → 5 onglets : Pilotes(8 lignes) | Vehicules(5) | Courses(5) | PitStops(6) | Entretiens(4)");

        } catch (IOException e) {
            System.err.println("❌ Erreur génération : " + e.getMessage());
        }
    }

    /** Crée une ligne avec des valeurs String. headerStyle peut être null. */
    private static void creerLigne(Sheet sheet, int rowIdx, CellStyle style, String... valeurs) {
        Row row = sheet.createRow(rowIdx);
        for (int i = 0; i < valeurs.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(valeurs[i] != null ? valeurs[i] : "");
            if (style != null) cell.setCellStyle(style);
        }
    }

    /** Ajuste automatiquement la largeur de chaque colonne. */
    private static void autoSizeColonnes(Sheet sheet, int nbCols) {
        for (int i = 0; i < nbCols; i++) {
            sheet.autoSizeColumn(i);
            // Ajouter un peu de marge
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 512);
        }
    }
}
