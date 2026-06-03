import React, { useState } from 'react'
import { PILOTES } from '../data/mockData'
import { useCountUp } from '../hooks/useCountUp'
import { TrendingUp } from 'lucide-react'

const EQUIPE_COLORS = {
  'Red Bull Racing':       '#3671C6',
  'Mercedes-AMG Petronas': '#27F4D2',
  'Scuderia Ferrari':      '#E8002D',
  'McLaren F1 Team':       '#FF8000',
  'Aston Martin Aramco':   '#358C75',
}

/** Casque F1 SVG enrichi avec reflets */
function HelmetSVG({ color, numero, animate }) {
  return (
    <svg viewBox="0 0 80 80" width="68" height="68">
      {/* Ombre portée */}
      <ellipse cx="40" cy="72" rx="22" ry="4" fill="#000" opacity="0.3"/>
      {/* Corps casque */}
      <ellipse cx="40" cy="44" rx="28" ry="26" fill={color} opacity="0.92"/>
      {/* Reflet haut gauche */}
      <ellipse cx="30" cy="28" rx="8" ry="5" fill="white" opacity="0.12" transform="rotate(-20,30,28)"/>
      {/* Bord neon */}
      <ellipse cx="40" cy="44" rx="28" ry="26" fill="none" stroke={color} strokeWidth="1.5"
               style={{ filter: `drop-shadow(0 0 ${animate ? '12' : '6'}px ${color})`,
                        transition: 'all 0.3s' }}/>
      {/* Visière */}
      <path d="M16 46 Q40 33 64 46 Q64 60 40 64 Q16 60 16 46Z" fill="#0a0a0a" opacity="0.88"/>
      {/* Reflet visière */}
      <path d="M20 44 Q35 37 52 42" stroke="white" strokeWidth="1.5" fill="none"
            opacity="0.12" strokeLinecap="round"/>
      {/* Bord visière */}
      <path d="M16 46 Q40 33 64 46" stroke={color} strokeWidth="1.5" fill="none"
            opacity="0.5" strokeLinecap="round"/>
      {/* Numéro */}
      <text x="40" y="57" textAnchor="middle" fontSize="15" fontWeight="900"
            fontFamily="monospace" fill={color}
            style={{ filter: `drop-shadow(0 0 5px ${color})` }}>
        {numero}
      </text>
      {/* Ailette top */}
      <path d="M28 19 Q40 12 52 19 Q48 24 40 25 Q32 24 28 19Z" fill={color} opacity="0.75"/>
      {/* Détail HALO */}
      <path d="M22 36 Q40 30 58 36" stroke={color} strokeWidth="3"
            fill="none" strokeLinecap="round" opacity="0.4"/>
    </svg>
  )
}

/** Mini bar de points */
function PointsBar({ points, maxPoints = 600, color, delay }) {
  const [w, setW] = React.useState(0)
  const count = useCountUp(points, 1200, delay, 1)

  React.useEffect(() => {
    const t = setTimeout(() => setW((points / maxPoints) * 100), delay + 100)
    return () => clearTimeout(t)
  }, [points, maxPoints, delay])

  return (
    <div className="w-full">
      <div className="h-1 bg-gray-800 rounded-full overflow-hidden mb-1">
        <div className="h-full rounded-full transition-all duration-[1200ms] ease-out"
             style={{ width: `${w}%`, background: `linear-gradient(90deg,${color}66,${color})`,
                      boxShadow: `0 0 5px ${color}` }} />
      </div>
      <div className="text-center font-bold font-mono text-base tabular-nums"
           style={{ color, textShadow: `0 0 10px ${color}` }}>
        {count.toFixed(1)}
        <span className="text-gray-700 text-xs font-normal"> pts</span>
      </div>
    </div>
  )
}

function Card({ p, idx, isSelected, onClick }) {
  const color   = EQUIPE_COLORS[p.equipe] || '#E8002D'
  const isFirst = idx === 0

  return (
    <div onClick={onClick}
         className="card-bg rounded-xl border overflow-hidden cursor-pointer
                    transition-all duration-300 relative"
         style={{ borderColor: isSelected ? color : color + '44',
                  boxShadow:   isSelected ? `0 0 24px ${color}66, 0 0 50px ${color}22`
                             : `0 0 0px ${color}00`,
                  transform:   isSelected ? 'scale(1.05)' : 'scale(1)' }}>

      {/* Champion badge */}
      {isFirst && (
        <div className="absolute top-2 right-2 z-10 text-[10px] font-bold px-1.5 py-0.5
                        rounded bg-[#FFD700] text-black tracking-wider">
          🏆 WC
        </div>
      )}

      <div className="h-0.5 w-full" style={{ background: color }} />

      <div className="p-3 flex flex-col items-center gap-2">
        {/* Casque animé */}
        <div style={{ filter: isSelected ? `drop-shadow(0 0 14px ${color})` : 'none',
                      transition: 'filter 0.3s' }}>
          <HelmetSVG color={color} numero={p.numero} animate={isSelected} />
        </div>

        {/* Nom */}
        <div className="text-center leading-tight">
          <div className="text-gray-400 text-xs">{p.prenom}</div>
          <div className="font-bold text-sm tracking-widest"
               style={{ color, textShadow: isSelected ? `0 0 14px ${color}` : `0 0 6px ${color}66` }}>
            {p.nom.toUpperCase()}
          </div>
        </div>

        {/* Nationalité */}
        <div className="text-[10px] text-gray-500">{p.nat}</div>

        {/* Équipe */}
        <div className="text-[10px] px-2 py-0.5 rounded text-center w-full truncate"
             style={{ background: color + '18', color, border: `1px solid ${color}33` }}>
          {p.equipe}
        </div>

        {/* Points bar animée */}
        <PointsBar points={p.points} color={color} delay={300 + idx * 120} />

        {/* Victoires */}
        <div className="flex items-center gap-1 text-[#00ff88] text-xs font-mono">
          <TrendingUp size={10} />
          <span style={{ textShadow: '0 0 6px #00ff88' }}>{p.victoires} victoires</span>
        </div>

        {/* Détails au clic */}
        <div className="w-full overflow-hidden transition-all duration-300"
             style={{ maxHeight: isSelected ? '80px' : '0px', opacity: isSelected ? 1 : 0 }}>
          <div className="border-t border-gray-800 pt-2 space-y-1">
            {[['Âge', `${p.age} ans`], ['Poids', `${p.poids} kg`], ['N°', `#${p.numero}`]].map(([k, v]) => (
              <div key={k} className="flex justify-between text-[10px] font-mono">
                <span className="text-gray-600">{k}</span>
                <span style={{ color }}>{v}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}

export default function PiloteCard() {
  const [selected, setSelected] = useState(null)

  return (
    <section className="px-6 py-4">
      <div className="max-w-screen-2xl mx-auto">
        <h2 className="text-[#FFD700] text-xs tracking-[0.3em] font-bold text-neon-gold mb-3">
          ▶ GRILLE DES PILOTES — DONNÉES CORRIGÉES
          <span className="text-gray-600 font-normal normal-case tracking-normal ml-2">
            — cliquez pour les détails
          </span>
        </h2>
        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-7 gap-3">
          {PILOTES.map((p, i) => (
            <Card key={p.id} p={p} idx={i}
                  isSelected={selected === p.id}
                  onClick={() => setSelected(selected === p.id ? null : p.id)} />
          ))}
        </div>
      </div>
    </section>
  )
}
