import React from 'react'

/**
 * Séparateur animé style ligne départ/arrivée F1.
 * Motif damier qui défile de gauche à droite en boucle.
 * Le drapeau SVG oscille aux deux extrémités.
 */
export default function CheckeredSeparator({ label = '' }) {
  return (
    <div className="relative mx-0 my-1 h-8 flex items-center overflow-hidden select-none">

      {/* Damier défilant */}
      <div className="checkered-track absolute inset-0" />

      {/* Overlay dégradé pour fondre les bords */}
      <div className="absolute inset-0 pointer-events-none"
           style={{ background: 'linear-gradient(90deg,#0a0a0a 0%,transparent 8%,transparent 92%,#0a0a0a 100%)' }} />

      {/* Drapeaux aux extrémités */}
      <FlagSVG className="absolute left-2 z-10" />
      <FlagSVG className="absolute right-2 z-10" flip />

      {/* Label optionnel centré */}
      {label && (
        <span className="relative z-10 mx-auto text-[10px] font-bold tracking-[0.4em] text-white
                         bg-[#0a0a0a] px-3 py-0.5"
              style={{ textShadow: '0 0 8px #FFD700' }}>
          {label}
        </span>
      )}
    </div>
  )
}

function FlagSVG({ className = '', flip = false }) {
  return (
    <svg width="24" height="20" viewBox="0 0 24 20" className={className}
         style={{ transform: flip ? 'scaleX(-1)' : 'none',
                  filter: 'drop-shadow(0 0 4px #FFD700)', animation: 'flagWave 2s ease-in-out infinite' }}>
      {/* Pole */}
      <line x1="3" y1="1" x2="3" y2="19" stroke="#FFD700" strokeWidth="1.5" strokeLinecap="round"/>
      {/* Flag — damier 3×2 */}
      {[0,1,2].map(col =>
        [0,1].map(row => (
          <rect key={`${col}-${row}`}
            x={4 + col * 6} y={1 + row * 5}
            width="6" height="5"
            fill={(col + row) % 2 === 0 ? '#ffffff' : '#000000'}
          />
        ))
      )}
      <rect x="4" y="1" width="18" height="10" fill="none" stroke="#FFD70066" strokeWidth="0.5"/>
    </svg>
  )
}
