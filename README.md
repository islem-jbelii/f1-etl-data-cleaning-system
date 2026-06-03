# 🏎️ F1 Data Correction System

> Système complet de correction et structuration de données pour un championnat de Formule 1,  
> avec pipeline Java backend et dashboard React interactif.

---

## 📋 Table des matières

- [Présentation](#présentation)
- [Architecture du projet](#architecture-du-projet)
- [Partie Java — Backend](#partie-java--backend)
- [Partie React — Dashboard](#partie-react--dashboard)
- [Installation et lancement](#installation-et-lancement)
- [Exemples de corrections](#exemples-de-corrections)
- [Fichiers générés](#fichiers-générés)
- [Technologies utilisées](#technologies-utilisées)
- [Structure des fichiers](#structure-des-fichiers)

---

## Présentation

Ce projet simule un **pipeline de qualité des données** pour un championnat F1.  
Les données brutes (noms mal formatés, dates incohérentes, unités mélangées, doublons…)  
sont automatiquement détectées, corrigées et exportées.

Le projet est divisé en deux couches indépendantes :

| Couche | Technologie | Rôle |
|--------|-------------|------|
| **Backend** | Java 17 | Correction des données, validation, export JSON |
| **Frontend** | React 18 + Vite | Visualisation interactive des résultats |

---

## Architecture du projet

```
projet_java/
│
├── 📦 Backend Java
│   ├── ICorrectionDonnees.java      ← Interface : 20 méthodes de correction
│   ├── CorrectionDonnees.java       ← Implémentation avec dictionnaires et regex
│   ├── Pilote.java                  ← Entité pilote (Serializable + validate)
│   ├── Vehicule.java                ← Entité véhicule (Serializable + validate)
│   ├── Course.java                  ← Entité course (Serializable + validate)
│   ├── PitStop.java                 ← Entité arrêt aux stands (Serializable + validate)
│   ├── Entretien.java               ← Entité entretien technique (Serializable + validate)
│   ├── DonneesBrutes.java           ← 28 enregistrements bruts volontairement erronés
│   └── Main.java                    ← Pipeline principal : correction → rapport → export
│
├── 📊 Sorties générées
│   ├── donnees_corrigees.json       ← Export JSON des 5 entités corrigées
│   └── corrections_log.txt          ← Journal d'audit horodaté
│
├── 📄 Documentation
│   ├── README.md                    ← Ce fichier
│   └── CAHIER_DES_CHARGES.md        ← Spécifications complètes (8 sections)
│
└── 🖥️ Frontend React
    └── f1-dashboard/
        ├── src/
        │   ├── components/          ← 13 composants React
        │   ├── data/mockData.js     ← Données corrigées F1 2024
        │   ├── hooks/useCountUp.js  ← Hook d'animation numérique
        │   ├── App.jsx
        │   └── index.css
        ├── package.json
        └── vite.config.js
```

---

## Partie Java — Backend

### Les 20 méthodes de correction (`ICorrectionDonnees`)

| # | Méthode | Entrée exemple | Sortie |
|---|---------|----------------|--------|
| 1 | `corrigerNom` | `"VERSTAPPEN"` | `"Verstappen"` |
| 2 | `corrigerAgeManquant` | `"N/A"` | `25` |
| 3 | `extrairePoids` | `"68 lbs"` | `30.84` |
| 4 | `normaliserNationalite` | `"NED"` | `"Néerlandais"` |
| 5 | `corrigerPoints` | `"575,5"` | `575.5` |
| 6 | `supprimerDoublonId` | `[1,2,1,3]` | `[1,2,3]` |
| 7 | `separerNomPrenom` | `"Hamilton, Lewis"` | `["Lewis","Hamilton"]` |
| 8 | `convertirTempsAuTour` | `"1:23.456"` | `83.456` |
| 9 | `normaliserPuissance` | `"750 kW"` | `1020` |
| 10 | `validerAnnee` | `"20021"` | `2024` |
| 11 | `corrigerConstructeur` | `"Ferrrari"` | `"Scuderia Ferrari"` |
| 12 | `validerIdPilote` | `99, [1..8]` | `-1` |
| 13 | `expandTypeMoteur` | `"V6T"` | `"V6 Turbo Hybride"` |
| 14 | `convertirPoidsVehicule` | `"0.8t"` | `800.0` |
| 15 | `normaliserDate` | `"15/03/2024"` | `"2024-03-15"` |
| 16 | `normaliserCircuit` | `"spa-FRANCORCHAMPS"` | `"Circuit de Spa-Francorchamps"` |
| 17 | `resoudreAliasPilote` | `"VER"` | `"Verstappen"` |
| 18 | `corrigerNombreTours` | `"-5"` | `0` |
| 19 | `normaliserDuree` | `"1h30"` | `5400.0` |
| 20 | `completerDateHeure` | `"2024-03-15"` | `"2024-03-15T00:00:00"` |

### Les 5 entités métier

Chaque entité implémente `java.io.Serializable` et expose une méthode `validate()`  
qui retourne une `List<String>` d'erreurs résiduelles.

```
Pilote     → id, nom, prenom, age, poids, nationalite, equipe, numeroVoiture, points, victoires, anneeDebut
Vehicule   → id, modele, constructeur, puissance, poids, typeMoteur, anneeFabrication, cylindree, transmission
Course     → id, nomGrandPrix, circuit, date, nombreTours, vainqueur, tempsTotal
PitStop    → id, idPilote, tour, heure, duree, typeArret, pneumatiquesMontes
Entretien  → id, idVehicule, typeTravaux, duree, date, technicienResponsable
```

### Résultats du pipeline (dernière exécution)

```
═══════════════════════════════════════
   RAPPORT DE CORRECTION F1 2024
═══════════════════════════════════════
📊 PILOTES    : 7/8  corrigés  (2 erreurs résiduelles)
🚗 VÉHICULES  : 3/5  corrigés  (2 erreurs résiduelles)
🏁 COURSES    : 3/5  corrigés  (2 erreurs résiduelles)
⏱  PIT STOPS  : 3/6  corrigés  (3 erreurs résiduelles)
🔧 ENTRETIENS : 3/4  corrigés  (1 erreur  résiduelle)
───────────────────────────────────────
✅ TOTAL : 27 corrections appliquées
═══════════════════════════════════════
```

---

## Partie React — Dashboard

Interface de visualisation à thème **carbone / rouge Ferrari / or** avec :

### Composants (13)

| Composant | Description |
|-----------|-------------|
| `Header` | Logo F1, voiture animée traversant l'écran, speedometer RPM, badge LIVE |
| `StatsBar` | 5 jauges speedometer SVG avec compteurs animés (0 → valeur) |
| `LiveTimingBoard` | Tableau de timing live : 7 colonnes, gaps fluctuants, DRS, secteurs |
| `PiloteCard` | 7 cartes pilotes, casques SVG colorés par écurie, barre de points animée |
| `VehiculePanel` | 5 fiches monoplaces, schéma SVG, barres puissance/poids/Cx |
| `CircuitMap` | Tracés SVG animés des 5 circuits, données techniques dépliables |
| `PitStopPanel` | 6 cards avec pneus rotatifs, barres de durée chrono, récap min/moy/max |
| `CorrectionTable` | 20 règles filtrables, effet hover : valeur barrée → valeur corrigée |
| `ChartSection` | 3 onglets Recharts : points pilotes / erreurs par catégorie / puissance |
| `LogStream` | Terminal macOS rejouant les logs Java, filtrable, téléchargeable |
| `ParticleCanvas` | Canvas confettis podium en fond (55 particules, RAF) |
| `CheckeredSeparator` | Séparateur damier défilant avec drapeaux SVG animés |
| `RadioToast` | Notifications F1 Radio séquentielles style ingénieur de course |

### Animations CSS notables

- `@keyframes drive` — voiture traversant l'écran (2 voitures décalées)
- `@keyframes scanLine` — ligne de scan CRT sur toute la page
- `@keyframes dashDraw` — tracé de circuit qui se dessine progressivement
- `@keyframes checkerScroll` — damier défilant horizontal
- `@keyframes tyreSpin` — rotation continue des icônes pneu
- `@keyframes lightOn` — séquence feux de départ F1

### Hook personnalisé

```js
// useCountUp(target, duration, delay, decimals)
// Anime un nombre de 0 → target avec easing easeOutExpo via requestAnimationFrame
const value = useCountUp(575.5, 1200, 300, 1)  // → 575.5 en 1.2s après 300ms
```

---

## Installation et lancement

### Backend Java

```bash
# Compiler tous les fichiers
javac -encoding UTF-8 *.java

# Lancer le pipeline
java -cp . Main
```

Sortie : rapport console + `donnees_corrigees.json` + `corrections_log.txt`

### Frontend React

```bash
cd f1-dashboard

# Installer les dépendances
npm install

# Démarrer le serveur de développement
npm run dev
# → http://localhost:5173

# Build de production
npm run build
```

> **Prérequis** : Java 17+, Node.js 18+, npm 9+

---

## Exemples de corrections

### Données brutes → données corrigées

```
Pilote brut    : id=1 | "VERSTAPPEN" | age="N/A" | "67 kg" | "NED" | "Red Bull Racing" | pts="575,5"
Pilote corrigé : id=1 | "Verstappen" | age=25    | 67.0    | "Néerlandais"              | pts=575.5

Véhicule brut    : "SF-24" | "Ferrrari" | "1020CV" | "0.8t"  | "V6T"  | annee="20021"
Véhicule corrigé : "SF-24" | "Scuderia Ferrari" | 1020    | 800.0 | "V6 Turbo Hybride" | annee=2024

Course brute    : circuit="spa-FRANCORCHAMPS" | date="28/07/2024" | vainqueur="HAM"
Course corrigée : circuit="Circuit de Spa-Francorchamps" | date="2024-07-28" | vainqueur="Hamilton"

PitStop brut    : heure="" | duree="0.04min" | pneus=""
PitStop corrigé : heure="00:00:00" | duree=2.4 | pneus="INCONNU"

Entretien brut    : date="N/A" | duree="1h30" | technicien=""
Entretien corrigé : date="1970-01-01" | duree=1.5h | technicien="INCONNU"
```

---

## Fichiers générés

### `donnees_corrigees.json`

```json
{
  "pilotes":    [ { "id": 1, "nom": "Verstappen", "prenom": "Max", ... } ],
  "vehicules":  [ { "id": 1, "modele": "RB20", "constructeur": "Red Bull Racing", ... } ],
  "courses":    [ { "id": 1, "nomGrandPrix": "Grand Prix de Monaco", ... } ],
  "pitStops":   [ { "id": 1, "idPilote": 1, "tour": 23, "duree": 2.3, ... } ],
  "entretiens": [ { "id": 1, "idVehicule": 1, "typeTravaux": "Révision moteur", ... } ]
}
```

### `corrections_log.txt`

```
[2026-06-03 10:15:23][INFO] === Démarrage du système de correction F1 ===
[2026-06-03 10:15:23][INFO] [LOG][corrigerNom] Input: VERSTAPPEN | Output: Verstappen | Statut: CORRIGÉ
[2026-06-03 10:15:23][INFO] [LOG][normaliserNationalite] Input: NED | Output: Néerlandais | Statut: CORRIGÉ
[2026-06-03 10:15:23][WARNING] [DOUBLON] Pilote id=1 déjà traité — ligne ignorée
...
[2026-06-03 10:15:24][INFO] === Fin du traitement — 27 corrections appliquées ===
```

---

## Technologies utilisées

### Backend

| Technologie | Version | Usage |
|-------------|---------|-------|
| Java | 17+ | Langage principal |
| java.util.logging | JDK | Journalisation |
| java.util.regex | JDK | Parsing des formats variés |
| java.io.Serializable | JDK | Sérialisation des entités |
| java.util (LinkedHashMap, LinkedHashSet) | JDK | Dictionnaires et déduplication |

### Frontend

| Technologie | Version | Usage |
|-------------|---------|-------|
| React | 18.2 | UI déclarative |
| Vite | 5.1 | Build tool et dev server |
| Tailwind CSS | 3.4 | Styles utilitaires |
| Recharts | 2.10 | Graphiques (Bar, Pie, Line) |
| lucide-react | 0.344 | Icônes SVG |

---

## Structure des fichiers

```
projet_java/
├── ICorrectionDonnees.java      (interface — 20 signatures + JavaDoc)
├── CorrectionDonnees.java       (implémentation — regex, 5 dictionnaires, Logger)
├── Pilote.java                  (entité — 11 champs, validate(), Serializable)
├── Vehicule.java                (entité —  9 champs, validate(), Serializable)
├── Course.java                  (entité —  7 champs, validate(), Serializable)
├── PitStop.java                 (entité —  7 champs, validate(), Serializable)
├── Entretien.java               (entité —  6 champs, validate(), Serializable)
├── DonneesBrutes.java           (28 enregistrements bruts avec erreurs commentées)
├── Main.java                    (pipeline : correction → validation → rapport → JSON)
├── donnees_corrigees.json       (sortie — 5 entités au format JSON, UTF-8)
├── corrections_log.txt          (sortie — journal horodaté, java.util.logging)
├── CAHIER_DES_CHARGES.md        (documentation — 8 sections, 80 cas de test)
├── README.md                    (ce fichier)
└── f1-dashboard/
    ├── package.json
    ├── vite.config.js
    ├── tailwind.config.js
    ├── index.html
    └── src/
        ├── App.jsx
        ├── index.css              (animations CSS : drive, scanLine, dashDraw…)
        ├── main.jsx
        ├── components/
        │   ├── Header.jsx         (voiture animée, speedometer RPM)
        │   ├── StatsBar.jsx       (5 jauges speedometer SVG)
        │   ├── LiveTimingBoard.jsx (timing live, gaps fluctuants, DRS)
        │   ├── PiloteCard.jsx     (casques SVG, barre de points)
        │   ├── VehiculePanel.jsx  (schéma monoplace, stats techniques)
        │   ├── CircuitMap.jsx     (tracés SVG animés, données dépliables)
        │   ├── PitStopPanel.jsx   (pneus rotatifs, barres chrono)
        │   ├── CorrectionTable.jsx(effet hover valeur barrée → corrigée)
        │   ├── ChartSection.jsx   (3 onglets Recharts)
        │   ├── LogStream.jsx      (terminal, filtres, téléchargement)
        │   ├── ParticleCanvas.jsx (confettis canvas RAF)
        │   ├── CheckeredSeparator.jsx (damier défilant)
        │   └── RadioToast.jsx     (notifications F1 Radio)
        ├── data/
        │   └── mockData.js        (données F1 2024 corrigées)
        └── hooks/
            └── useCountUp.js      (animation numérique easeOutExpo)
```

---

*Projet réalisé en Java 17 + React 18 · Saison F1 2024*
