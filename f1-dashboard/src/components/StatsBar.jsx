import React, { useEffect, useState } from 'react'
import { STATS } from '../data/mockData'
import { useCountUp } from '../hooks/useCountUp'

/** Speedometer SVG pour une métrique */
function Speedometer({ value, max, color, size = 80 }) {
  const cx = size / 2
  const cy = size / 2
  const R  = size * 0.38

  // Arc : de -210° à +30° (240° total), converti en radians
  const startAngle = -210 * (Math.PI / 180)
  const endAngle   =   30 * (Math.PI / 180)
  const totalArc   = endAngle - startAngle

  const pct       = Math.min(value / max, 1)
  const needleAng = startAngle + totalArc * pct

  // Fonction arc SVG
  const arcPath = (r, a1, a2) => {
    const x1 = cx + r * Math.cos(a1), y1 = cy + r * Math.sin(a1)
    const x2 = cx + r * Math.cos(a2), y2 = cy + r * Math.sin(a2)
    const la = a2 - a1 > Math.PI ? 1 : 0
    return `M ${x1} ${y1} A ${r} ${r} 0 ${la} 1 ${x2} ${y2}`
  }

  return (
    <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`}>
      {/* Arc fond */}
      <path d={arcPath(R, startAngle, endAngle)} stroke="#1a1a1a" strokeWidth="5"
            fill="none" strokeLinecap="round"/>
      {/* Arc valeur */}
      {pct > 0 && (
        <path d={arcPath(R, startAngle, startAngle + totalArc * pct)}
              stroke={color} strokeWidth="5" fill="none" strokeLinecap="round"
              style={{ filter: `drop-shadow(0 0 4px ${color})`,
                       transition: 'all 1.4s cubic-bezier(0.25,1,0.5,1)' }}/>
      )}
      {/* Aiguille */}
      <line
        x1={cx} y1={cy}
        x2={cx + (R - 4) * Math.cos(needleAng)}
        y2={cy + (R - 4) * Math.sin(needleAng)}
        stroke="#FFD700" strokeWidth="2" strokeLinecap="round"
        style={{ filter: 'drop-shadow(0 0 3px #FFD700)',
                 transition: 'all 1.4s cubic-bezier(0.25,1,0.5,1)' }}/>
      <circle cx={cx} cy={cy} r="3.5" fill="#FFD700"
              style={{ filter: 'drop-shadow(0 0 5px #FFD700)' }}/>
      <circle cx={cx} cy={cy} r="1.5" fill="#111"/>
      {/* Valeur centrale */}
      <text x={cx} y={cy + 18} textAnchor="middle" fontSize="10" fontWeight="bold"
            fontFamily="monospace" fill={color}>{value}</text>
    </svg>
  )
}

function StatCard({ stat, idx }) {
  const [barW, setBarW] = useState(0)
  const pct      = Math.round((stat.corriges / stat.total) * 100)
  const countVal = useCountUp(stat.corriges, 1200, 400 + idx * 180)

  useEffect(() => {
    const t = setTimeout(() => setBarW(pct), 400 + idx * 180)
    return () => clearTimeout(t)
  }, [pct, idx])

  return (
    <div className="card-bg rounded-xl border overflow-hidden transition-all duration-300
                    hover:scale-[1.03] group cursor-default"
         style={{ borderColor: stat.couleur + '44',
                  boxShadow: `0 0 0px ${stat.couleur}00`,
                  ':hover boxShadow': `0 0 20px ${stat.couleur}33` }}>
      <div className="h-0.5 w-full" style={{ background: stat.couleur }} />

      <div className="p-4 flex flex-col items-center gap-2">
        {/* Speedometer */}
        <Speedometer value={Math.round(countVal)} max={stat.total} color={stat.couleur} size={84} />

        {/* Icon + label */}
        <div className="flex items-center gap-2">
          <span className="text-xl">{stat.icon}</span>
          <span className="text-gray-300 text-sm font-bold tracking-wider">{stat.label}</span>
        </div>

        {/* Progress bar */}
        <div className="w-full">
          <div className="flex justify-between text-xs text-gray-600 mb-1">
            <span>{stat.corriges} corrigés</span>
            <span className="font-bold" style={{ color: stat.couleur }}>{pct}%</span>
          </div>
          <div className="h-1.5 bg-gray-800 rounded-full overflow-hidden relative">
            {Array.from({ length: stat.total }).map((_, i) => (
              <div key={i} className="absolute top-0 bottom-0 w-px bg-gray-700"
                   style={{ left: `${(i / stat.total) * 100}%` }} />
            ))}
            <div className="rounded-full h-full transition-all duration-[1400ms]"
                 style={{ width: `${barW}%`,
                          background: `linear-gradient(90deg,${stat.couleur}77,${stat.couleur})`,
                          boxShadow: `0 0 8px ${stat.couleur}` }} />
          </div>
        </div>

        {/* Compteur animé */}
        <div className="text-center font-bold text-2xl font-mono tabular-nums"
             style={{ color: stat.couleur, textShadow: `0 0 12px ${stat.couleur}` }}>
          {Math.round(countVal)}
          <span className="text-gray-700 text-lg">/{stat.total}</span>
        </div>
      </div>
    </div>
  )
}

export default function StatsBar() {
  return (
    <section className="px-6 py-4">
      <div className="max-w-screen-2xl mx-auto">
        <h2 className="text-[#FFD700] text-xs tracking-[0.3em] mb-3 font-bold text-neon-gold">
          ▶ TABLEAU DE BORD DES CORRECTIONS
        </h2>
        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-3">
          {STATS.map((s, i) => <StatCard key={s.label} stat={s} idx={i} />)}
        </div>
      </div>
    </section>
  )
}
