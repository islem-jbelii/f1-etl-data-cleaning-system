import java.util.*;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Implémentation de ICorrectionDonnees pour le système de correction
 * des données du championnat de Formule 1.
 *
 * Convention de log : [LOG][NomMéthode] Input: X | Output: Y | Statut: CORRIGÉ/INCHANGÉ
 */
public class CorrectionDonnees implements ICorrectionDonnees {

    private static final Logger LOGGER = Logger.getLogger(CorrectionDonnees.class.getName());

    private static final int    AGE_DEFAUT   = 25;
    private static final int    ANNEE_DEFAUT = 2024;
    private static final int    ANNEE_MIN    = 1950;
    private static final int    ANNEE_MAX    = 2026;

    // ------------------------------------------------------------------
    // Dictionnaires statiques
    // ------------------------------------------------------------------

    private static final Map<String, String> CONSTRUCTEURS = new LinkedHashMap<>();
    static {
        CONSTRUCTEURS.put("mercedes",           "Mercedes-AMG Petronas");
        CONSTRUCTEURS.put("mercedes-amg",       "Mercedes-AMG Petronas");
        CONSTRUCTEURS.put("red bull",           "Red Bull Racing");
        CONSTRUCTEURS.put("redbull",            "Red Bull Racing");
        CONSTRUCTEURS.put("red bull racing",    "Red Bull Racing");
        CONSTRUCTEURS.put("ferrari",            "Scuderia Ferrari");
        CONSTRUCTEURS.put("ferrrari",           "Scuderia Ferrari");
        CONSTRUCTEURS.put("scuderia ferrari",   "Scuderia Ferrari");
        CONSTRUCTEURS.put("mclaren",            "McLaren F1 Team");
        CONSTRUCTEURS.put("alpine",             "Alpine F1 Team");
        CONSTRUCTEURS.put("aston martin",       "Aston Martin Aramco");
        CONSTRUCTEURS.put("haas",               "MoneyGram Haas F1 Team");
        CONSTRUCTEURS.put("williams",           "Williams Racing");
        CONSTRUCTEURS.put("rb",                 "Visa Cash App RB");
        CONSTRUCTEURS.put("sauber",             "Stake F1 Team Kick Sauber");
        CONSTRUCTEURS.put("kick sauber",        "Stake F1 Team Kick Sauber");
    }

    private static final Map<String, String> NATIONALITES = new LinkedHashMap<>();
    static {
        NATIONALITES.put("NED",      "Néerlandais"); NATIONALITES.put("NL",   "Néerlandais");
        NATIONALITES.put("DUTCH",    "Néerlandais");
        NATIONALITES.put("GBR",      "Britannique"); NATIONALITES.put("GB",   "Britannique");
        NATIONALITES.put("UK",       "Britannique"); NATIONALITES.put("BRITISH","Britannique");
        NATIONALITES.put("MON",      "Monégasque");  NATIONALITES.put("MC",   "Monégasque");
        NATIONALITES.put("ESP",      "Espagnol");    NATIONALITES.put("ES",   "Espagnol");
        NATIONALITES.put("SPANISH",  "Espagnol");
        NATIONALITES.put("FRA",      "Français");    NATIONALITES.put("FR",   "Français");
        NATIONALITES.put("FRENCH",   "Français");
        NATIONALITES.put("DEU",      "Allemand");    NATIONALITES.put("DE",   "Allemand");
        NATIONALITES.put("GERMAN",   "Allemand");
        NATIONALITES.put("FIN",      "Finlandais");  NATIONALITES.put("FI",   "Finlandais");
        NATIONALITES.put("MEX",      "Mexicain");    NATIONALITES.put("MX",   "Mexicain");
        NATIONALITES.put("AUS",      "Australien");  NATIONALITES.put("AU",   "Australien");
        NATIONALITES.put("CAN",      "Canadien");    NATIONALITES.put("CA",   "Canadien");
        NATIONALITES.put("DEN",      "Danois");      NATIONALITES.put("DNK",  "Danois");
        NATIONALITES.put("THA",      "Thaïlandais");
        NATIONALITES.put("CHN",      "Chinois");     NATIONALITES.put("CN",   "Chinois");
    }

    private static final Map<String, String> CIRCUITS = new LinkedHashMap<>();
    static {
        CIRCUITS.put("monaco",           "Circuit de Monaco");
        CIRCUITS.put("monte carlo",      "Circuit de Monaco");
        CIRCUITS.put("spa",              "Circuit de Spa-Francorchamps");
        CIRCUITS.put("spa-francorchamps","Circuit de Spa-Francorchamps");
        CIRCUITS.put("monza",            "Autodromo Nazionale Monza");
        CIRCUITS.put("silverstone",      "Silverstone Circuit");
        CIRCUITS.put("barcelona",        "Circuit de Barcelona-Catalunya");
        CIRCUITS.put("suzuka",           "Suzuka International Racing Course");
        CIRCUITS.put("interlagos",       "Autódromo José Carlos Pace");
        CIRCUITS.put("sao paulo",        "Autódromo José Carlos Pace");
        CIRCUITS.put("abu dhabi",        "Yas Marina Circuit");
        CIRCUITS.put("yas marina",       "Yas Marina Circuit");
        CIRCUITS.put("bahrain",          "Bahrain International Circuit");
        CIRCUITS.put("melbourne",        "Albert Park Circuit");
        CIRCUITS.put("albert park",      "Albert Park Circuit");
        CIRCUITS.put("singapore",        "Marina Bay Street Circuit");
        CIRCUITS.put("marina bay",       "Marina Bay Street Circuit");
        CIRCUITS.put("baku",             "Baku City Circuit");
        CIRCUITS.put("canada",           "Circuit Gilles Villeneuve");
        CIRCUITS.put("montreal",         "Circuit Gilles Villeneuve");
        CIRCUITS.put("austin",           "Circuit of The Americas");
        CIRCUITS.put("cota",             "Circuit of The Americas");
        CIRCUITS.put("hungaroring",      "Hungaroring");
        CIRCUITS.put("budapest",         "Hungaroring");
        CIRCUITS.put("zandvoort",        "Circuit Zandvoort");
        CIRCUITS.put("mexico",           "Autodromo Hermanos Rodriguez");
        CIRCUITS.put("las vegas",        "Las Vegas Strip Circuit");
        CIRCUITS.put("miami",            "Miami International Autodrome");
        CIRCUITS.put("imola",            "Autodromo Enzo e Dino Ferrari");
        CIRCUITS.put("jeddah",           "Jeddah Corniche Circuit");
        CIRCUITS.put("losail",           "Losail International Circuit");
        CIRCUITS.put("qatar",            "Losail International Circuit");
    }

    private static final Map<String, String> TYPES_MOTEUR = new LinkedHashMap<>();
    static {
        TYPES_MOTEUR.put("V6T",    "V6 Turbo Hybride");
        TYPES_MOTEUR.put("V6",     "V6 Turbo Hybride");
        TYPES_MOTEUR.put("ICE",    "Moteur à Combustion Interne");
        TYPES_MOTEUR.put("ERS",    "Système de Récupération d'Énergie");
        TYPES_MOTEUR.put("MGU-K",  "Moteur-Générateur Unité Cinétique");
        TYPES_MOTEUR.put("MGU-H",  "Moteur-Générateur Unité Thermique");
        TYPES_MOTEUR.put("V8",     "V8 Atmosphérique");
        TYPES_MOTEUR.put("V10",    "V10 Atmosphérique");
        TYPES_MOTEUR.put("V12",    "V12 Atmosphérique");
        TYPES_MOTEUR.put("HYBRID", "Moteur Hybride Turbo");
        TYPES_MOTEUR.put("TURBO",  "Moteur Turbo");
    }

    /** Alias intégrés (complétés par le dictionnaire passé en paramètre). */
    private static final Map<String, String> ALIAS_PILOTES = new LinkedHashMap<>();
    static {
        ALIAS_PILOTES.put("VER", "Verstappen"); ALIAS_PILOTES.put("33",  "Verstappen");
        ALIAS_PILOTES.put("MAX", "Verstappen");
        ALIAS_PILOTES.put("HAM", "Hamilton");   ALIAS_PILOTES.put("44",  "Hamilton");
        ALIAS_PILOTES.put("LEC", "Leclerc");    ALIAS_PILOTES.put("16",  "Leclerc");
        ALIAS_PILOTES.put("NOR", "Norris");     ALIAS_PILOTES.put("4",   "Norris");
        ALIAS_PILOTES.put("PER", "Perez");      ALIAS_PILOTES.put("11",  "Perez");
        ALIAS_PILOTES.put("SAI", "Sainz");      ALIAS_PILOTES.put("55",  "Sainz");
        ALIAS_PILOTES.put("RUS", "Russell");    ALIAS_PILOTES.put("63",  "Russell");
        ALIAS_PILOTES.put("ALO", "Alonso");     ALIAS_PILOTES.put("14",  "Alonso");
        ALIAS_PILOTES.put("STR", "Stroll");     ALIAS_PILOTES.put("18",  "Stroll");
        ALIAS_PILOTES.put("GAS", "Gasly");      ALIAS_PILOTES.put("10",  "Gasly");
    }

    // ------------------------------------------------------------------
    // Utilitaire de log
    // ------------------------------------------------------------------

    private void log(String methode, Object input, Object output) {
        String statut = String.valueOf(input).equals(String.valueOf(output)) ? "INCHANGÉ" : "CORRIGÉ";
        LOGGER.info(String.format("[LOG][%s] Input: %s | Output: %s | Statut: %s",
                methode, input, output, statut));
    }

    // ==================================================================
    // 1. corrigerNom
    // ==================================================================
    @Override
    public String corrigerNom(String nom) {
        final String M = "corrigerNom";
        if (nom == null || nom.trim().isEmpty()) { log(M, nom, "INCONNU"); return "INCONNU"; }

        // Supprime tout sauf lettres Unicode, espaces, tirets, apostrophes
        String net = nom.trim().replaceAll("[^\\p{L}\\s'\\-]", "").replaceAll("\\s+", " ");

        // Title Case
        StringBuilder sb = new StringBuilder();
        for (String mot : net.split(" ")) {
            if (!mot.isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(Character.toUpperCase(mot.charAt(0))).append(mot.substring(1).toLowerCase());
            }
        }
        String out = sb.toString();
        log(M, nom, out);
        return out;
    }

    // ==================================================================
    // 2. corrigerAgeManquant
    // ==================================================================
    @Override
    public int corrigerAgeManquant(String age) {
        final String M = "corrigerAgeManquant";
        if (age == null || age.trim().isEmpty()) { log(M, age, AGE_DEFAUT); return AGE_DEFAUT; }
        try {
            int v = Integer.parseInt(age.trim());
            int out = (v < 16 || v > 70) ? AGE_DEFAUT : v;
            log(M, age, out);
            return out;
        } catch (NumberFormatException e) { log(M, age, AGE_DEFAUT); return AGE_DEFAUT; }
    }

    // ==================================================================
    // 3. extrairePoids
    // ==================================================================
    @Override
    public double extrairePoids(String poidsAvecUnite) {
        final String M = "extrairePoids";
        if (poidsAvecUnite == null || poidsAvecUnite.trim().isEmpty()) { log(M, poidsAvecUnite, 0.0); return 0.0; }
        Matcher m = Pattern.compile("([0-9]+(?:[.,][0-9]+)?)\\s*(kg|lbs?|livres?)?", Pattern.CASE_INSENSITIVE)
                           .matcher(poidsAvecUnite.trim());
        if (m.find()) {
            double v = Double.parseDouble(m.group(1).replace(',', '.'));
            String u = m.group(2) != null ? m.group(2).toLowerCase() : "kg";
            double out = (u.startsWith("lb") || u.startsWith("livre")) ? v * 0.453592 : v;
            out = Math.round(out * 100.0) / 100.0;
            log(M, poidsAvecUnite, out);
            return out;
        }
        log(M, poidsAvecUnite, 0.0);
        return 0.0;
    }

    // ==================================================================
    // 4. normaliserNationalite
    // ==================================================================
    @Override
    public String normaliserNationalite(String code) {
        final String M = "normaliserNationalite";
        if (code == null || code.trim().isEmpty()) { log(M, code, "INCONNU"); return "INCONNU"; }
        String out = NATIONALITES.getOrDefault(code.trim().toUpperCase(), code.trim());
        log(M, code, out);
        return out;
    }

    // ==================================================================
    // 5. corrigerPoints
    // ==================================================================
    @Override
    public double corrigerPoints(String points) {
        final String M = "corrigerPoints";
        if (points == null || points.trim().isEmpty()) { log(M, points, 0.0); return 0.0; }
        try {
            double v = Double.parseDouble(points.trim().replace(',', '.').replace(" ", ""));
            double out = v < 0 ? 0.0 : v;
            log(M, points, out);
            return out;
        } catch (NumberFormatException e) { log(M, points, 0.0); return 0.0; }
    }

    // ==================================================================
    // 6. supprimerDoublonId
    // ==================================================================
    @Override
    public List<Integer> supprimerDoublonId(List<Integer> ids) {
        final String M = "supprimerDoublonId";
        if (ids == null || ids.isEmpty()) { log(M, ids, "[]"); return new ArrayList<>(); }
        List<Integer> out = new ArrayList<>(new LinkedHashSet<>(ids));
        log(M, ids, out);
        return out;
    }

    // ==================================================================
    // 7. separerNomPrenom
    // ==================================================================
    @Override
    public String[] separerNomPrenom(String nomComplet) {
        final String M = "separerNomPrenom";
        String[] defaut = {"INCONNU", "INCONNU"};
        if (nomComplet == null || nomComplet.trim().isEmpty()) { log(M, nomComplet, Arrays.toString(defaut)); return defaut; }

        String s = nomComplet.trim();
        String[] out;
        if (s.contains(",")) {
            // Format "Nom, Prénom"
            String[] parts = s.split(",", 2);
            out = new String[]{ parts[1].trim(), parts[0].trim() };
        } else {
            // Format "Prénom Nom"
            int idx = s.lastIndexOf(' ');
            out = idx > 0
                ? new String[]{ s.substring(0, idx).trim(), s.substring(idx + 1).trim() }
                : new String[]{ s, "" };
        }
        log(M, nomComplet, Arrays.toString(out));
        return out;
    }

    // ==================================================================
    // 8. convertirTempsAuTour
    // ==================================================================
    @Override
    public double convertirTempsAuTour(String temps) {
        final String M = "convertirTempsAuTour";
        if (temps == null || temps.trim().isEmpty()) { log(M, temps, 0.0); return 0.0; }
        String s = temps.trim();
        double out = 0.0;

        // Format M:SS.mmm  (ex: "1:23.456")
        Matcher m1 = Pattern.compile("^(\\d+):(\\d{1,2})(?:[.,](\\d+))?$").matcher(s);
        if (m1.matches()) {
            int min = Integer.parseInt(m1.group(1));
            int sec = Integer.parseInt(m1.group(2));
            double ms = m1.group(3) != null ? Double.parseDouble("0." + m1.group(3)) : 0.0;
            out = min * 60.0 + sec + ms;
            log(M, temps, out); return out;
        }

        // Format H:MM:SS.mmm  (ex: "1:23:45.678")
        Matcher m2 = Pattern.compile("^(\\d+):(\\d{2}):(\\d{2})(?:[.,](\\d+))?$").matcher(s);
        if (m2.matches()) {
            int h   = Integer.parseInt(m2.group(1));
            int min = Integer.parseInt(m2.group(2));
            int sec = Integer.parseInt(m2.group(3));
            double ms = m2.group(4) != null ? Double.parseDouble("0." + m2.group(4)) : 0.0;
            out = h * 3600.0 + min * 60.0 + sec + ms;
            log(M, temps, out); return out;
        }

        // Format numérique simple avec unité optionnelle  (ex: "83.456", "83.456s")
        Matcher m3 = Pattern.compile("^([0-9]+(?:[.,][0-9]+)?)\\s*s?$", Pattern.CASE_INSENSITIVE).matcher(s);
        if (m3.matches()) {
            out = Double.parseDouble(m3.group(1).replace(',', '.'));
            log(M, temps, out); return out;
        }

        log(M, temps, out);
        return out;
    }

    // ==================================================================
    // 9. normaliserPuissance
    // ==================================================================
    @Override
    public int normaliserPuissance(String puissance) {
        final String M = "normaliserPuissance";
        if (puissance == null || puissance.trim().isEmpty()) { log(M, puissance, 0); return 0; }
        Matcher m = Pattern.compile("([0-9]+(?:[.,][0-9]+)?)\\s*(cv|ch|kw|hp|ps)?",
                Pattern.CASE_INSENSITIVE).matcher(puissance.trim());
        if (m.find()) {
            double v = Double.parseDouble(m.group(1).replace(',', '.'));
            String u = m.group(2) != null ? m.group(2).toLowerCase() : "cv";
            int out;
            if (u.equals("kw")) {
                out = (int) Math.round(v * 1.35962); // kW → CV
            } else {
                out = (int) Math.round(v); // CV, CH, HP, PS considérés équivalents
            }
            log(M, puissance, out);
            return out;
        }
        log(M, puissance, 0);
        return 0;
    }

    // ==================================================================
    // 10. validerAnnee
    // ==================================================================
    @Override
    public int validerAnnee(String annee) {
        final String M = "validerAnnee";
        if (annee == null || annee.trim().isEmpty()) { log(M, annee, ANNEE_DEFAUT); return ANNEE_DEFAUT; }
        try {
            int v = Integer.parseInt(annee.trim());
            int out = (v < ANNEE_MIN || v > ANNEE_MAX) ? ANNEE_DEFAUT : v;
            log(M, annee, out);
            return out;
        } catch (NumberFormatException e) { log(M, annee, ANNEE_DEFAUT); return ANNEE_DEFAUT; }
    }

    // ==================================================================
    // 11. corrigerConstructeur
    // ==================================================================
    @Override
    public String corrigerConstructeur(String constructeur) {
        final String M = "corrigerConstructeur";
        if (constructeur == null || constructeur.trim().isEmpty()) { log(M, constructeur, "INCONNU"); return "INCONNU"; }
        String cle = constructeur.trim().toLowerCase();
        String out = CONSTRUCTEURS.getOrDefault(cle, constructeur.trim());
        log(M, constructeur, out);
        return out;
    }

    // ==================================================================
    // 12. validerIdPilote
    // ==================================================================
    @Override
    public int validerIdPilote(int id, List<Integer> idsValides) {
        final String M = "validerIdPilote";
        if (idsValides == null || !idsValides.contains(id)) {
            log(M, id, -1);
            return -1;
        }
        log(M, id, id);
        return id;
    }

    // ==================================================================
    // 13. expandTypeMoteur
    // ==================================================================
    @Override
    public String expandTypeMoteur(String typeAbrege) {
        final String M = "expandTypeMoteur";
        if (typeAbrege == null || typeAbrege.trim().isEmpty()) { log(M, typeAbrege, "INCONNU"); return "INCONNU"; }
        String out = TYPES_MOTEUR.getOrDefault(typeAbrege.trim().toUpperCase(), typeAbrege.trim());
        log(M, typeAbrege, out);
        return out;
    }

    // ==================================================================
    // 14. convertirPoidsVehicule
    // ==================================================================
    @Override
    public double convertirPoidsVehicule(String poids) {
        final String M = "convertirPoidsVehicule";
        if (poids == null || poids.trim().isEmpty()) { log(M, poids, 0.0); return 0.0; }
        Matcher m = Pattern.compile("([0-9]+(?:[.,][0-9]+)?)\\s*(kg|lbs?|livres?|tonnes?)?",
                Pattern.CASE_INSENSITIVE).matcher(poids.trim());
        if (m.find()) {
            double v = Double.parseDouble(m.group(1).replace(',', '.'));
            String u = m.group(2) != null ? m.group(2).toLowerCase() : "kg";
            double out;
            if (u.startsWith("lb") || u.startsWith("livre")) {
                out = v * 0.453592;
            } else if (u.startsWith("tonne")) {
                out = v * 1000.0;
            } else {
                out = v;
            }
            out = Math.round(out * 100.0) / 100.0;
            log(M, poids, out);
            return out;
        }
        log(M, poids, 0.0);
        return 0.0;
    }

    // ==================================================================
    // 15. normaliserDate
    // ==================================================================
    @Override
    public String normaliserDate(String date) {
        final String M = "normaliserDate";
        final String DEFAUT = "1970-01-01";
        if (date == null || date.trim().isEmpty()) { log(M, date, DEFAUT); return DEFAUT; }
        String s = date.trim();

        // Déjà en ISO yyyy-MM-dd
        if (s.matches("\\d{4}-\\d{2}-\\d{2}")) { log(M, date, s); return s; }

        String jour = null, mois = null, annee = null;

        // dd/MM/yyyy  ou  dd-MM-yyyy  ou  dd.MM.yyyy
        Matcher m1 = Pattern.compile("^(\\d{1,2})[/\\-\\.](\\d{1,2})[/\\-\\.](\\d{4})$").matcher(s);
        if (m1.matches()) { jour = m1.group(1); mois = m1.group(2); annee = m1.group(3); }

        // MM-dd-yyyy  (format américain détecté si mois > 12 est impossible → heuristique sur position)
        // On utilise la variante explicite MM-dd-yyyy uniquement si les deux premiers chiffres > 12
        Matcher m2 = Pattern.compile("^(\\d{2})-(\\d{2})-(\\d{4})$").matcher(s);
        if (jour == null && m2.matches()) {
            int p1 = Integer.parseInt(m2.group(1));
            int p2 = Integer.parseInt(m2.group(2));
            if (p1 > 12 && p2 <= 12) {
                // p1 est forcément un jour
                jour = m2.group(1); mois = m2.group(2); annee = m2.group(3);
            } else {
                // On suppose dd-MM-yyyy par défaut (européen)
                jour = m2.group(1); mois = m2.group(2); annee = m2.group(3);
            }
        }

        // yyyy.MM.dd
        Matcher m3 = Pattern.compile("^(\\d{4})\\.(\\d{2})\\.(\\d{2})$").matcher(s);
        if (jour == null && m3.matches()) { annee = m3.group(1); mois = m3.group(2); jour = m3.group(3); }

        if (jour != null) {
            String out = String.format("%s-%02d-%02d", annee,
                    Integer.parseInt(mois), Integer.parseInt(jour));
            log(M, date, out);
            return out;
        }

        log(M, date, DEFAUT);
        return DEFAUT;
    }

    // ==================================================================
    // 16. normaliserCircuit
    // ==================================================================
    @Override
    public String normaliserCircuit(String circuit) {
        final String M = "normaliserCircuit";
        if (circuit == null || circuit.trim().isEmpty()) { log(M, circuit, "INCONNU"); return "INCONNU"; }
        String cle = circuit.trim().toLowerCase();
        String out = CIRCUITS.getOrDefault(cle, circuit.trim());
        log(M, circuit, out);
        return out;
    }

    // ==================================================================
    // 17. resoudreAliasPilote
    // ==================================================================
    @Override
    public String resoudreAliasPilote(String alias, Map<String, String> dictionnaire) {
        final String M = "resoudreAliasPilote";
        if (alias == null || alias.trim().isEmpty()) { log(M, alias, "INCONNU"); return "INCONNU"; }
        String cle = alias.trim().toUpperCase();

        // 1. Cherche dans le dictionnaire fourni en priorité
        if (dictionnaire != null) {
            for (Map.Entry<String, String> entry : dictionnaire.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(alias.trim())) {
                    log(M, alias, entry.getValue());
                    return entry.getValue();
                }
            }
        }

        // 2. Cherche dans le dictionnaire interne
        String out = ALIAS_PILOTES.getOrDefault(cle, alias.trim());
        log(M, alias, out);
        return out;
    }

    // ==================================================================
    // 18. corrigerNombreTours
    // ==================================================================
    @Override
    public int corrigerNombreTours(String tours) {
        final String M = "corrigerNombreTours";
        if (tours == null || tours.trim().isEmpty()) { log(M, tours, 0); return 0; }
        try {
            int v = Integer.parseInt(tours.trim());
            int out = v < 0 ? 0 : v;
            log(M, tours, out);
            return out;
        } catch (NumberFormatException e) { log(M, tours, 0); return 0; }
    }

    // ==================================================================
    // 19. normaliserDuree
    // ==================================================================
    @Override
    public double normaliserDuree(String duree) {
        final String M = "normaliserDuree";
        if (duree == null || duree.trim().isEmpty()) { log(M, duree, 0.0); return 0.0; }
        String s = duree.trim();
        double total = 0.0;

        // Format "1h 23min 45s" | "1h30" | "83m45s" | "0.04min" | "45min" — sous-ensembles quelconques
        // Étape 1 : heures
        Matcher mH = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*h(?:eures?)?", Pattern.CASE_INSENSITIVE).matcher(s);
        if (mH.find()) total += Double.parseDouble(mH.group(1).replace(',', '.')) * 3600.0;
        // Étape 2 : minutes
        Matcher mM = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*min(?:utes?)?", Pattern.CASE_INSENSITIVE).matcher(s);
        if (!mM.find()) {
            // Fallback : "Xm" seul (ex: "83m")
            mM = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*m(?![a-z])", Pattern.CASE_INSENSITIVE).matcher(s);
            mM.find();
        }
        // Repositionne pour ré-utiliser le résultat
        mM = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*m(?:in(?:utes?)?)?(?:[^a-z]|$)", Pattern.CASE_INSENSITIVE).matcher(s);
        if (mM.find()) total += Double.parseDouble(mM.group(1).replace(',', '.')) * 60.0;
        // Étape 3 : secondes
        Matcher mS = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*s(?:ec(?:ondes?)?)?(?:[^a-z]|$)", Pattern.CASE_INSENSITIVE).matcher(s);
        if (mS.find()) total += Double.parseDouble(mS.group(1).replace(',', '.'));

        if (total > 0.0) {
            total = Math.round(total * 1000.0) / 1000.0;
            log(M, duree, total);
            return total;
        }

        // Format numérique pur (secondes)
        try {
            total = Double.parseDouble(s.replace(',', '.'));
            log(M, duree, total);
            return total;
        } catch (NumberFormatException ignored) {}

        log(M, duree, 0.0);
        return 0.0;
    }

    // ==================================================================
    // 20. completerDateHeure
    // ==================================================================
    @Override
    public String completerDateHeure(String dateHeure) {
        final String M = "completerDateHeure";
        final String DEFAUT = "1970-01-01T00:00:00";
        if (dateHeure == null || dateHeure.trim().isEmpty()) { log(M, dateHeure, DEFAUT); return DEFAUT; }
        String s = dateHeure.trim();

        // Déjà complet ISO yyyy-MM-ddTHH:mm:ss
        if (s.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}")) { log(M, dateHeure, s); return s; }

        // ISO date seule yyyy-MM-dd
        if (s.matches("\\d{4}-\\d{2}-\\d{2}")) {
            String out = s + "T00:00:00"; log(M, dateHeure, out); return out;
        }

        // dd/MM/yyyy HH:mm  ou  dd/MM/yyyy HH:mm:ss
        Matcher m1 = Pattern.compile(
            "^(\\d{1,2})[/\\-\\.](\\d{1,2})[/\\-\\.](\\d{4})\\s+(\\d{2}):(\\d{2})(?::(\\d{2}))?$").matcher(s);
        if (m1.matches()) {
            String sec = m1.group(6) != null ? m1.group(6) : "00";
            String out = String.format("%s-%02d-%02dT%s:%s:%s",
                    m1.group(3), Integer.parseInt(m1.group(2)),
                    Integer.parseInt(m1.group(1)), m1.group(4), m1.group(5), sec);
            log(M, dateHeure, out); return out;
        }

        // dd/MM/yyyy sans heure
        Matcher m2 = Pattern.compile("^(\\d{1,2})[/\\-\\.](\\d{1,2})[/\\-\\.](\\d{4})$").matcher(s);
        if (m2.matches()) {
            String out = String.format("%s-%02d-%02dT00:00:00",
                    m2.group(3), Integer.parseInt(m2.group(2)), Integer.parseInt(m2.group(1)));
            log(M, dateHeure, out); return out;
        }

        // yyyy-MM-dd HH:mm  ou  yyyy-MM-dd HH:mm:ss (espace à la place du T)
        Matcher m3 = Pattern.compile(
            "^(\\d{4}-\\d{2}-\\d{2})\\s+(\\d{2}:\\d{2})(?::(\\d{2}))?$").matcher(s);
        if (m3.matches()) {
            String hms  = m3.group(2) + ":" + (m3.group(3) != null ? m3.group(3) : "00");
            String out  = m3.group(1) + "T" + hms;
            log(M, dateHeure, out); return out;
        }

        log(M, dateHeure, DEFAUT);
        return DEFAUT;
    }
}
