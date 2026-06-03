import React, { useState, useEffect } from 'react'
import { PIT_STOPS } from '../data/mockData'
import { useCountUp } from '../hooks/useCountUp'
import { Timer, Zap } from 'lucide-react'

const PNEU_COLORS = {
  Soft:          { bg: '#E8002D', label: 'S' },
  Medium:        { bg: '#FFD700', label: 'M' },
  Hard:          { bg: '#e5e5e5', label: 'H' },
  Intermédiaire: { bg: '#00aa44', label: 'I' },
  Pluie:         { bg: '#0088ff', label: 'W' },
}

/** Barre de durée animée style chrono */
function DureeBar({ duree, maxDuree = 4, delay = 0 }) {
  const [w, setW] = useState(0)
  const count     = useCountUp(duree, 900, delay, 1)
  const pct       = Math.min((duree / maxDuree) * 100, 100)
  const color     = duree < 2.5 ? '#00ff88' : duree < 3.5 ? '#FFD700' : '#E8002D'

  useEffect(() => {
    const t = setTimeout(() => setW(pct), delay + 200)
    return () => clearTimeout(t)
  }, [pct, delay])

  return (
    <div className="w-full">
      <div className="flex justify-between items-center mb-1">
        <span className="text-[10px] text-gray-500 font-mono">{count}s</span>
        <span className="text-[10px] font-bold font-mono" style={{ color }}>
          {duree < 2.5 ? '🟢 RAPIDE' : duree < 3.5 ? '🟡 NORMAL' : '🔴 LENT'}
        </span>
      </div>
      <div className="h-1.5 bg-gray-800 rounded-full overflow-hidden">
        <div className="h-full rounded-full transition-all duration-[900ms] ease-out"
             style={{ width: `${w}%`, background: color,
                      boxShadow: `0 0 6px ${color}` }} />
      </div>
    </div>
  )
}

/** Indicateur de pneu circulaire */
function TyreIcon({ compound }) {
  const cfg   = PNEU_COLORS[compound] || { bg: '#555', label: '?' }
  const color = cfg.bg
  return (
    <div className="relative w-10 h-10 flex items-center justify-center rounded-full border-2
                    tyre-spin"
         style={{ borderColor: color, background: color + '22',
                  boxShadow: `0 0 8px ${color}44` }}>
      <span className="font-black text-sm" style={{ color }}>{cfg.label}</span>
      {/* Petit indicator valved */}
      <div className="absolute top-0.5 left-1/2 -translate-x-1/2 h-1 w-1 rounded-full"
           style={{ background: color }} />
    </div>
  )
}

export default function PitStopPanel() {
  const [selected, setSelected] = useState(null)

  return (
    <section className="px-6 py-4">
      <div className="max-w-screen-2xl mx-auto">
        <h2 className="text-[#FFD700] text-xs tracking-[0.3em] font-bold text-neon-gold mb-3 flex items-center gap-2">
          <Timer size={12} /> PIT STOPS — DONNÉES NORMALISÉES
        </h2>

        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3">
          {PIT_STOPS.map((ps, i) => {
            const isSelected = selected === ps.id
            const color = ps.duree < 2.5 ? '#00ff88' : ps.duree < 3.5 ? '#FFD700' : '#E8002D'

            return (
              <div key={ps.id}
                   onClick={() => setSelected(isSelected ? null : ps.id)}
                   className="card-bg rounded-xl border overflow-hidden cursor-pointer
                              transition-all duration-300"
                   style={{ borderColor: isSelected ? color : color + '33',
                            boxShadow:   isSelected ? `0 0 18px ${color}55` : 'none',
                            transform:   isSelected ? 'scale(1.04)' : 'scale(1)' }}>

                <div className="h-0.5" style={{ background: color }} />
                <div className="p-3 flex flex-col items-center gap-2">

                  {/* Numéro de pit stop */}
                  <div className="text-[10px] text-gray-600 font-mono tracking-widest">
                    PIT #{ps.id}
                  </div>

                  {/* Pneu */}
                  <TyreIcon compound={ps.pneus} />

                  {/* Pilote */}
                  <div className="text-center">
                    <div className="font-bold text-xs text-white tracking-wide">{ps.pilote}</div>
                    <div className="text-[10px] text-gray-500">Tour {ps.tour}</div>
                  </div>

                  {/* Durée bar */}
                  <DureeBar duree={ps.duree} delay={i * 100} />

                  {/* Type arrêt */}
                  <div className="text-[10px] px-2 py-0.5 rounded text-center w-full truncate"
                       style={{ background: color + '15', color, border: `1px solid ${color}33` }}>
                    {ps.type}
                  </div>

                  {/* Détails au clic */}
                  <div className="overflow-hidden transition-all duration-300"
                       style={{ maxHeight: isSelected ? '60px' : '0px', opacity: isSelected ? 1 : 0 }}>
                    <div className="text-[10px] text-gray-500 space-y-1 pt-1 border-t border-gray-800">
                      <div className="flex justify-between">
                        <span>Heure</span>
                        <span className="text-[#00aaff] font-mono">{ps.heure}</span>
                      </div>
                      <div className="flex justify-between">
                        <span>Composé</span>
                        <span style={{ color }}>{ps.pneus}</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            )
          })}
        </div>

        {/* Barre récap en bas */}
        <div className="mt-3 card-bg border border-gray-800 rounded-lg px-4 py-2
                        flex flex-wrap gap-4 items-center text-xs font-mono">
          <span className="text-gray-500">RÉCAP ARRÊTS :</span>
          <span className="text-[#00ff88]">
            ⬇ Meilleur : {Math.min(...PIT_STOPS.map(p => p.duree)).toFixed(1)}s
          </span>
          <span className="text-[#FFD700]">
            ⬆ Moyen : {(PIT_STOPS.reduce((s,p) => s + p.duree, 0) / PIT_STOPS.length).toFixed(2)}s
          </span>
          <span className="text-[#E8002D]">
            ⬆ Pire : {Math.max(...PIT_STOPS.map(p => p.duree)).toFixed(1)}s
          </span>
          <span className="text-gray-600 ml-auto">
            Cliquez une carte pour les détails
          </span>
        </div>
      </div>
    </section>
  )
}
