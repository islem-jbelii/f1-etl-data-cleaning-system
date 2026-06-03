// ─── Données corrigées F1 2024 ─────────────────────────────────────────────

export const PILOTES = [
  { id:1, nom:'Verstappen', prenom:'Max',      age:26, poids:67.0,  equipe:'Red Bull Racing',       nat:'🇳🇱 Néerlandais', numero:1,  points:575.5, victoires:57, pole:12, podiums:21, dnf:1  },
  { id:2, nom:'Hamilton',   prenom:'Lewis',     age:39, poids:73.2,  equipe:'Mercedes-AMG Petronas', nat:'🇬🇧 Britannique', numero:44, points:103.0, victoires:103,pole:104,podiums:191,dnf:2 },
  { id:3, nom:'Leclerc',    prenom:'Charles',   age:26, poids:68.0,  equipe:'Scuderia Ferrari',      nat:'🇲🇨 Monégasque',  numero:16, points:356.0, victoires:6,  pole:24, podiums:40, dnf:3  },
  { id:4, nom:'Norris',     prenom:'Lando',     age:24, poids:70.0,  equipe:'McLaren F1 Team',       nat:'🇬🇧 Britannique', numero:4,  points:310.5, victoires:3,  pole:5,  podiums:17, dnf:2  },
  { id:6, nom:'Alonso',     prenom:'Fernando',  age:42, poids:68.0,  equipe:'Aston Martin Aramco',   nat:'🇪🇸 Espagnol',    numero:14, points:62.0,  victoires:32, pole:22, podiums:106,dnf:4  },
  { id:7, nom:'Sainz',      prenom:'Carlos',    age:29, poids:66.0,  equipe:'Scuderia Ferrari',      nat:'🇪🇸 Espagnol',    numero:55, points:200.0, victoires:4,  pole:6,  podiums:24, dnf:2  },
  { id:8, nom:'Russell',    prenom:'George',    age:26, poids:70.0,  equipe:'Mercedes-AMG Petronas', nat:'🇬🇧 Britannique', numero:63, points:154.0, victoires:2,  pole:3,  podiums:14, dnf:1  },
]

export const VEHICULES = [
  { id:1, modele:'RB20',  constructeur:'Red Bull Racing',       puissance:1000, poids:798.0, moteur:'V6 Turbo Hybride',           annee:2024, cylindree:1.6, empattement:3600, cx:0.82 },
  { id:2, modele:'W15',   constructeur:'Mercedes-AMG Petronas', puissance:990,  poids:800.0, moteur:'V6 Turbo Hybride',           annee:2024, cylindree:1.6, empattement:3573, cx:0.85 },
  { id:3, modele:'SF-24', constructeur:'Scuderia Ferrari',      puissance:1020, poids:798.0, moteur:'V6 Turbo Hybride',           annee:2024, cylindree:1.6, empattement:3612, cx:0.83 },
  { id:4, modele:'MCL38', constructeur:'McLaren F1 Team',       puissance:1020, poids:797.9, moteur:'Moteur Hybride Turbo',       annee:2024, cylindree:1.6, empattement:3596, cx:0.81 },
  { id:5, modele:'AMR24', constructeur:'Aston Martin Aramco',   puissance:950,  poids:798.0, moteur:'Moteur à Combustion Interne',annee:2024, cylindree:1.6, empattement:3588, cx:0.88 },
]

export const COURSES = [
  { id:1, nomGP:'Grand Prix de Monaco',     circuit:'Circuit de Monaco',              date:'2024-05-26', tours:78, vainqueur:'Verstappen', temps:5580.5, meteo:'☀️ Sec',   temperature:24 },
  { id:2, nomGP:'Grand Prix de Bahreïn',    circuit:'Bahrain International Circuit',  date:'2024-03-02', tours:57, vainqueur:'Verstappen', temps:5412.0, meteo:'🌙 Nuit',  temperature:28 },
  { id:3, nomGP:"Grand Prix d'Australie",   circuit:'Albert Park Circuit',            date:'2024-03-24', tours:58, vainqueur:'Verstappen', temps:5601.3, meteo:'☀️ Sec',   temperature:22 },
  { id:4, nomGP:"Grand Prix d'Espagne",     circuit:'Circuit de Barcelona-Catalunya', date:'2024-06-23', tours:66, vainqueur:'Verstappen', temps:5487.2, meteo:'⛅ Nuageux',temperature:26 },
  { id:5, nomGP:'Grand Prix de Spa',        circuit:'Circuit de Spa-Francorchamps',   date:'2024-07-28', tours:44, vainqueur:'Hamilton',   temps:5302.1, meteo:'🌧️ Pluie',  temperature:18 },
]

export const PIT_STOPS = [
  { id:1, pilote:'Verstappen', tour:23, heure:'14:32:10', duree:2.3,  type:'Pneumatiques',   pneus:'Soft',          lap_before:'1:12.340', lap_after:'1:11.892' },
  { id:2, pilote:'Hamilton',   tour:30, heure:'15:10:45', duree:2.0,  type:'Pneumatiques',   pneus:'Medium',        lap_before:'1:13.100', lap_after:'1:12.788' },
  { id:3, pilote:'Leclerc',    tour:41, heure:'15:42:00', duree:2.4,  type:'Réparation',     pneus:'Hard',          lap_before:'1:12.900', lap_after:'1:13.200' },
  { id:4, pilote:'Norris',     tour:18, heure:'13:55:00', duree:3.5,  type:'Ravitaillement', pneus:'Intermédiaire', lap_before:'1:18.400', lap_after:'1:14.100' },
  { id:5, pilote:'Sainz',      tour:55, heure:'16:05:33', duree:2.1,  type:'Pneumatiques',   pneus:'Pluie',         lap_before:'1:15.700', lap_after:'1:14.980' },
  { id:6, pilote:'Russell',    tour:12, heure:'13:20:00', duree:2.8,  type:'Pneumatiques',   pneus:'Soft',          lap_before:'1:12.500', lap_after:'1:12.010' },
]

export const LIVE_TIMING = [
  { pos:1, pilote:'Verstappen', numero:1,  equipe:'Red Bull Racing',       couleur:'#3671C6', gap:'LEADER',   lastLap:'1:11.892', secteur1:'24.1', secteur2:'28.3', secteur3:'19.4', pneus:'S', tour:55, drs:true  },
  { pos:2, pilote:'Norris',     numero:4,  equipe:'McLaren F1 Team',       couleur:'#FF8000', gap:'+3.421',   lastLap:'1:12.104', secteur1:'24.3', secteur2:'28.4', secteur3:'19.4', pneus:'S', tour:55, drs:true  },
  { pos:3, pilote:'Leclerc',    numero:16, equipe:'Scuderia Ferrari',      couleur:'#E8002D', gap:'+7.840',   lastLap:'1:12.340', secteur1:'24.5', secteur2:'28.5', secteur3:'19.3', pneus:'M', tour:55, drs:false },
  { pos:4, pilote:'Sainz',      numero:55, equipe:'Scuderia Ferrari',      couleur:'#E8002D', gap:'+12.130',  lastLap:'1:12.788', secteur1:'24.6', secteur2:'28.7', secteur3:'19.5', pneus:'M', tour:54, drs:false },
  { pos:5, pilote:'Russell',    numero:63, equipe:'Mercedes-AMG Petronas', couleur:'#27F4D2', gap:'+18.440',  lastLap:'1:13.100', secteur1:'24.8', secteur2:'28.9', secteur3:'19.4', pneus:'H', tour:54, drs:false },
  { pos:6, pilote:'Hamilton',   numero:44, equipe:'Mercedes-AMG Petronas', couleur:'#27F4D2', gap:'+24.210',  lastLap:'1:13.450', secteur1:'25.0', secteur2:'29.1', secteur3:'19.4', pneus:'H', tour:53, drs:false },
  { pos:7, pilote:'Alonso',     numero:14, equipe:'Aston Martin Aramco',   couleur:'#358C75', gap:'+31.780',  lastLap:'1:13.890', secteur1:'25.2', secteur2:'29.3', secteur3:'19.4', pneus:'H', tour:53, drs:false },
]

export const CORRECTIONS = [
  { id:1,  probleme:'Casse incohérente du nom',           brut:'"VERSTAPPEN"',        corrige:'"Verstappen"',                 statut:'ok',   methode:'corrigerNom'            },
  { id:2,  probleme:'Âge manquant / invalide',            brut:'"N/A"',               corrige:'25 (défaut)',                  statut:'ok',   methode:'corrigerAgeManquant'    },
  { id:3,  probleme:'Poids avec unité',                   brut:'"67 kg"',             corrige:'67.0',                         statut:'ok',   methode:'extrairePoids'          },
  { id:4,  probleme:'Code nationalité non normalisé',     brut:'"NED"',               corrige:'"Néerlandais"',                statut:'ok',   methode:'normaliserNationalite'  },
  { id:5,  probleme:'Points avec virgule / négatifs',     brut:'"575,5"',             corrige:'575.5',                        statut:'ok',   methode:'corrigerPoints'         },
  { id:6,  probleme:'IDs en doublon',                     brut:'[1,2,1,3]',           corrige:'[1,2,3]',                      statut:'ok',   methode:'supprimerDoublonId'     },
  { id:7,  probleme:'Nom complet non séparé',             brut:'"Hamilton, Lewis"',   corrige:'["Lewis","Hamilton"]',         statut:'ok',   methode:'separerNomPrenom'       },
  { id:8,  probleme:'Temps au tour format varié',         brut:'"1:23.456"',          corrige:'83.456 sec',                   statut:'ok',   methode:'convertirTempsAuTour'   },
  { id:9,  probleme:'Puissance unité mélangée',           brut:'"750 kW"',            corrige:'1020 CV',                      statut:'ok',   methode:'normaliserPuissance'    },
  { id:10, probleme:'Année hors plage F1',                brut:'"20021"',             corrige:'2024 (défaut)',                statut:'ok',   methode:'validerAnnee'           },
  { id:11, probleme:'Constructeur mal orthographié',      brut:'"Ferrrari"',          corrige:'"Scuderia Ferrari"',           statut:'ok',   methode:'corrigerConstructeur'   },
  { id:12, probleme:'ID pilote hors référentiel',         brut:'99',                  corrige:'-1',                           statut:'warn', methode:'validerIdPilote'        },
  { id:13, probleme:'Abréviation type moteur',            brut:'"V6T"',               corrige:'"V6 Turbo Hybride"',           statut:'ok',   methode:'expandTypeMoteur'       },
  { id:14, probleme:'Poids véhicule en tonnes',           brut:'"0.8t"',              corrige:'800.0 kg',                     statut:'ok',   methode:'convertirPoidsVehicule' },
  { id:15, probleme:'Date format non-ISO',                brut:'"15/03/2024"',        corrige:'"2024-03-15"',                 statut:'ok',   methode:'normaliserDate'         },
  { id:16, probleme:'Circuit nom incomplet / mal formaté',brut:'"spa-FRANCORCHAMPS"', corrige:'"Circuit de Spa-Francorchamps"',statut:'ok',  methode:'normaliserCircuit'      },
  { id:17, probleme:'Alias pilote (trigramme/numéro)',    brut:'"VER"',               corrige:'"Verstappen"',                 statut:'ok',   methode:'resoudreAliasPilote'    },
  { id:18, probleme:'Nombre de tours négatif',            brut:'"-5"',                corrige:'0',                            statut:'ok',   methode:'corrigerNombreTours'    },
  { id:19, probleme:'Durée format textuel composite',     brut:'"1h30"',              corrige:'5400.0 sec',                   statut:'ok',   methode:'normaliserDuree'        },
  { id:20, probleme:'Date/heure incomplète',              brut:'"2024-03-15"',        corrige:'"2024-03-15T00:00:00"',        statut:'ok',   methode:'completerDateHeure'     },
]

export const STATS = [
  { label:'Pilotes',    icon:'👤', total:8,  corriges:7, couleur:'#E8002D' },
  { label:'Véhicules',  icon:'🚗', total:5,  corriges:3, couleur:'#FFD700' },
  { label:'Courses',    icon:'🏁', total:5,  corriges:3, couleur:'#00ff88' },
  { label:'Pit Stops',  icon:'⏱',  total:6,  corriges:3, couleur:'#00aaff' },
  { label:'Entretiens', icon:'🔧', total:4,  corriges:3, couleur:'#aa44ff' },
]

export const ERREURS_PAR_CATEGORIE = [
  { name:'Noms/Texte',  value:6, fill:'#E8002D' },
  { name:'Dates',       value:4, fill:'#FFD700' },
  { name:'Numériques',  value:5, fill:'#00ff88' },
  { name:'Référentiels',value:3, fill:'#00aaff' },
  { name:'Unités',      value:4, fill:'#aa44ff' },
]

