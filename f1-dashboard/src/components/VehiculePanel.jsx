import React, { useState } from 'react'
import { VEHICULES } from '../data/mockData'
import { useCountUp } from '../hooks/useCountUp'
import { Gauge, Weight, Zap, Settings } from 'lucide-react'

const EQUIPE_COLORS = {
  'Red Bull Racing':       '#3671C6',
  'Mercedes-AMG Petronas': '#27F4D2',
  'Scuderia Ferrari':      '#E8002D',
  'McLaren F1 Team':       '#FF8000',
  'Aston Martin Aramco':   '#358C75',
}

/** Barre de stat comparative */
function StatBar({ value, max, color, label, unit, delay }) {
  const [w, setW] = useState(0)
  const count = useCountUp(value, 1000, delay, 0)

  React.useEffect(() => {
    const t = setTimeout(() => setW((value / max) * 100), delay + 100)
    return () => clearTimeout(t)
  }, [value, max, delay])

  return (
    <div className="space-y-0.5">
      <div className="flex justify-between text-[9px] font-mono">
        <span className="text-gray-600 flex items-center gap-1">{label}</span>
        <span style={{ color }} className="font-bold">{count} {unit}</span>
      </div>
      <div className="h-1 bg-gray-800 rounded-full overflow-hidden">
        <div className="h-full rounded-full transition-all duration-[1000ms] ease-out"
             style={{ width:`${w}%`, background:`linear-gradient(90deg,${color}55,${color})`,
                      boxShadow:`0 0 4px ${color}` }} />
      </div>
    </div>
  )
}

/** Monoplace SVG schématique */
function CarSchematic({ color }) {
  return (
    <svg viewBox="0 0 160 50" width="140" height="44" className="mx-auto">
      {/* Corps */}
      <path d="M15 28 Q22 18 45 17 L108 17 Q130 17 142 24 L146 28 Q142 33 108 33 L45 33 Q22 33 15 28Z"
            fill={color} opacity="0.88"/>
      {/* Nez */}
      <path d="M140 23 L150 27 L144 28Z" fill={color}/>
      {/* Cockpit */}
      <path d="M68 17 Q75 10 92 10 Q104 10 110 17Z" fill="#0a0a0a" opacity="0.9"/>
      <path d="M68 17 Q75 11 92 11 Q104 11 110 17" stroke={color} strokeWidth="0.8" fill="none" opacity="0.4"/>
      {/* Aileron avant haut */}
      <rect x="127" y="30" width="20" height="2.5" rx="1" fill={color} opacity="0.7"/>
      <rect x="131" y="26" width="13" height="4" rx="1" fill={color} opacity="0.5"/>
      {/* Aileron arrière */}
      <rect x="8"  y="19" width="17" height="2.5" rx="1" fill={color} opacity="0.7"/>
      <rect x="10" y="22" width="13" height="4" rx="1" fill={color} opacity="0.5"/>
      {/* Roues */}
      {[[38,33],[120,33]].map(([cx,cy],i) => (
        <g key={i}>
          <circle cx={cx} cy={cy} r="8" fill="#1a1a1a" stroke="#2a2a2a" strokeWidth="1.5"/>
          <circle cx={cx} cy={cy} r="4.5" fill="#111" stroke={color} strokeWidth="1" opacity="0.7"/>
          <circle cx={cx} cy={cy} r="1.5" fill={color} opacity="0.6"/>
        </g>
      ))}
      {/* Halo */}
      <path d="M71 17 Q85 13 100 17" stroke="#FFD700" strokeWidth="2.5" fill="none"
            strokeLinecap="round" opacity="0.7"
            style={{ filter:'drop-shadow(0 0 3px #FFD700)' }}/>
      {/* Flamme */}
      <ellipse cx="11" cy="27" rx="6" ry="2.5" fill="#ff6600" opacity="0.5"
               style={{ filter:'blur(1px)' }}/>
      <ellipse cx="8" cy="27" rx="4" ry="1.5" fill="#FFD700" opacity="0.4"
               style={{ filter:'blur(0.5px)' }}/>
      {/* Neon sous le corps */}
      <path d="M45 33 L108 33" stroke={color} strokeWidth="1.5" opacity="0.3"
            style={{ filter:`drop-shadow(0 0 4px ${color})` }}/>
    </svg>
  )
}

function VehiculeCard({ v, idx, isSelected, onClick }) {
  const color = EQUIPE_COLORS[v.constructeur] || '#E8002D'

  return (
    <div onClick={onClick}
         className="card-bg rounded-xl border overflow-hidden cursor-pointer transition-all duration-300"
         style={{ borderColor: isSelected ? color : color + '44',
                  boxShadow:   isSelected ? `0 0 24px ${color}55, inset 0 0 30px ${color}08` : 'none',
                  transform:   isSelected ? 'scale(1.02)' : 'scale(1)' }}>

      <div className="h-0.5" style={{ background: `linear-gradient(90deg,transparent,${color},transparent)` }}/>

      <div className="p-4 flex flex-col gap-3">
        {/* Header */}
        <div className="flex justify-between items-start">
          <div>
            <div className="text-white font-black text-lg tracking-widest"
                 style={{ color, textShadow:`0 0 12px ${color}` }}>{v.modele}</div>
            <div className="text-gray-500 text-[10px] font-mono">{v.constructeur}</div>
          </div>
          <div className="text-[10px] px-2 py-0.5 rounded font-bold"
               style={{ color, background: color+'18', border:`1px solid ${color}44` }}>
            {v.annee}
          </div>
        </div>

        {/* Schéma monoplace */}
        <div className="py-1" style={{ filter:`drop-shadow(0 0 6px ${color}44)` }}>
          <CarSchematic color={color} />
        </div>

        {/* Stats avec barres */}
        <div className="space-y-2">
          <StatBar value={v.puissance} max={1100} color={color}
                   label={<><Zap size={8}/> Puissance</>} unit="CV" delay={200 + idx*80}/>
          <StatBar value={v.poids}     max={820}  color="#FFD700"
                   label={<><Weight size={8}/> Poids</>}   unit="kg" delay={350 + idx*80}/>
          <StatBar value={Math.round(v.cx*100)} max={100} color="#00aaff"
                   label={<><Gauge size={8}/> Cx ×100</>}  unit=""   delay={500 + idx*80}/>
        </div>

        {/* Détails dépliables */}
        <div className="overflow-hidden transition-all duration-300"
             style={{ maxHeight: isSelected ? '80px' : '0px', opacity: isSelected ? 1 : 0 }}>
          <div className="border-t border-gray-800 pt-2 grid grid-cols-2 gap-x-4 gap-y-1">
            {[
              ['Moteur',      v.moteur.replace('Moteur à Combustion Interne','ICE')],
              ['Cylindrée',  `${v.cylindree} L`],
              ['Empattement',`${v.empattement} mm`],
              ['Cx',          v.cx],
            ].map(([k,val]) => (
              <div key={k} className="flex justify-between text-[9px] font-mono">
                <span className="text-gray-600">{k}</span>
                <span style={{ color }} className="font-bold truncate ml-1">{val}</span>
              </div>
            ))}
          </div>
        </div>

        {/* Settings icon */}
        <div className="flex justify-center">
          <Settings size={10} className="text-gray-700 transition-transform duration-300"
                    style={{ transform: isSelected ? 'rotate(180deg)' : 'rotate(0)' }}/>
        </div>
      </div>
    </div>
  )
}

export default function VehiculePanel() {
  const [selected, setSelected] = useState(null)

  return (
    <section className="px-6 py-4">
      <div className="max-w-screen-2xl mx-auto">
        <h2 className="text-[#FFD700] text-xs tracking-[0.3em] font-bold text-neon-gold mb-3">
          ▶ MONOPLACES — DONNÉES TECHNIQUES CORRIGÉES
          <span className="text-gray-600 font-normal normal-case tracking-normal ml-2">
            — cliquez pour les détails
          </span>
        </h2>
        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-3">
          {VEHICULES.map((v, i) => (
            <VehiculeCard key={v.id} v={v} idx={i}
                          isSelected={selected === v.id}
                          onClick={() => setSelected(selected === v.id ? null : v.id)} />
          ))}
        </div>
      </div>
    </section>
  )
}
