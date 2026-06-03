# CAHIER DES CHARGES TECHNIQUE
## Système de Correction et Structuration de Données — Championnat F1
---
**Version :** 1.0.0
**Date :** 02 juin 2026
**Auteur :** Équipe Développement Systèmes F1
**Statut :** Document de référence

---

## TABLE DES MATIÈRES

1. Présentation du projet
2. Analyse des besoins fonctionnels
3. Architecture technique
4. Description des entités métier
5. Spécification des 20 méthodes de correction
6. Plan de tests
7. Format des logs et traçabilité
8. Livrables et critères de validation

---

## 1. PRÉSENTATION DU PROJET

### 1.1 Contexte

La Fédération Internationale de l'Automobile (FIA) collecte, tout au long d'une saison de
Formule 1, des volumes importants de données opérationnelles : profils de pilotes, fiches
techniques de véhicules, résultats de courses, arrêts aux stands (pit stops) et historiques
d'entretiens. Ces données proviennent de sources hétérogènes (systèmes télémétrie, saisies
manuelles, exports CSV d'écuries, flux API partenaires) et présentent systématiquement des
incohérences : formats de dates incompatibles, unités de mesure mélangées, identifiants en
double, noms mal orthographiés, valeurs manquantes ou hors plage.

En l'absence d'un système de normalisation centralisé, ces anomalies se propagent dans les
bases de données analytiques, faussent les classements et compromettent l'intégrité des
rapports officiels diffusés aux médias et aux équipes.

### 1.2 Objectifs

| Priorité | Objectif |
|----------|----------|
| P1 | Corriger automatiquement 20 types d'anomalies identifiées sur les données brutes |
| P1 | Reconstruire des objets entités valides et cohérents |
| P2 | Tracer chaque correction appliquée dans un journal d'audit horodaté |
| P2 | Exporter les données corrigées au format JSON interopérable |
| P3 | Générer un rapport de synthèse quantifiant les corrections par catégorie |

### 1.3 Périmètre fonctionnel

**Inclus dans le périmètre :**
- Correction des données des 5 entités : Pilote, Véhicule, Course, PitStop, Entretien
- Application des 20 règles de correction définies dans l'interface `ICorrectionDonnees`
- Validation post-correction via la méthode `validate()` de chaque entité
- Export JSON des données corrigées
- Génération du fichier `corrections_log.txt`

**Exclus du périmètre (v1.0) :**
- Persistance en base de données relationnelle
- Interface graphique utilisateur
- Connecteurs temps réel vers les systèmes FIA
- Gestion des sessions de qualification et des tours individuels

### 1.4 Parties prenantes

| Acteur | Rôle |
|--------|------|
| Analyste FIA | Fournit les données brutes, valide les règles métier |
| Développeur Java | Implémente le système de correction |
| Responsable qualité | Définit les critères de validation et les seuils d'acceptation |
| Écuries F1 | Consommatrices des données corrigées exportées |

---

## 2. ANALYSE DES BESOINS FONCTIONNELS

### 2.1 Inventaire des anomalies identifiées

L'analyse des jeux de données brutes de la saison 2024 a révélé les 20 problèmes suivants :

| # | Catégorie | Problème constaté | Exemple brut | Solution attendue |
|---|-----------|-------------------|--------------|-------------------|
| 1 | Noms | Casse incohérente, caractères spéciaux | `"VERSTAPPEN"`, `"s@!nz"` | Title Case, épuration |
| 2 | Âges | Valeur manquante ou hors plage | `"N/A"`, `"999"` | Valeur par défaut 25 |
| 3 | Poids pilote | Unité incluse dans la chaîne | `"67 kg"`, `"68 lbs"` | Extraction + conversion kg |
| 4 | Nationalité | Codes ISO alpha-2/3 ou libellés anglais | `"NED"`, `"UK"`, `"DUTCH"` | Libellé français normalisé |
| 5 | Points | Séparateur décimal virgule, valeur négative | `"575,5"`, `"-20"` | Double valide ≥ 0 |
| 6 | IDs doublon | Même identifiant dans la liste | `[1, 2, 1, 3]` | Déduplication ordre préservé |
| 7 | Nom complet | Prénom et nom non séparés | `"Verstappen Max"`, `"Hamilton, Lewis"` | Tableau `[prénom, nom]` |
| 8 | Temps au tour | Format textuel varié | `"1:23.456"`, `"83.456s"` | Secondes (double) |
| 9 | Puissance | Unité mélangée | `"1000ch"`, `"750 kW"`, `"990hp"` | CV (int) |
| 10 | Année | Hors plage F1 ou invalide | `"20021"`, `"1899"` | Valeur par défaut 2024 |
| 11 | Constructeur | Orthographe erronée, casse | `"Ferrrari"`, `"MERCEDES"`, `"Red bull"` | Nom officiel |
| 12 | ID pilote | Non présent dans référentiel | `id=99` absent de la liste | Retour -1 |
| 13 | Type moteur | Abréviation non développée | `"V6T"`, `"ICE"` | Désignation complète |
| 14 | Poids véhicule | Unité tonne ou livres | `"0.8t"`, `"1759lbs"` | Kilogrammes (double) |
| 15 | Date | Format non ISO 8601 | `"15/03/2024"`, `"2024.03.15"` | `"yyyy-MM-dd"` |
| 16 | Circuit | Nom incomplet ou mal formaté | `"MONACO grand prix"`, `"spa-FRANCORCHAMPS"` | Nom officiel |
| 17 | Alias pilote | Trigramme ou numéro de voiture | `"VER"`, `"33"`, `"Max"` | Nom de famille officiel |
| 18 | Nombre tours | Valeur négative ou non numérique | `"-5"`, `"abc"` | 0 si irrecupérable |
| 19 | Durée | Format textuel composite | `"1h30"`, `"45min"`, `"0.04min"` | Secondes (double) |
| 20 | Date/heure | Incomplète ou mauvais séparateur | `"2024-03-15"`, `"15/03/2024 14:30"` | ISO 8601 complet |

### 2.2 Règles métier critiques

- Un pilote F1 a un âge compris entre 16 et 70 ans.
- La puissance des monoplaces actuelles est comprise entre 500 et 1 500 CV.
- Le poids réglementaire d'un châssis F1 (saison 2024) est de 798 kg minimum.
- Les saisons F1 couvrent la période 1950–2026.
- Un pit stop valide dure entre 1,5 secondes (record) et 120 secondes.
- Les numéros de voiture sont compris entre 0 et 99 (le n°1 est réservé au champion sortant).

---

## 3. ARCHITECTURE TECHNIQUE

### 3.1 Diagramme de classes (notation UML textuelle)

```
┌─────────────────────────────────────────────────────────────────┐
│                    <<interface>>                                  │
│                 ICorrectionDonnees                               │
├─────────────────────────────────────────────────────────────────┤
│ + corrigerNom(nom: String): String                               │
│ + corrigerAgeManquant(age: String): int                          │
│ + extrairePoids(poidsAvecUnite: String): double                  │
│ + normaliserNationalite(code: String): String                    │
│ + corrigerPoints(points: String): double                         │
│ + supprimerDoublonId(ids: List<Integer>): List<Integer>          │
│ + separerNomPrenom(nomComplet: String): String[]                 │
│ + convertirTempsAuTour(temps: String): double                    │
│ + normaliserPuissance(puissance: String): int                    │
│ + validerAnnee(annee: String): int                               │
│ + corrigerConstructeur(constructeur: String): String             │
│ + validerIdPilote(id: int, ids: List<Integer>): int              │
│ + expandTypeMoteur(typeAbrege: String): String                   │
│ + convertirPoidsVehicule(poids: String): double                  │
│ + normaliserDate(date: String): String                           │
│ + normaliserCircuit(circuit: String): String                     │
│ + resoudreAliasPilote(alias: String, dict: Map): String          │
│ + corrigerNombreTours(tours: String): int                        │
│ + normaliserDuree(duree: String): double                         │
│ + completerDateHeure(dateHeure: String): String                  │
└──────────────────────────┬──────────────────────────────────────┘
                           │ implements
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                    CorrectionDonnees                             │
├─────────────────────────────────────────────────────────────────┤
│ - LOGGER: Logger                                                 │
│ - CONSTRUCTEURS: Map<String,String>  (15 entrées)               │
│ - NATIONALITES:  Map<String,String>  (30 entrées)               │
│ - CIRCUITS:      Map<String,String>  (33 entrées)               │
│ - TYPES_MOTEUR:  Map<String,String>  (11 entrées)               │
│ - ALIAS_PILOTES: Map<String,String>  (20 entrées)               │
├─────────────────────────────────────────────────────────────────┤
│ - log(methode, input, output): void                              │
│ [implémentation des 20 méthodes de l'interface]                 │
└─────────────────────────────────────────────────────────────────┘

┌────────────────┐  ┌────────────────┐  ┌────────────────┐
│    Pilote      │  │   Vehicule     │  │    Course      │
│ <<Serializable>│  │ <<Serializable>│  │ <<Serializable>│
├────────────────┤  ├────────────────┤  ├────────────────┤
│ id: int        │  │ id: int        │  │ id: int        │
│ nom: String    │  │ modele: String │  │ nomGrandPrix   │
│ prenom: String │  │ constructeur   │  │ circuit: String│
│ age: int       │  │ puissance: int │  │ date: String   │
│ poids: double  │  │ poids: double  │  │ nombreTours    │
│ nationalite    │  │ typeMoteur     │  │ vainqueur      │
│ equipe: String │  │ anneeFab: int  │  │ tempsTotal     │
│ numeroVoiture  │  │ cylindree      │  ├────────────────┤
│ points: double │  │ transmission   │  │ validate()     │
│ victoires: int │  ├────────────────┤  └────────────────┘
│ anneeDebut:int │  │ validate()     │
├────────────────┤  └────────────────┘
│ validate()     │
└────────────────┘

┌────────────────────┐  ┌────────────────────┐
│      PitStop       │  │     Entretien      │
│  <<Serializable>>  │  │  <<Serializable>>  │
├────────────────────┤  ├────────────────────┤
│ id: int            │  │ id: int            │
│ idPilote: int      │  │ idVehicule: int    │
│ tour: int          │  │ typeTravaux: String│
│ heure: String      │  │ duree: double      │
│ duree: double      │  │ date: String       │
│ typeArret: String  │  │ technicien: String │
│ pneumatiques       │  ├────────────────────┤
├────────────────────┤  │ validate()         │
│ validate()         │  └────────────────────┘
└────────────────────┘

┌──────────────────────────────────────────────┐
│                    Main                       │
├──────────────────────────────────────────────┤
│ - LOGGER: Logger                             │
│ - totalCorrections: int                      │
├──────────────────────────────────────────────┤
│ + main(args: String[]): void                 │
│ - corrigerPilotes(cd): ResultatCorrection    │
│ - corrigerVehicules(cd): ResultatCorrection  │
│ - corrigerCourses(cd): ResultatCorrection    │
│ - corrigerPitStops(cd): ResultatCorrection   │
│ - corrigerEntretiens(cd): ResultatCorrection │
│ - afficherRapport(...): void                 │
│ - exporterJson(...): void                    │
│ - setupLogger(): void                        │
└──────────────────────────────────────────────┘

┌──────────────────────────────────────────────┐
│                DonneesBrutes                  │
├──────────────────────────────────────────────┤
│ + PILOTES_BRUTS:    List<String[]>  (8 items)│
│ + VEHICULES_BRUTS:  List<String[]>  (5 items)│
│ + COURSES_BRUTES:   List<String[]>  (5 items)│
│ + PITSTOPS_BRUTS:   List<String[]>  (6 items)│
│ + ENTRETIENS_BRUTS: List<String[]>  (4 items)│
└──────────────────────────────────────────────┘
```

### 3.2 Flux de traitement

```
DonneesBrutes  →  CorrectionDonnees  →  Entités validées  →  Rapport + JSON + Log
   (brut)           (20 règles)          (validate())         (3 sorties)
```

### 3.3 Stack technique

| Composant | Technologie | Justification |
|-----------|-------------|---------------|
| Langage | Java 17+ | Typage fort, portabilité, écosystème robuste |
| Logging | java.util.logging | Aucune dépendance externe, suffisant pour la v1 |
| Sérialisation | java.io.Serializable | Standard Java, compatible avec toute couche persistence |
| Export | JSON manuel (PrintWriter) | Zéro dépendance externe en v1 |
| Regex | java.util.regex | Parsing robuste des formats variables |
| Collections | java.util (LinkedHashMap, LinkedHashSet) | Préservation de l'ordre d'insertion |

---

## 4. DESCRIPTION DES ENTITÉS MÉTIER

### 4.1 Pilote

Représente un pilote de Formule 1 inscrit au championnat.

| Attribut | Type | Contraintes | Exemple |
|----------|------|-------------|---------|
| id | int | > 0, unique | 1 |
| nom | String | Non vide, Title Case, [A-Za-z -'] | "Verstappen" |
| prenom | String | Non vide, Title Case | "Max" |
| age | int | 16 ≤ age ≤ 70 | 26 |
| poids | double | 50.0 ≤ poids ≤ 120.0 (kg) | 67.0 |
| nationalite | String | Libellé français normalisé | "Néerlandais" |
| equipe | String | Nom officiel de l'écurie | "Red Bull Racing" |
| numeroVoiture | int | 0 ≤ n ≤ 99 | 1 |
| points | double | ≥ 0.0 | 575.5 |
| victoires | int | ≥ 0 | 57 |
| anneeDebut | int | 1950 ≤ an ≤ 2026 | 2015 |

### 4.2 Vehicule

Représente la monoplace d'une écurie pour une saison donnée.

| Attribut | Type | Contraintes | Exemple |
|----------|------|-------------|---------|
| id | int | > 0, unique | 1 |
| modele | String | Non vide, alphanumérique | "RB20" |
| constructeur | String | Nom officiel | "Red Bull Racing" |
| puissance | int | 500 ≤ p ≤ 1500 (CV) | 1000 |
| poids | double | 700.0 ≤ p ≤ 900.0 (kg) | 798.0 |
| typeMoteur | String | Désignation complète | "V6 Turbo Hybride" |
| anneeFabrication | int | 1950 ≤ an ≤ 2026 | 2024 |
| cylindree | double | 0 < c ≤ 10.0 (litres) | 1.6 |
| transmission | String | Non vide | "Semi-automatique" |

### 4.3 Course

Représente un Grand Prix du championnat du monde.

| Attribut | Type | Contraintes | Exemple |
|----------|------|-------------|---------|
| id | int | > 0, unique | 1 |
| nomGrandPrix | String | Non vide | "Grand Prix de Monaco" |
| circuit | String | Nom officiel normalisé | "Circuit de Monaco" |
| date | String | Format yyyy-MM-dd | "2024-05-26" |
| nombreTours | int | 1 ≤ n ≤ 100 | 78 |
| vainqueur | String | Nom de famille officiel | "Verstappen" |
| tempsTotal | double | > 0.0 (secondes) | 5580.5 |

### 4.4 PitStop

Représente un arrêt aux stands effectué par un pilote durant une course.

| Attribut | Type | Contraintes | Exemple |
|----------|------|-------------|---------|
| id | int | > 0, unique | 1 |
| idPilote | int | > 0, référence Pilote.id | 1 |
| tour | int | 1 ≤ tour ≤ 100 | 23 |
| heure | String | Format HH:mm:ss | "14:32:10" |
| duree | double | 1.5 ≤ d ≤ 120.0 (secondes) | 2.3 |
| typeArret | String | Non vide, Title Case | "Pneumatiques" |
| pneumatiquesMontes | String | Non vide, Title Case | "Soft" |

### 4.5 Entretien

Représente une opération de maintenance effectuée sur un véhicule.

| Attribut | Type | Contraintes | Exemple |
|----------|------|-------------|---------|
| id | int | > 0, unique | 1 |
| idVehicule | int | > 0, référence Vehicule.id | 1 |
| typeTravaux | String | Non vide | "Révision moteur" |
| duree | double | 0 < d ≤ 500 (heures) | 0.75 |
| date | String | Format yyyy-MM-dd | "2024-03-15" |
| technicienResponsable | String | Non vide | "Jean Dupont" |

---

## 5. SPÉCIFICATION DES 20 MÉTHODES DE CORRECTION

### Convention de notation
- **Entrée valide** : valeur ne nécessitant aucun traitement
- **Valeur par défaut** : valeur retournée quand la correction est impossible
- **Statut CORRIGÉ** : entrée ≠ sortie après traitement
- **Statut INCHANGÉ** : entrée == sortie (déjà conforme)

---

| # | Méthode | Signature | Règle de correction | Entrée exemple | Sortie exemple | Valeur défaut |
|---|---------|-----------|---------------------|----------------|----------------|---------------|
| 1 | corrigerNom | `String → String` | Supprime `[^\\p{L}\\s'\\-]`, normalise espaces, applique Title Case | `"VERSTAPPEN"` | `"Verstappen"` | `"INCONNU"` |
| 2 | corrigerAgeManquant | `String → int` | Parse entier, vérifie 16 ≤ age ≤ 70 | `"N/A"` | `25` | `25` |
| 3 | extrairePoids | `String → double` | Regex `(\d+[.,]\d+?)\s*(kg|lbs?)`, convertit lbs×0.453592 | `"68 lbs"` | `30.84` | `0.0` |
| 4 | normaliserNationalite | `String → String` | Lookup dictionnaire 30 entrées (insensible casse) | `"NED"` | `"Néerlandais"` | code original |
| 5 | corrigerPoints | `String → double` | Remplace `,` par `.`, force ≥ 0 | `"575,5"` | `575.5` | `0.0` |
| 6 | supprimerDoublonId | `List<Integer> → List<Integer>` | LinkedHashSet pour dédupliquer en préservant l'ordre | `[1,2,1,3]` | `[1,2,3]` | `[]` |
| 7 | separerNomPrenom | `String → String[]` | Détecte format `"Nom, Prénom"` ou `"Prénom Nom"` | `"Hamilton, Lewis"` | `["Lewis","Hamilton"]` | `["INCONNU","INCONNU"]` |
| 8 | convertirTempsAuTour | `String → double` | Patterns : `M:SS.mmm`, `H:MM:SS`, `Xs` | `"1:23.456"` | `83.456` | `0.0` |
| 9 | normaliserPuissance | `String → int` | Regex unité `(cv|ch|hp|ps|kw)`, kW×1.35962 | `"750 kW"` | `1020` | `0` |
| 10 | validerAnnee | `String → int` | Parse entier, vérifie 1950 ≤ an ≤ 2026 | `"20021"` | `2024` | `2024` |
| 11 | corrigerConstructeur | `String → String` | Lookup dictionnaire 15 entrées (clé minuscule) | `"Ferrrari"` | `"Scuderia Ferrari"` | `"INCONNU"` |
| 12 | validerIdPilote | `(int, List<Integer>) → int` | Vérifie présence dans la liste de référence | `99, [1..8]` | `-1` | `-1` |
| 13 | expandTypeMoteur | `String → String` | Lookup dictionnaire 11 entrées (clé majuscule) | `"V6T"` | `"V6 Turbo Hybride"` | `"INCONNU"` |
| 14 | convertirPoidsVehicule | `String → double` | Regex unité `(kg|lbs?|tonnes?)`, tonne×1000, lb×0.453592 | `"0.8t"` | `800.0` | `0.0` |
| 15 | normaliserDate | `String → String` | Supporte `dd/MM/yyyy`, `MM-dd-yyyy`, `yyyy.MM.dd` → `yyyy-MM-dd` | `"15/03/2024"` | `"2024-03-15"` | `"1970-01-01"` |
| 16 | normaliserCircuit | `String → String` | Lookup dictionnaire 33 entrées (clé minuscule) | `"spa-FRANCORCHAMPS"` | `"Circuit de Spa-Francorchamps"` | `"INCONNU"` |
| 17 | resoudreAliasPilote | `(String, Map) → String` | Dict fourni en priorité, puis dict interne 20 entrées | `"VER"` | `"Verstappen"` | alias original |
| 18 | corrigerNombreTours | `String → int` | Parse entier, force ≥ 0 | `"-5"` | `0` | `0` |
| 19 | normaliserDuree | `String → double` | Analyse séquentielle h/min/s par regex indépendantes | `"1h30"` | `5400.0` | `0.0` |
| 20 | completerDateHeure | `String → String` | Normalise date + complète l'heure à `00:00:00` si absente | `"15/03/2024 14:30"` | `"2024-03-15T14:30:00"` | `"1970-01-01T00:00:00"` |

### 5.1 Détail des cas spéciaux par méthode

**Méthode 3 — extrairePoids**
```
"67 kg"    → 67.0   (unité kg, pas de conversion)
"68 lbs"   → 30.84  (68 × 0.453592 = 30.84 kg)
"73.2kg"   → 73.2   (pas d'espace avant unité)
"63,5 kg"  → 63.5   (virgule décimale)
```

**Méthode 8 — convertirTempsAuTour**
```
"1:23.456"     → 83.456    (1 min 23.456 s)
"1:23:45.678"  → 5025.678  (1h 23min 45.678s)
"83.456"       → 83.456    (secondes pures)
"83.456s"      → 83.456    (avec unité)
```

**Méthode 15 — normaliserDate**
```
"15/03/2024"  → "2024-03-15"  (format européen dd/MM/yyyy)
"2024.03.15"  → "2024-03-15"  (format avec points)
"03-24-2024"  → "2024-03-24"  (format américain MM-dd-yyyy)
"23.06.2024"  → "2024-06-23"  (format dd.MM.yyyy)
```

**Méthode 19 — normaliserDuree**
```
"1h 23min 45s"  → 5025.0   (3600 + 1380 + 45)
"1h30"          → 5400.0   (3600 + 1800)
"45min"         → 2700.0   (2700 secondes)
"0.04min"       → 2.4      (0.04 × 60)
"90 secondes"   → 90.0
"2 min 10 sec"  → 130.0
```

---

## 6. PLAN DE TESTS

### 6.1 Stratégie de test

Chaque méthode est testée sur 4 types de cas :
- **CAS_NOM** : entrée null ou vide → valeur par défaut
- **CAS_VALIDE** : entrée correcte → retour inchangé
- **CAS_ERREUR** : entrée erronée courante → correction attendue
- **CAS_LIMITE** : valeur aux bornes du domaine → comportement défini

### 6.2 Cas de test par méthode

| Méthode | Cas | Entrée | Sortie attendue | Type |
|---------|-----|--------|-----------------|------|
| corrigerNom | T1.1 | `null` | `"INCONNU"` | CAS_NOM |
| corrigerNom | T1.2 | `"Max"` | `"Max"` | CAS_VALIDE |
| corrigerNom | T1.3 | `"VERSTAPPEN"` | `"Verstappen"` | CAS_ERREUR |
| corrigerNom | T1.4 | `"s@!nz"` | `"Snz"` | CAS_LIMITE |
| corrigerAgeManquant | T2.1 | `""` | `25` | CAS_NOM |
| corrigerAgeManquant | T2.2 | `"26"` | `26` | CAS_VALIDE |
| corrigerAgeManquant | T2.3 | `"N/A"` | `25` | CAS_ERREUR |
| corrigerAgeManquant | T2.4 | `"999"` | `25` | CAS_LIMITE |
| extrairePoids | T3.1 | `null` | `0.0` | CAS_NOM |
| extrairePoids | T3.2 | `"67.0"` | `67.0` | CAS_VALIDE |
| extrairePoids | T3.3 | `"67 kg"` | `67.0` | CAS_ERREUR |
| extrairePoids | T3.4 | `"68 lbs"` | `30.84` | CAS_LIMITE |
| normaliserNationalite | T4.1 | `""` | `"INCONNU"` | CAS_NOM |
| normaliserNationalite | T4.2 | `"FRA"` | `"Français"` | CAS_VALIDE |
| normaliserNationalite | T4.3 | `"NED"` | `"Néerlandais"` | CAS_ERREUR |
| normaliserNationalite | T4.4 | `"UK"` | `"Britannique"` | CAS_LIMITE |
| corrigerPoints | T5.1 | `null` | `0.0` | CAS_NOM |
| corrigerPoints | T5.2 | `"575.5"` | `575.5` | CAS_VALIDE |
| corrigerPoints | T5.3 | `"575,5"` | `575.5` | CAS_ERREUR |
| corrigerPoints | T5.4 | `"-20"` | `0.0` | CAS_LIMITE |
| supprimerDoublonId | T6.1 | `null` | `[]` | CAS_NOM |
| supprimerDoublonId | T6.2 | `[1,2,3]` | `[1,2,3]` | CAS_VALIDE |
| supprimerDoublonId | T6.3 | `[1,2,1,3]` | `[1,2,3]` | CAS_ERREUR |
| supprimerDoublonId | T6.4 | `[1,1,1,1]` | `[1]` | CAS_LIMITE |
| separerNomPrenom | T7.1 | `null` | `["INCONNU","INCONNU"]` | CAS_NOM |
| separerNomPrenom | T7.2 | `"Max Verstappen"` | `["Max","Verstappen"]` | CAS_VALIDE |
| separerNomPrenom | T7.3 | `"Hamilton, Lewis"` | `["Lewis","Hamilton"]` | CAS_ERREUR |
| separerNomPrenom | T7.4 | `"Senna"` | `["Senna",""]` | CAS_LIMITE |
| convertirTempsAuTour | T8.1 | `""` | `0.0` | CAS_NOM |
| convertirTempsAuTour | T8.2 | `"83.456"` | `83.456` | CAS_VALIDE |
| convertirTempsAuTour | T8.3 | `"1:23.456"` | `83.456` | CAS_ERREUR |
| convertirTempsAuTour | T8.4 | `"1:23:45.678"` | `5025.678` | CAS_LIMITE |
| normaliserPuissance | T9.1 | `null` | `0` | CAS_NOM |
| normaliserPuissance | T9.2 | `"1000"` | `1000` | CAS_VALIDE |
| normaliserPuissance | T9.3 | `"1000ch"` | `1000` | CAS_ERREUR |
| normaliserPuissance | T9.4 | `"750 kW"` | `1020` | CAS_LIMITE |
| validerAnnee | T10.1 | `""` | `2024` | CAS_NOM |
| validerAnnee | T10.2 | `"2024"` | `2024` | CAS_VALIDE |
| validerAnnee | T10.3 | `"20021"` | `2024` | CAS_ERREUR |
| validerAnnee | T10.4 | `"1950"` | `1950` | CAS_LIMITE |
| corrigerConstructeur | T11.1 | `""` | `"INCONNU"` | CAS_NOM |
| corrigerConstructeur | T11.2 | `"Red Bull Racing"` | `"Red Bull Racing"` | CAS_VALIDE |
| corrigerConstructeur | T11.3 | `"Ferrrari"` | `"Scuderia Ferrari"` | CAS_ERREUR |
| corrigerConstructeur | T11.4 | `"MERCEDES"` | `"MERCEDES"` | CAS_LIMITE |
| validerIdPilote | T12.1 | `(99,[1,2,3])` | `-1` | CAS_ERREUR |
| validerIdPilote | T12.2 | `(1,[1,2,3])` | `1` | CAS_VALIDE |
| expandTypeMoteur | T13.1 | `""` | `"INCONNU"` | CAS_NOM |
| expandTypeMoteur | T13.2 | `"V6T"` | `"V6 Turbo Hybride"` | CAS_ERREUR |
| expandTypeMoteur | T13.3 | `"ICE"` | `"Moteur à Combustion Interne"` | CAS_ERREUR |
| convertirPoidsVehicule | T14.1 | `"798 kg"` | `798.0` | CAS_VALIDE |
| convertirPoidsVehicule | T14.2 | `"0.8t"` | `800.0` | CAS_ERREUR |
| convertirPoidsVehicule | T14.3 | `"1759lbs"` | `797.87` | CAS_LIMITE |
| normaliserDate | T15.1 | `""` | `"1970-01-01"` | CAS_NOM |
| normaliserDate | T15.2 | `"2024-03-15"` | `"2024-03-15"` | CAS_VALIDE |
| normaliserDate | T15.3 | `"15/03/2024"` | `"2024-03-15"` | CAS_ERREUR |
| normaliserDate | T15.4 | `"2024.03.15"` | `"2024-03-15"` | CAS_LIMITE |
| normaliserCircuit | T16.1 | `"monaco"` | `"Circuit de Monaco"` | CAS_ERREUR |
| normaliserCircuit | T16.2 | `"spa"` | `"Circuit de Spa-Francorchamps"` | CAS_ERREUR |
| normaliserCircuit | T16.3 | `"Circuit de Monaco"` | `"Circuit de Monaco"` | CAS_VALIDE |
| resoudreAliasPilote | T17.1 | `"VER"` | `"Verstappen"` | CAS_ERREUR |
| resoudreAliasPilote | T17.2 | `"33"` | `"Verstappen"` | CAS_ERREUR |
| resoudreAliasPilote | T17.3 | `"Max"` | `"Verstappen"` | CAS_ERREUR |
| resoudreAliasPilote | T17.4 | `"Verstappen"` | `"Verstappen"` | CAS_VALIDE |
| corrigerNombreTours | T18.1 | `""` | `0` | CAS_NOM |
| corrigerNombreTours | T18.2 | `"78"` | `78` | CAS_VALIDE |
| corrigerNombreTours | T18.3 | `"-5"` | `0` | CAS_ERREUR |
| corrigerNombreTours | T18.4 | `"abc"` | `0` | CAS_LIMITE |
| normaliserDuree | T19.1 | `""` | `0.0` | CAS_NOM |
| normaliserDuree | T19.2 | `"90"` | `90.0` | CAS_VALIDE |
| normaliserDuree | T19.3 | `"1h30"` | `5400.0` | CAS_ERREUR |
| normaliserDuree | T19.4 | `"0.04min"` | `2.4` | CAS_LIMITE |
| completerDateHeure | T20.1 | `""` | `"1970-01-01T00:00:00"` | CAS_NOM |
| completerDateHeure | T20.2 | `"2024-03-15"` | `"2024-03-15T00:00:00"` | CAS_ERREUR |
| completerDateHeure | T20.3 | `"2024-03-15T14:30:00"` | `"2024-03-15T14:30:00"` | CAS_VALIDE |
| completerDateHeure | T20.4 | `"15/03/2024 14:30"` | `"2024-03-15T14:30:00"` | CAS_LIMITE |

### 6.3 Critères de passage

- Toutes les méthodes doivent passer leurs 4 cas de test.
- Aucune exception non catchée ne doit être levée sur les entrées null.
- Le taux de correction global doit être ≥ 80 % sur le jeu de données de référence.

---

## 7. FORMAT DES LOGS ET TRAÇABILITÉ

### 7.1 Convention de log

Chaque appel à une méthode de correction génère une ligne de log au format :

```
[LOG][NomMéthode] Input: <valeur_brute> | Output: <valeur_corrigée> | Statut: CORRIGÉ/INCHANGÉ
```

### 7.2 Niveaux de log utilisés

| Niveau | Usage | Exemple |
|--------|-------|---------|
| `INFO` | Corrections appliquées, démarrage/fin du pipeline | `[LOG][corrigerNom] Input: VERSTAPPEN | Output: Verstappen | Statut: CORRIGÉ` |
| `WARNING` | Erreurs de validation post-correction résiduelles | `[VALIDATION][Pilote id=3] Le poids doit être entre 50 et 120 kg` |
| `WARNING` | Doublons détectés et ignorés | `[DOUBLON] Pilote id=1 déjà traité — ligne ignorée` |
| `SEVERE` | Erreurs d'écriture fichier JSON ou log | `Erreur export JSON : <message>` |

### 7.3 Structure du fichier corrections_log.txt

```
[2026-06-02 10:15:23][INFO] === Démarrage du système de correction F1 ===
[2026-06-02 10:15:23][INFO] --- Correction des pilotes ---
[2026-06-02 10:15:23][INFO] [LOG][corrigerNom] Input: VERSTAPPEN | Output: Verstappen | Statut: CORRIGÉ
[2026-06-02 10:15:23][INFO] [LOG][corrigerAgeManquant] Input: 26 | Output: 26 | Statut: INCHANGÉ
[2026-06-02 10:15:23][INFO] [LOG][extrairePoids] Input: 67 kg | Output: 67.0 | Statut: CORRIGÉ
[2026-06-02 10:15:23][INFO] [LOG][normaliserNationalite] Input: NED | Output: Néerlandais | Statut: CORRIGÉ
[2026-06-02 10:15:23][INFO] [LOG][corrigerPoints] Input: 575,5 | Output: 575.5 | Statut: CORRIGÉ
[2026-06-02 10:15:23][WARNING] [DOUBLON] Pilote id=1 déjà traité — ligne ignorée
[2026-06-02 10:15:23][WARNING] [VALIDATION][Pilote id=3] Le poids doit être entre 50 et 120 kg (valeur : 30.84)
...
[2026-06-02 10:15:24][INFO] === Fin du traitement F1 ===
```

### 7.4 Fichier de sortie JSON — donnees_corrigees.json

Format : objet JSON racine contenant 5 tableaux nommés.

```json
{
  "pilotes":    [ { "id": 1, "nom": "Verstappen", "prenom": "Max", ... } ],
  "vehicules":  [ { "id": 1, "modele": "RB20", "constructeur": "Red Bull Racing", ... } ],
  "courses":    [ { "id": 1, "nomGrandPrix": "Grand Prix de Monaco", ... } ],
  "pitStops":   [ { "id": 1, "idPilote": 1, "tour": 23, "duree": 2.3, ... } ],
  "entretiens": [ { "id": 1, "idVehicule": 1, "typeTravaux": "Révision moteur", ... } ]
}
```

Encodage : UTF-8. Séparateur décimal : point (`.`). Pas de bibliothèque externe.

---

## 8. LIVRABLES ET CRITÈRES DE VALIDATION

### 8.1 Livrables du projet

| Livrable | Fichier | Description |
|----------|---------|-------------|
| Interface de correction | `ICorrectionDonnees.java` | 20 signatures + JavaDoc |
| Implémentation | `CorrectionDonnees.java` | Logique des 20 corrections + 5 dictionnaires |
| Entité Pilote | `Pilote.java` | Attributs + constructeurs + validate() + Serializable |
| Entité Véhicule | `Vehicule.java` | Attributs + constructeurs + validate() + Serializable |
| Entité Course | `Course.java` | Attributs + constructeurs + validate() + Serializable |
| Entité PitStop | `PitStop.java` | Attributs + constructeurs + validate() + Serializable |
| Entité Entretien | `Entretien.java` | Attributs + constructeurs + validate() + Serializable |
| Données de test | `DonneesBrutes.java` | 28 enregistrements bruts avec erreurs intentionnelles |
| Pipeline principal | `Main.java` | Orchestration complète + rapport + export JSON |
| Export corrigé | `donnees_corrigees.json` | Données post-correction au format JSON |
| Journal d'audit | `corrections_log.txt` | Traçabilité horodatée de toutes les corrections |
| Documentation | `CAHIER_DES_CHARGES.md` | Présent document |

### 8.2 Critères de validation fonctionnelle

| Critère | Seuil | Méthode de vérification |
|---------|-------|------------------------|
| Couverture des méthodes | 20/20 méthodes implémentées | Revue de code |
| Compilation sans erreur | 0 erreur javac | `javac *.java` |
| Aucune NullPointerException | 0 NPE sur entrées null | Tests cas CAS_NOM |
| Taux de correction pilotes | ≥ 6/8 | Exécution Main + rapport |
| Taux de correction véhicules | ≥ 3/5 | Exécution Main + rapport |
| Taux de correction courses | ≥ 3/5 | Exécution Main + rapport |
| Taux de correction pit stops | ≥ 3/6 | Exécution Main + rapport |
| Taux de correction entretiens | ≥ 3/4 | Exécution Main + rapport |
| JSON valide | Parseable sans erreur | Validation JSON lint |
| Log complet | ≥ 1 entrée par correction | Inspection corrections_log.txt |

### 8.3 Critères de qualité technique

- Séparation stricte interface / implémentation (`ICorrectionDonnees` / `CorrectionDonnees`)
- Aucune dépendance externe (JDK standard uniquement)
- Chaque entité implémente `Serializable` avec `serialVersionUID` déclaré
- JavaDoc présent sur toutes les méthodes de l'interface
- Format de log uniforme sur les 20 méthodes
- Dictionnaires déclarés `static final` et initialisés en bloc `static`

### 8.4 Évolutions prévues (v2.0)

| Évolution | Priorité | Description |
|-----------|----------|-------------|
| Persistance JPA | P1 | Remplacement de la sérialisation par Hibernate/JPA |
| Tests JUnit 5 | P1 | Automatisation des 80 cas de test du plan de tests |
| Export Gson | P2 | Remplacement du JSON manuel par la bibliothèque Gson |
| API REST Spring Boot | P2 | Exposition des corrections via endpoints HTTP |
| Dashboard React | P3 | Interface de visualisation des données corrigées |
| Connecteur CSV | P3 | Import direct depuis fichiers CSV des écuries |

---

*Fin du cahier des charges — Version 1.0.0*
*Document généré le 02 juin 2026*
