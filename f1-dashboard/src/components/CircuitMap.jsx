import React, { useState } from 'react'
import { COURSES } from '../data/mockData'
import { MapPin, Trophy, Clock, ChevronDown } from 'lucide-react'

const META = {
  'Circuit de Monaco':              { flag:'🇲🇨', country:'Monaco',    lap:'1:10.342', len:'3.337 km', turns:19 },
  'Bahrain International Circuit':  { flag:'🇧🇭', country:'Bahreïn',   lap:'1:31.447', len:'5.412 km', turns:15 },
  'Albert Park Circuit':            { flag:'🇦🇺', country:'Australie', lap:'1:19.813', len:'5.278 km', turns:16 },
  'Circuit de Barcelona-Catalunya': { flag:'🇪🇸', country:'Espagne',   lap:'1:12.294', len:'4.657 km', turns:14 },
  'Circuit de Spa-Francorchamps':   { flag:'🇧🇪', country:'Belgique',  lap:'1:46.286', len:'7.004 km', turns:19 },
}

const CIRCUIT_COLORS = ['#E8002D','#FFD700','#00ff88','#00aaff','#aa44ff']

/** Tracé SVG stylisé unique pour chaque circuit */
const CIRCUIT_PATHS = {
  'Circuit de Monaco':
    'M50,10 L80,10 Q90,10 90,20 L90,50 Q90,70 70,75 L30,75 Q10,75 10,55 L10,30 Q10,15 25,12 Z',
  'Bahrain International Circuit':
    'M20,20 L80,20 Q90,25 85,50 L75,70 L50,75 L25,65 Q10,55 15,35 Z',
  'Albert Park Circuit':
    'M50,10 Q80,10 85,35 L80,60 Q70,80 50,78 Q30,78 18,60 L15,35 Q20,10 50,10 Z',
  'Circuit de Barcelona-Catalunya':
    'M15,40 L30,15 L70,15 L85,40 L80,65 L50,75 L20,65 Z',
  'Circuit de Spa-Francorchamps':
    'M10,50 L25,20 L55,10 L80,25 L85,55 L65,75 L35,78 L12,65 Z',
}

function formatTime(secs) {
  const h = Math.floor(secs / 3600)
  const m = Math.floor((secs % 3600) / 60)
  const s = (secs % 60).toFixed(1)
  return `${h}h ${m}m ${s}s`
}

/** Tracé de circuit SVG avec voiture miniature qui tourne */
function CircuitTrace({ circuit, color, active }) {
  const path = CIRCUIT_PATHS[circuit] || CIRCUIT_PATHS['Circuit de Monaco']
  return (
    <svg viewBox="0 0 100 90" width="90" height="80" className="mx-auto">
      {/* Ombre du tracé */}
      <path d={path} fill="none" stroke={color + '22'} strokeWidth="10"
            strokeLinejoin="round" strokeLinecap="round"/>
      {/* Tracé principal */}
      <path d={path} fill="none" stroke={color} strokeWidth="4"
            strokeLinejoin="round" strokeLinecap="round"
            style={{ filter: `drop-shadow(0 0 ${active ? '6' : '3'}px ${color})` }}
            className={active ? 'circuit-dash' : ''}/>
      {/* Ligne de départ */}
      <rect x="46" y="6" width="8" height="3" fill="#FFD700" opacity="0.9"
            style={{ filter: 'drop-shadow(0 0 3px #FFD700)' }}/>
    </svg>
  )
}

function CircuitCard({ c, color, isActive, onClick }) {
  const meta = META[c.circuit] || {}

  return (
    <div onClick={onClick}
         className="card-bg rounded-xl border overflow-hidden cursor-pointer transition-all duration-300"
         style={{ borderColor: isActive ? color : color + '44',
                  boxShadow:   isActive ? `0 0 20px ${color}55` : 'none',
                  transform:   isActive ? 'scale(1.02)' : 'scale(1)' }}>
      <div className="h-0.5 w-full" style={{ background: color }} />
      <div className="p-3">

        {/* Entête */}
        <div className="flex items-center justify-between mb-2">
          <span className="text-2xl">{meta.flag || '🏁'}</span>
          <span className="text-[10px] font-bold px-1.5 py-0.5 rounded"
                style={{ color, background: color + '22', border: `1px solid ${color}44` }}>
            RND {c.id}
          </span>
        </div>

        {/* Tracé SVG */}
        <CircuitTrace circuit={c.circuit} color={color} active={isActive} />

        {/* Nom GP */}
        <div className="text-white text-[11px] font-bold mt-1 leading-tight">{c.nomGP}</div>

        {/* Nom officiel */}
        <div className="flex items-start gap-1 mt-1">
          <MapPin size={9} style={{ color, marginTop: 1, flexShrink: 0 }} />
          <span className="text-[9px] leading-tight" style={{ color }}>{c.circuit}</span>
        </div>

        {/* Date + Vainqueur */}
        <div className="mt-2 space-y-1">
          <div className="flex justify-between text-[10px]">
            <span className="text-gray-600 font-mono">{c.date}</span>
            <span className="flex items-center gap-0.5" style={{ color }}>
              <Trophy size={8} className="text-[#FFD700]" />
              <span className="font-bold">{c.vainqueur}</span>
            </span>
          </div>
          <div className="flex justify-between text-[10px]">
            <span className="text-gray-600">Tours</span>
            <span className="text-[#00ff88] font-mono">{c.tours}</span>
          </div>
        </div>

        {/* Détails dépliables */}
        <div className="overflow-hidden transition-all duration-300"
             style={{ maxHeight: isActive ? '90px' : '0px', opacity: isActive ? 1 : 0 }}>
          <div className="border-t border-gray-800 mt-2 pt-2 space-y-1 text-[10px] font-mono">
            {[
              ['Durée',   formatTime(c.temps)],
              ['Meilleur tour', meta.lap  || 'N/A'],
              ['Longueur',      meta.len  || 'N/A'],
              ['Virages',       meta.turns ? `${meta.turns} virages` : 'N/A'],
            ].map(([k, v]) => (
              <div key={k} className="flex justify-between">
                <span className="text-gray-600">{k}</span>
                <span className="text-gray-300">{v}</span>
              </div>
            ))}
          </div>
        </div>

        {/* Toggle hint */}
        <div className="flex justify-center mt-1.5">
          <ChevronDown size={10} className="text-gray-700 transition-transform duration-300"
                       style={{ transform: isActive ? 'rotate(180deg)' : 'rotate(0)' }} />
        </div>
      </div>
    </div>
  )
}

export default function CircuitMap() {
  const [active, setActive] = useState(null)

  return (
    <section className="px-6 py-4">
      <div className="max-w-screen-2xl mx-auto">
        <h2 className="text-[#FFD700] text-xs tracking-[0.3em] font-bold text-neon-gold mb-3">
          ▶ CIRCUITS — NOMS NORMALISÉS &amp; DONNÉES TECHNIQUES
        </h2>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3">
          {COURSES.map((c, i) => (
            <CircuitCard key={c.id} c={c}
                         color={CIRCUIT_COLORS[i]}
                         isActive={active === c.id}
                         onClick={() => setActive(active === c.id ? null : c.id)} />
          ))}
        </div>
      </div>
    </section>
  )
}
