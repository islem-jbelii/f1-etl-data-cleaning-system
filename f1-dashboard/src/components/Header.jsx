import React, { useEffect, useState } from 'react'

/** Voiture F1 SVG compacte */
function F1CarSVG({ color = '#E8002D', label = 'RB20' }) {
  return (
    <svg viewBox="0 0 120 40" width="120" height="40" fill="none">
      {/* Corps principal */}
      <path d="M10 24 Q18 14 38 13 L80 13 Q98 13 108 20 L112 24 Q108 28 80 28 L38 28 Q18 28 10 24Z"
            fill={color} opacity="0.95"/>
      {/* Nez pointu */}
      <path d="M108 20 L118 23 L112 24Z" fill={color}/>
      {/* Cockpit */}
      <path d="M52 13 Q58 7 72 7 Q82 7 88 13Z" fill="#111" opacity="0.9"/>
      <path d="M52 13 Q58 8 72 8 Q82 8 88 13" stroke="#FFD70088" strokeWidth="1" fill="none"/>
      {/* Aileron avant */}
      <rect x="100" y="26" width="16" height="2.5" rx="1" fill={color} opacity="0.8"/>
      <rect x="103" y="22" width="10" height="4" rx="1" fill={color} opacity="0.6"/>
      {/* Aileron arrière */}
      <rect x="4" y="15" width="14" height="2.5" rx="1" fill={color} opacity="0.8"/>
      <rect x="6" y="18" width="10" height="4" rx="1" fill={color} opacity="0.6"/>
      {/* Roues */}
      <circle cx="30" cy="28" r="6.5" fill="#1a1a1a" stroke="#333" strokeWidth="1.5"/>
      <circle cx="30" cy="28" r="3.5" fill="#111" stroke={color} strokeWidth="1" opacity="0.7"/>
      <circle cx="88" cy="28" r="6.5" fill="#1a1a1a" stroke="#333" strokeWidth="1.5"/>
      <circle cx="88" cy="28" r="3.5" fill="#111" stroke={color} strokeWidth="1" opacity="0.7"/>
      {/* Halo */}
      <path d="M55 13 Q65 10 75 13" stroke="#FFD700" strokeWidth="2" fill="none"
            strokeLinecap="round" opacity="0.8"/>
      {/* Numéro */}
      <text x="58" y="24" fontSize="8" fontWeight="bold" fontFamily="monospace"
            fill="white" opacity="0.9">{label}</text>
      {/* Flamme d'échappement */}
      <ellipse cx="7" cy="23" rx="5" ry="2" fill="#ff6600" opacity="0.6"
               style={{ filter: 'blur(1px)' }}/>
      <ellipse cx="5" cy="23" rx="3" ry="1.5" fill="#FFD700" opacity="0.5"
               style={{ filter: 'blur(0.5px)' }}/>
    </svg>
  )
}

export default function Header() {
  const [tick, setTick] = useState(0)
  const [time, setTime]  = useState(new Date().toLocaleTimeString('fr-FR'))

  useEffect(() => {
    const t1 = setInterval(() => setTick(n => n + 1), 50)
    const t2 = setInterval(() => setTime(new Date().toLocaleTimeString('fr-FR')), 1000)
    return () => { clearInterval(t1); clearInterval(t2) }
  }, [])

  // Aiguille speedometer oscillante
  const angle = 90 + Math.sin(tick * 0.04) * 80
  const rpm   = Math.round(3000 + Math.sin(tick * 0.04) * 2500)

  return (
    <header className="relative w-full overflow-hidden border-b border-[#E8002D]"
            style={{ background: 'linear-gradient(180deg,#1a0000 0%,#0a0a0a 100%)',
                     boxShadow: '0 0 30px #E8002D33' }}>

      {/* Racing stripe top */}
      <div className="h-1 w-full stripe-red opacity-60" />

      {/* ── Piste de la voiture ── */}
      <div className="relative w-full h-10 overflow-hidden border-b border-gray-900">
        {/* Sol */}
        <div className="absolute inset-0" style={{ background:'linear-gradient(180deg,#0d0d0d,#080808)' }}/>
        {/* Bandes latérales colorées */}
        <div className="absolute top-0 left-0 right-0 h-0.5 stripe-red opacity-30" />
        <div className="absolute bottom-0 left-0 right-0 h-0.5 stripe-red opacity-30" />
        {/* Ligne centrale pointillée */}
        <div className="absolute left-0 right-0 top-1/2 -translate-y-1/2 h-px border-t border-dashed border-gray-800" />
        {/* Asphalte texture */}
        <div className="absolute inset-0 opacity-5"
             style={{ backgroundImage:'repeating-linear-gradient(90deg,#fff 0,#fff 1px,transparent 1px,transparent 20px)' }}/>
        {/* Voiture 1 (rouge) */}
        <div className="car-drive absolute top-1/2 -translate-y-1/2">
          <F1CarSVG color="#E8002D" label="VER 1" />
        </div>
        {/* Voiture 2 (orange) - 0.8s de retard */}
        <div className="car-drive absolute top-1/2 -translate-y-1/2" style={{ animationDelay:'-0.8s' }}>
          <F1CarSVG color="#FF8000" label="NOR 4" />
        </div>
        {/* Trainée */}
        <div className="car-trail absolute top-1/2 -translate-y-1/2 h-0.5 w-24 rounded-full"
             style={{ background:'linear-gradient(90deg,transparent,#E8002D88,transparent)' }}/>
      </div>

      <div className="max-w-screen-2xl mx-auto px-6 py-4 flex items-center justify-between gap-4">

        {/* Logo + Titre */}
        <div className="flex items-center gap-4">
          <svg width="56" height="36" viewBox="0 0 56 36" fill="none">
            <rect width="56" height="36" rx="4" fill="#E8002D"/>
            <text x="4" y="26" fontSize="22" fontWeight="900" fontFamily="monospace" fill="white">F1</text>
          </svg>
          <div>
            <div className="text-[#E8002D] text-xs tracking-[0.3em] font-bold text-neon-red">
              FORMULA ONE
            </div>
            <div className="text-white text-xl font-bold tracking-widest">
              DATA CORRECTION SYSTEM
            </div>
            <div className="text-[#FFD700] text-xs tracking-[0.2em] text-neon-gold">
              SAISON 2024 — PIPELINE D'INTÉGRITÉ
            </div>
          </div>
        </div>

        {/* Speedometer SVG */}
        <div className="hidden md:flex flex-col items-center gap-1">
          <svg width="110" height="62" viewBox="0 0 110 62">
            {/* Arc fond */}
            <path d="M12 55 A43 43 0 0 1 98 55" stroke="#1a1a1a" strokeWidth="8" fill="none" strokeLinecap="round"/>
            {/* Zones colorées */}
            <path d="M12 55 A43 43 0 0 1 44 16" stroke="#00ff8844" strokeWidth="8" fill="none" strokeLinecap="round"/>
            <path d="M44 16 A43 43 0 0 1 76 16" stroke="#FFD70044" strokeWidth="8" fill="none" strokeLinecap="round"/>
            <path d="M76 16 A43 43 0 0 1 98 55" stroke="#E8002D88" strokeWidth="8" fill="none" strokeLinecap="round"/>
            {/* Arc actif */}
            <path d="M12 55 A43 43 0 0 1 98 55" stroke="#E8002D" strokeWidth="3" fill="none"
                  strokeLinecap="round" strokeDasharray="135" strokeDashoffset="30"
                  style={{ filter: 'drop-shadow(0 0 6px #E8002D)' }}/>
            {/* Graduations */}
            {[0,30,60,90,120,150,180].map((a) => {
              const rad = ((a - 90) * Math.PI) / 180
              const r1  = 37, r2 = 42
              const cx  = 55, cy = 55
              return (
                <line key={a}
                  x1={cx + r1 * Math.cos(rad)} y1={cy + r1 * Math.sin(rad)}
                  x2={cx + r2 * Math.cos(rad)} y2={cy + r2 * Math.sin(rad)}
                  stroke="#333" strokeWidth="1.5"/>
              )
            })}
            {/* Aiguille */}
            <line
              x1="55" y1="55"
              x2={55 + 36 * Math.cos((angle - 90) * Math.PI / 180)}
              y2={55 + 36 * Math.sin((angle - 90) * Math.PI / 180)}
              stroke="#FFD700" strokeWidth="2.5" strokeLinecap="round"
              style={{ filter: 'drop-shadow(0 0 5px #FFD700)', transition: 'none' }}/>
            <circle cx="55" cy="55" r="5" fill="#FFD700"
                    style={{ filter: 'drop-shadow(0 0 6px #FFD700)' }}/>
            <circle cx="55" cy="55" r="2" fill="#111"/>
            <text x="55" y="46" textAnchor="middle" fill="#555" fontSize="7" fontFamily="monospace">RPM</text>
          </svg>
          <span className="text-[#E8002D] text-xs tracking-widest font-bold text-neon-red tabular-nums">
            {rpm.toLocaleString()} RPM
          </span>
        </div>

        {/* Badges statut */}
        <div className="flex flex-col items-end gap-1.5">
          <div className="flex items-center gap-2">
            <span className="h-2.5 w-2.5 rounded-full bg-[#E8002D] animate-blink
                             shadow-[0_0_8px_#E8002D]" />
            <span className="text-[#E8002D] text-xs font-bold tracking-widest text-neon-red">LIVE</span>
          </div>
          <div className="text-[#FFD700] text-xs font-mono text-neon-gold">27 CORRECTIONS</div>
          <div className="text-[#00ff88] text-xs font-mono">✅ COMPILATION OK</div>
          <div className="text-[#00aaff] text-xs font-mono">5 ENTITÉS TRAITÉES</div>
          <div className="text-gray-600 text-xs font-mono tabular-nums">{time}</div>
        </div>
      </div>

      <div className="h-0.5 w-full bg-gradient-to-r from-transparent via-[#E8002D] to-transparent" />
    </header>
  )
}
