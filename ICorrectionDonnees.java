import java.util.List;
import java.util.Map;

/**
 * Interface définissant les opérations de correction et normalisation des données
 * pour un système de gestion d'un championnat de course automobile.
 */
public interface ICorrectionDonnees {

    /**
     * Corrige et normalise un nom de pilote en supprimant les espaces superflus,
     * les caractères invalides et en appliquant la capitalisation appropriée.
     *
     * @param nom le nom brut à corriger
     * @return le nom corrigé et normalisé
     * @implNote Log attendu : [CORRECTION] Problème nom corrigé : ancienne valeur → nouvelle valeur
     */
    String corrigerNom(String nom);

    /**
     * Corrige un âge manquant ou invalide en retournant une valeur par défaut cohérente.
     * Si la valeur est null, vide ou non numérique, un âge par défaut est retourné.
     *
     * @param age la chaîne représentant l'âge, potentiellement invalide
     * @return l'âge corrigé sous forme d'entier
     * @implNote Log attendu : [CORRECTION] Problème âge manquant corrigé : ancienne valeur → nouvelle valeur
     */
    int corrigerAgeManquant(String age);

    /**
     * Extrait la valeur numérique du poids à partir d'une chaîne contenant l'unité
     * (ex: "75 kg", "75.5kg"). Gère les différentes unités (kg, lbs) et les convertit en kg.
     *
     * @param poidsAvecUnite la chaîne contenant le poids et son unité
     * @return le poids extrait et converti en kilogrammes
     * @implNote Log attendu : [CORRECTION] Problème poids avec unité corrigé : ancienne valeur → nouvelle valeur
     */
    double extrairePoids(String poidsAvecUnite);

    /**
     * Normalise un code de nationalité vers le format ISO 3166-1 alpha-3 standard
     * (ex: "FR" → "FRA", "french" → "FRA").
     *
     * @param code le code de nationalité brut à normaliser
     * @return le code de nationalité normalisé en 3 lettres majuscules
     * @implNote Log attendu : [CORRECTION] Problème nationalité corrigé : ancienne valeur → nouvelle valeur
     */
    String normaliserNationalite(String code);

    /**
     * Corrige une valeur de points invalide ou mal formatée (virgule au lieu de point,
     * valeur négative, etc.) en retournant une valeur de points valide.
     *
     * @param points la chaîne représentant les points, potentiellement mal formatée
     * @return les points corrigés sous forme de double
     * @implNote Log attendu : [CORRECTION] Problème points corrigé : ancienne valeur → nouvelle valeur
     */
    double corrigerPoints(String points);

    /**
     * Supprime les identifiants en double dans une liste d'IDs de pilotes tout en
     * préservant l'ordre d'apparition de la première occurrence.
     *
     * @param ids la liste d'identifiants pouvant contenir des doublons
     * @return une nouvelle liste d'identifiants sans doublons
     * @implNote Log attendu : [CORRECTION] Problème doublon ID corrigé : ancienne valeur → nouvelle valeur
     */
    List<Integer> supprimerDoublonId(List<Integer> ids);

    /**
     * Sépare un nom complet en un tableau contenant le prénom à l'index 0
     * et le nom de famille à l'index 1. Gère les formats "Prénom Nom" et "Nom, Prénom".
     *
     * @param nomComplet le nom complet à séparer
     * @return un tableau de deux éléments : [prénom, nom]
     * @implNote Log attendu : [CORRECTION] Problème séparation nom/prénom corrigé : ancienne valeur → nouvelle valeur
     */
    String[] separerNomPrenom(String nomComplet);

    /**
     * Convertit un temps au tour au format textuel (ex: "1:23.456", "83.456s")
     * en un nombre de secondes représenté par un double.
     *
     * @param temps le temps au tour sous forme de chaîne
     * @return le temps converti en secondes
     * @implNote Log attendu : [CORRECTION] Problème temps au tour corrigé : ancienne valeur → nouvelle valeur
     */
    double convertirTempsAuTour(String temps);

    /**
     * Normalise une valeur de puissance moteur exprimée dans différents formats
     * (ex: "750 CV", "750ch", "550 kW") en chevaux (CV).
     *
     * @param puissance la chaîne représentant la puissance avec ou sans unité
     * @return la puissance normalisée en chevaux (CV) sous forme d'entier
     * @implNote Log attendu : [CORRECTION] Problème puissance corrigé : ancienne valeur → nouvelle valeur
     */
    int normaliserPuissance(String puissance);

    /**
     * Valide et corrige une année de saison de course. Vérifie que l'année est dans
     * une plage cohérente pour la F1 (1950 à l'année courante). Retourne une année
     * par défaut si la valeur est invalide.
     *
     * @param annee la chaîne représentant l'année à valider
     * @return l'année validée et corrigée sous forme d'entier
     * @implNote Log attendu : [CORRECTION] Problème année corrigé : ancienne valeur → nouvelle valeur
     */
    int validerAnnee(String annee);

    /**
     * Corrige et normalise le nom d'un constructeur automobile en appliquant
     * les noms officiels (ex: "mercedes" → "Mercedes-AMG Petronas", "red bull" → "Red Bull Racing").
     *
     * @param constructeur le nom brut du constructeur à corriger
     * @return le nom officiel et normalisé du constructeur
     * @implNote Log attendu : [CORRECTION] Problème constructeur corrigé : ancienne valeur → nouvelle valeur
     */
    String corrigerConstructeur(String constructeur);

    /**
     * Valide un identifiant de pilote en vérifiant s'il existe dans la liste des IDs valides.
     * Si l'ID est invalide, retourne -1 ou un ID de substitution défini.
     *
     * @param id          l'identifiant à valider
     * @param idsValides  la liste de référence des identifiants valides
     * @return l'ID validé, ou -1 si introuvable dans la liste
     * @implNote Log attendu : [CORRECTION] Problème ID pilote corrigé : ancienne valeur → nouvelle valeur
     */
    int validerIdPilote(int id, List<Integer> idsValides);

    /**
     * Développe une abréviation de type de moteur vers sa désignation complète
     * (ex: "V6T" → "V6 Turbo Hybride", "ICE" → "Moteur à Combustion Interne").
     *
     * @param typeAbrege l'abréviation du type de moteur
     * @return la désignation complète et normalisée du type de moteur
     * @implNote Log attendu : [CORRECTION] Problème type moteur corrigé : ancienne valeur → nouvelle valeur
     */
    String expandTypeMoteur(String typeAbrege);

    /**
     * Convertit le poids d'un véhicule depuis différents formats et unités
     * (ex: "798 kg", "1759 lbs") vers une valeur en kilogrammes.
     *
     * @param poids la chaîne représentant le poids du véhicule avec son unité
     * @return le poids du véhicule converti en kilogrammes
     * @implNote Log attendu : [CORRECTION] Problème poids véhicule corrigé : ancienne valeur → nouvelle valeur
     */
    double convertirPoidsVehicule(String poids);

    /**
     * Normalise une date vers le format ISO 8601 standard (yyyy-MM-dd).
     * Gère les formats courants : "dd/MM/yyyy", "MM-dd-yyyy", "dd.MM.yyyy", etc.
     *
     * @param date la chaîne représentant la date dans un format quelconque
     * @return la date normalisée au format "yyyy-MM-dd"
     * @implNote Log attendu : [CORRECTION] Problème date corrigé : ancienne valeur → nouvelle valeur
     */
    String normaliserDate(String date);

    /**
     * Normalise le nom d'un circuit vers son appellation officielle reconnue
     * (ex: "monaco" → "Circuit de Monaco", "spa" → "Circuit de Spa-Francorchamps").
     *
     * @param circuit le nom brut ou abrégé du circuit
     * @return le nom officiel et normalisé du circuit
     * @implNote Log attendu : [CORRECTION] Problème circuit corrigé : ancienne valeur → nouvelle valeur
     */
    String normaliserCircuit(String circuit);

    /**
     * Résout un alias ou un pseudonyme de pilote vers son nom officiel en consultant
     * un dictionnaire de correspondances alias → nom officiel.
     *
     * @param alias       l'alias ou le pseudonyme du pilote à résoudre
     * @param dictionnaire la map associant les alias aux noms officiels
     * @return le nom officiel du pilote, ou l'alias original si non trouvé
     * @implNote Log attendu : [CORRECTION] Problème alias pilote corrigé : ancienne valeur → nouvelle valeur
     */
    String resoudreAliasPilote(String alias, Map<String, String> dictionnaire);

    /**
     * Corrige le nombre de tours d'une course en gérant les valeurs nulles, négatives
     * ou non numériques. Retourne 0 si la valeur est irrecuperable.
     *
     * @param tours la chaîne représentant le nombre de tours, potentiellement invalide
     * @return le nombre de tours corrigé sous forme d'entier
     * @implNote Log attendu : [CORRECTION] Problème nombre de tours corrigé : ancienne valeur → nouvelle valeur
     */
    int corrigerNombreTours(String tours);

    /**
     * Normalise une durée exprimée dans différents formats textuels
     * (ex: "1h 23min 45s", "83m45s", "5025s") vers un nombre de secondes.
     *
     * @param duree la chaîne représentant la durée dans un format quelconque
     * @return la durée normalisée en secondes sous forme de double
     * @implNote Log attendu : [CORRECTION] Problème durée corrigé : ancienne valeur → nouvelle valeur
     */
    double normaliserDuree(String duree);

    /**
     * Complète une date/heure partielle ou mal formatée vers le format ISO 8601 complet
     * (ex: "2024-03-15" → "2024-03-15T00:00:00", "15/03/2024 14:30" → "2024-03-15T14:30:00").
     *
     * @param dateHeure la chaîne représentant la date/heure partielle ou mal formatée
     * @return la date/heure complète au format "yyyy-MM-dd'T'HH:mm:ss"
     * @implNote Log attendu : [CORRECTION] Problème date/heure corrigé : ancienne valeur → nouvelle valeur
     */
    String completerDateHeure(String dateHeure);
}
