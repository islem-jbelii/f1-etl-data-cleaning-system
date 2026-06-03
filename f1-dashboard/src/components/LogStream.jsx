import React, { useEffect, useRef, useState, useCallback } from 'react'
import { Terminal, Download, Trash2 } from 'lucide-react'

const BASE_LOGS = [
  { level:'INFO',    msg:'=== Démarrage du système de correction F1 2024 ===' },
  { level:'INFO',    msg:'--- Correction des pilotes ---' },
  { level:'LOG',     msg:'[corrigerNom] Input: VERSTAPPEN | Output: Verstappen | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[corrigerAgeManquant] Input: N/A | Output: 25 | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[extrairePoids] Input: 67 kg | Output: 67.0 | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[normaliserNationalite] Input: NED | Output: Néerlandais | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[corrigerPoints] Input: 575,5 | Output: 575.5 | Statut: CORRIGÉ' },
  { level:'WARN',    msg:'[DOUBLON] Pilote id=1 déjà traité — ligne ignorée' },
  { level:'LOG',     msg:'[corrigerNom] Input: hamilton | Output: Hamilton | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[corrigerConstructeur] Input: Ferrrari | Output: Scuderia Ferrari | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[normaliserNationalite] Input: GBR | Output: Britannique | Statut: CORRIGÉ' },
  { level:'INFO',    msg:'--- Correction des véhicules ---' },
  { level:'LOG',     msg:'[normaliserPuissance] Input: 1000ch | Output: 1000 | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[convertirPoidsVehicule] Input: 0.8t | Output: 800.0 | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[validerAnnee] Input: 20021 | Output: 2024 | Statut: CORRIGÉ' },
  { level:'WARN',    msg:'[VALIDATION][Vehicule id=3] poids hors plage (0.8 kg)' },
  { level:'LOG',     msg:'[normaliserPuissance] Input: 750 kW | Output: 1020 | Statut: CORRIGÉ' },
  { level:'INFO',    msg:'--- Correction des courses ---' },
  { level:'LOG',     msg:'[normaliserDate] Input: 15/03/2024 | Output: 2024-03-15 | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[normaliserCircuit] Input: spa-FRANCORCHAMPS | Output: Circuit de Spa-Francorchamps | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[resoudreAliasPilote] Input: VER | Output: Verstappen | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[resoudreAliasPilote] Input: 33 | Output: Verstappen | Statut: CORRIGÉ' },
  { level:'INFO',    msg:'--- Correction des pit stops ---' },
  { level:'LOG',     msg:'[normaliserDuree] Input: 2 secondes | Output: 2.0 | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[normaliserDuree] Input: 0.04min | Output: 2.4 | Statut: CORRIGÉ' },
  { level:'INFO',    msg:'--- Correction des entretiens ---' },
  { level:'LOG',     msg:'[normaliserDuree] Input: 1h30 | Output: 5400.0 | Statut: CORRIGÉ' },
  { level:'LOG',     msg:'[normaliserDate] Input: 2024.07.20 | Output: 2024-07-20 | Statut: CORRIGÉ' },
  { level:'SUCCESS', msg:'Export JSON → donnees_corrigees.json ✓' },
  { level:'SUCCESS', msg:'Log fichier → corrections_log.txt ✓' },
  { level:'SUCCESS', msg:'✅ TOTAL : 27 corrections appliquées — 5 erreurs résiduelles' },
  { level:'INFO',    msg:'=== Fin du traitement — durée : 0.142s ===' },
]

const LEVEL_CFG = {
  INFO:    { color:'#00aaff', bg:'#00aaff0d', label:'INFO   ' },
  LOG:     { color:'#00ff88', bg:'#00ff880d', label:'LOG    ' },
  WARN:    { color:'#FFD700', bg:'#FFD7000d', label:'WARN   ' },
  SUCCESS: { color:'#E8002D', bg:'#E8002D0d', label:'SUCCESS' },
}

export default function LogStream() {
  const [logs,    setLogs]    = useState([])
  const [running, setRunning] = useState(true)
  const [speed,   setSpeed]   = useState(320)
  const [filter,  setFilter]  = useState('ALL')
  const bottomRef  = useRef(null)
  const idxRef     = useRef(0)
  const timerRef   = useRef(null)

  // Compteurs dérivés
  const counts = logs.reduce((acc, l) => {
    acc[l.level] = (acc[l.level] || 0) + 1
    return acc
  }, {})

  const addLog = useCallback(() => {
    if (idxRef.current >= BASE_LOGS.length) idxRef.current = 0
    const entry = {
      ...BASE_LOGS[idxRef.current],
      ts:  new Date().toLocaleTimeString('fr-FR', { hour12: false }),
      uid: Date.now() + Math.random(),
    }
    setLogs(prev => [...prev.slice(-80), entry])
    idxRef.current++
  }, [])

  useEffect(() => {
    if (running) timerRef.current = setInterval(addLog, speed)
    else clearInterval(timerRef.current)
    return () => clearInterval(timerRef.current)
  }, [running, speed, addLog])

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [logs])

  const visibleLogs = filter === 'ALL' ? logs : logs.filter(l => l.level === filter)

  const handleDownload = () => {
    const text = logs.map(l => `[${l.ts}][${l.level}] ${l.msg}`).join('\n')
    const blob = new Blob([text], { type: 'text/plain' })
    const a    = document.createElement('a')
    a.href     = URL.createObjectURL(blob)
    a.download = 'corrections_log.txt'
    a.click()
  }

  return (
    <section className="px-6 py-4">
      <div className="max-w-screen-2xl mx-auto">

        {/* Header */}
        <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
          <h2 className="text-[#FFD700] text-xs tracking-[0.3em] font-bold text-neon-gold flex items-center gap-2">
            <Terminal size={12} /> LOG STREAM
          </h2>
          <div className="flex items-center gap-2 flex-wrap">
            {/* Filtres par niveau */}
            {['ALL','INFO','LOG','WARN','SUCCESS'].map(f => {
              const cfg = LEVEL_CFG[f] || { color: '#666' }
              return (
                <button key={f} onClick={() => setFilter(f)}
                        className="text-[10px] px-2 py-0.5 rounded border transition-all font-mono"
                        style={{
                          borderColor: filter === f ? (cfg.color || '#666') : '#333',
                          color:       filter === f ? (cfg.color || '#aaa')  : '#444',
                          background:  filter === f ? (cfg.color || '#444') + '18' : 'transparent',
                        }}>
                  {f}
                </button>
              )
            })}
            {/* Vitesse */}
            <select value={speed} onChange={e => setSpeed(+e.target.value)}
                    className="text-[10px] bg-[#111] border border-gray-700 rounded px-1.5 py-0.5
                               text-gray-400 font-mono focus:outline-none">
              <option value={600}>0.5×</option>
              <option value={320}>1×</option>
              <option value={160}>2×</option>
              <option value={80}>4×</option>
            </select>
            {/* Actions */}
            <button onClick={handleDownload} title="Télécharger le log"
                    className="p-1 rounded border border-gray-700 text-gray-500 hover:text-[#00ff88]
                               hover:border-[#00ff88] transition-all">
              <Download size={11} />
            </button>
            <button onClick={() => { setLogs([]); idxRef.current = 0 }} title="Vider"
                    className="p-1 rounded border border-gray-700 text-gray-500 hover:text-[#E8002D]
                               hover:border-[#E8002D] transition-all">
              <Trash2 size={11} />
            </button>
            <button onClick={() => setRunning(r => !r)}
                    className={`text-[10px] px-2.5 py-1 rounded border font-bold tracking-widest transition-all
                      ${running
                        ? 'bg-[#E8002D22] border-[#E8002D] text-[#E8002D]'
                        : 'bg-[#00ff8822] border-[#00ff88] text-[#00ff88]'}`}>
              {running ? '⏸' : '▶'}
            </button>
          </div>
        </div>

        <div className="card-bg border border-gray-800 rounded-lg overflow-hidden"
             style={{ background: '#040404' }}>

          {/* Title bar style terminal macOS */}
          <div className="flex items-center gap-2 px-3 py-1.5 border-b border-gray-800 bg-[#0e0e0e]">
            <div className="h-2.5 w-2.5 rounded-full bg-[#E8002D] cursor-pointer hover:opacity-75" />
            <div className="h-2.5 w-2.5 rounded-full bg-[#FFD700] cursor-pointer hover:opacity-75" />
            <div className="h-2.5 w-2.5 rounded-full bg-[#00ff88] cursor-pointer hover:opacity-75" />
            <span className="text-gray-600 text-[10px] ml-2 font-mono flex-1">
              corrections_log.txt — F1CorrectionSystem
            </span>
            {running && (
              <span className="flex items-center gap-1 text-[#E8002D] text-[10px]">
                <span className="h-1.5 w-1.5 rounded-full bg-[#E8002D] animate-blink" />
                LIVE
              </span>
            )}
          </div>

          {/* Log lines */}
          <div className="h-52 overflow-y-auto p-2 space-y-px font-mono text-[10px]">
            {visibleLogs.map((l) => {
              const cfg = LEVEL_CFG[l.level] || { color:'#666', bg:'transparent', label: l.level }
              return (
                <div key={l.uid}
                     className="flex gap-2 items-start px-1 py-0.5 rounded transition-colors"
                     style={{ background: cfg.bg }}>
                  <span className="text-gray-700 shrink-0 tabular-nums">{l.ts}</span>
                  <span className="shrink-0 font-bold tabular-nums"
                        style={{ color: cfg.color }}>[{cfg.label}]</span>
                  <span className="break-all leading-relaxed"
                        style={{ color: l.level === 'WARN' ? '#FFD700'
                                      : l.level === 'SUCCESS' ? '#E8002D'
                                      : '#6b7280' }}>
                    {l.msg}
                  </span>
                </div>
              )
            })}
            <div ref={bottomRef} />
          </div>

          {/* Status bar */}
          <div className="px-3 py-1.5 border-t border-gray-800 text-[10px] font-mono
                          flex flex-wrap gap-x-3 gap-y-0.5 bg-[#0a0a0a]">
            <span className="text-gray-700">{logs.length} lignes</span>
            <span className="text-[#00aaff]">INFO: {counts.INFO || 0}</span>
            <span className="text-[#00ff88]">LOG: {counts.LOG || 0}</span>
            <span className="text-[#FFD700]">WARN: {counts.WARN || 0}</span>
            <span className="text-[#E8002D]">SUCCESS: {counts.SUCCESS || 0}</span>
            <span className="ml-auto text-gray-700">UTF-8 · java.util.logging</span>
          </div>
        </div>
      </div>
    </section>
  )
}
