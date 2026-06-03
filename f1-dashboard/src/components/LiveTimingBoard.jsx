import React, { useState, useEffect, useRef } from 'react'
import { LIVE_TIMING } from '../data/mockData'
import { Wifi, Flag } from 'lucide-react'

const PNEU_CFG = {
  S: { color:'#E8002D', label:'SOFT',    short:'S' },
  M: { color:'#FFD700', label:'MEDIUM',  short:'M' },
  H: { color:'#e5e5e5', label:'HARD',    short:'H' },
  I: { color:'#00aa44', label:'INTER',   short:'I' },
  W: { color:'#0088ff', label:'WET',     short:'W' },
}

function TyreChip({ compound }) {
  const cfg = PNEU_CFG[compound] || PNEU_CFG.H
  return (
    <div className="w-5 h-5 rounded-full flex items-center justify-center text-[9px] font-black border"
         style={{ borderColor: cfg.color, color: cfg.color,
                  background: cfg.color + '18',
                  boxShadow: `0 0 4px ${cfg.color}66` }}>
      {cfg.short}
    </div>
  )
}

function DRSBadge({ active }) {
  return (
    <span className="text-[8px] font-bold px-1 py-0.5 rounded tracking-wider"
          style={ active
            ? { background:'#00ff8822', color:'#00ff88', border:'1px solid #00ff8844',
                boxShadow:'0 0 6px #00ff8844' }
            : { background:'transparent', color:'#333', border:'1px solid #222' }}>
      DRS
    </span>
  )
}

function SectorDot({ time, isBest }) {
  return (
    <span className="font-mono tabular-nums text-[10px]"
          style={{ color: isBest ? '#aa44ff' : '#666' }}>
      {time}
    </span>
  )
}

// Simule une variation de gap (+/- quelques ms) à chaque tick
function useSimulatedGap(base, active) {
  const [gap, setGap] = useState(base)
  useEffect(() => {
    if (!active || base === 'LEADER') return
    const t = setInterval(() => {
      const raw = parseFloat(base)
      if (isNaN(raw)) return
      const jitter = (Math.random() - 0.5) * 0.08
      setGap(`+${(raw + jitter).toFixed(3)}`)
    }, 1800)
    return () => clearInterval(t)
  }, [base, active])
  return gap
}

function TimingRow({ driver, rank, tick }) {
  const gap      = useSimulatedGap(driver.gap, true)
  const isLeader = driver.pos === 1
  const color    = driver.couleur

  // Clignotement très léger sur le meilleur tour
  const [flash, setFlash] = useState(false)
  useEffect(() => {
    if (tick % 30 !== rank) return
    setFlash(true)
    const t = setTimeout(() => setFlash(false), 600)
    return () => clearTimeout(t)
  }, [tick, rank])

  return (
    <tr className="border-b border-gray-900 transition-all duration-300 group"
        style={{ background: flash ? color + '12' : isLeader ? '#ffffff06' : 'transparent' }}>

      {/* Position */}
      <td className="px-2 py-2 text-center">
        <span className="inline-flex items-center justify-center w-6 h-6 rounded text-xs font-black"
              style={ isLeader
                ? { background:'#FFD700', color:'#000' }
                : { background: color + '22', color, border:`1px solid ${color}44` }}>
          {driver.pos}
        </span>
      </td>

      {/* Numéro */}
      <td className="px-2 py-2">
        <span className="text-xs font-black tabular-nums" style={{ color }}>
          {driver.numero}
        </span>
      </td>

      {/* Nom + équipe */}
      <td className="px-2 py-2">
        <div className="font-bold text-xs text-white tracking-wide group-hover:text-white">
          {driver.pilote.toUpperCase()}
        </div>
        <div className="text-[9px] text-gray-600 truncate max-w-[120px]">{driver.equipe}</div>
      </td>

      {/* Gap */}
      <td className="px-2 py-2 text-right tabular-nums">
        {isLeader
          ? <span className="text-[#FFD700] text-xs font-bold"
                  style={{ textShadow:'0 0 6px #FFD700' }}>LEADER</span>
          : <span className="text-gray-300 text-xs font-mono">{gap}</span>}
      </td>

      {/* Dernier tour */}
      <td className="px-2 py-2 text-right">
        <span className="text-xs font-mono tabular-nums"
              style={{ color: isLeader ? '#00ff88' : '#888',
                       textShadow: isLeader ? '0 0 6px #00ff88' : 'none' }}>
          {driver.lastLap}
        </span>
      </td>

      {/* Secteurs */}
      <td className="px-2 py-2 hidden lg:table-cell">
        <div className="flex gap-2">
          <SectorDot time={driver.secteur1} isBest={driver.pos===1}/>
          <SectorDot time={driver.secteur2} isBest={driver.pos===1}/>
          <SectorDot time={driver.secteur3} isBest={driver.pos===1}/>
        </div>
      </td>

      {/* Pneu */}
      <td className="px-2 py-2 text-center">
        <TyreChip compound={driver.pneus} />
      </td>

      {/* Tour */}
      <td className="px-2 py-2 text-center text-[10px] text-gray-600 font-mono tabular-nums">
        {driver.tour}
      </td>

      {/* DRS */}
      <td className="px-2 py-2 text-center hidden md:table-cell">
        <DRSBadge active={driver.drs} />
      </td>
    </tr>
  )
}

export default function LiveTimingBoard() {
  const [tick,    setTick]    = useState(0)
  const [lapTime, setLapTime] = useState(0)
  const [running, setRunning] = useState(true)

  useEffect(() => {
    if (!running) return
    const t = setInterval(() => setTick(n => n + 1), 1000)
    return () => clearInterval(t)
  }, [running])

  // Chrono du tour en cours (s'incrémente chaque seconde)
  useEffect(() => {
    if (!running) return
    const t = setInterval(() => setLapTime(l => (l + 1) % 95), 1000)
    return () => clearInterval(t)
  }, [running])

  const mm = String(Math.floor(lapTime / 60)).padStart(1,'0')
  const ss = String(lapTime % 60).padStart(2,'0')

  return (
    <section className="px-6 py-4">
      <div className="max-w-screen-2xl mx-auto">

        {/* Header */}
        <div className="flex flex-wrap items-center justify-between gap-3 mb-3">
          <h2 className="text-[#FFD700] text-xs tracking-[0.3em] font-bold text-neon-gold flex items-center gap-2">
            <Wifi size={12} className="text-[#E8002D]" />
            LIVE TIMING — GRAND PRIX DE MONACO 2024
          </h2>
          <div className="flex items-center gap-3">
            {/* Tour courant */}
            <div className="flex items-center gap-1.5 px-3 py-1 rounded border border-gray-800 bg-[#111]">
              <Flag size={10} className="text-[#FFD700]" />
              <span className="text-xs font-mono text-gray-400">TOUR</span>
              <span className="text-xs font-bold text-white font-mono">55 / 78</span>
            </div>
            {/* Chrono */}
            <div className="px-3 py-1 rounded border border-[#E8002D44] bg-[#E8002D0a]">
              <span className="text-[#E8002D] text-xs font-mono font-bold tabular-nums">
                {mm}:{ss}.{String(Math.floor(Math.random()*999)).padStart(3,'0')}
              </span>
            </div>
            {/* Live badge */}
            <div className="flex items-center gap-1.5">
              <span className="h-2 w-2 rounded-full bg-[#E8002D] animate-blink
                               shadow-[0_0_6px_#E8002D]" />
              <span className="text-[#E8002D] text-[10px] font-bold tracking-widest">LIVE</span>
            </div>
            <button onClick={() => setRunning(r => !r)}
                    className={`text-[10px] px-2 py-1 rounded border font-bold transition-all
                      ${running
                        ? 'border-[#E8002D] text-[#E8002D] bg-[#E8002D11]'
                        : 'border-[#00ff88] text-[#00ff88] bg-[#00ff8811]'}`}>
              {running ? '⏸' : '▶'}
            </button>
          </div>
        </div>

        {/* Table */}
        <div className="card-bg border border-gray-800 rounded-xl overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full font-mono">
              <thead>
                <tr style={{ background:'linear-gradient(90deg,#1a0000,#0f0f0f,#1a0000)' }}
                    className="border-b border-gray-800">
                  <th className="px-2 py-2 text-[#E8002D] text-xs text-center w-10">POS</th>
                  <th className="px-2 py-2 text-gray-500 text-[10px] text-left w-10">N°</th>
                  <th className="px-2 py-2 text-[#FFD700] text-[10px] text-left">PILOTE</th>
                  <th className="px-2 py-2 text-gray-500 text-[10px] text-right">GAP</th>
                  <th className="px-2 py-2 text-[#00ff88] text-[10px] text-right">DERNIER TOUR</th>
                  <th className="px-2 py-2 text-[#aa44ff] text-[10px] text-left hidden lg:table-cell">S1 · S2 · S3</th>
                  <th className="px-2 py-2 text-gray-500 text-[10px] text-center">PNEU</th>
                  <th className="px-2 py-2 text-gray-500 text-[10px] text-center">TOUR</th>
                  <th className="px-2 py-2 text-[#00ff88] text-[10px] text-center hidden md:table-cell">DRS</th>
                </tr>
              </thead>
              <tbody>
                {LIVE_TIMING.map((d, i) => (
                  <TimingRow key={d.pilote} driver={d} rank={i} tick={tick} />
                ))}
              </tbody>
            </table>
          </div>

          {/* Footer bar */}
          <div className="px-4 py-2 border-t border-gray-800 bg-[#0a0a0a] flex flex-wrap gap-4
                          text-[10px] font-mono">
            <span className="text-gray-600">GP Monaco · Circuit de Monaco · 3.337 km</span>
            <span className="text-[#aa44ff]">🟣 S1 VIOLET = meilleur secteur</span>
            <span className="text-[#00ff88] ml-auto">Données simulées — mise à jour 1s</span>
          </div>
        </div>
      </div>
    </section>
  )
}
