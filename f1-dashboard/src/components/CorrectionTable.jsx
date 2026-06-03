import React, { useState } from 'react'
import { CORRECTIONS } from '../data/mockData'
import { CheckCircle, AlertTriangle, Search, Zap } from 'lucide-react'

/** Cellule "valeur brute → corrigée" avec effet au hover */
function CorrectionCell({ brut, corrige, hovered }) {
  return (
    <td className="px-3 py-2">
      <div className="relative inline-flex items-center gap-2 min-w-0">
        {/* Valeur brute : se barre au hover */}
        <span className="correction-raw px-2 py-0.5 rounded text-[#ff6666]
                         bg-[#ff000015] border border-[#ff000030] transition-all duration-400
                         whitespace-nowrap"
              style={{
                textDecoration: hovered ? 'line-through' : 'none',
                textDecorationColor: '#ff4444',
                textDecorationThickness: '2px',
                opacity:    hovered ? 0.4 : 1,
                transform:  hovered ? 'scale(0.95)' : 'scale(1)',
                transition: 'all 0.35s cubic-bezier(0.4,0,0.2,1)',
              }}>
          {brut}
        </span>

        {/* Flèche animée */}
        <Zap size={10} className="shrink-0 transition-all duration-300"
             style={{ color: hovered ? '#FFD700' : '#333',
                      filter: hovered ? 'drop-shadow(0 0 4px #FFD700)' : 'none',
                      transform: hovered ? 'scale(1.3)' : 'scale(1)' }}/>

        {/* Valeur corrigée : apparaît au hover */}
        <span className="correction-fixed px-2 py-0.5 rounded text-[#00ff88]
                         bg-[#00ff8815] border border-[#00ff8830] whitespace-nowrap"
              style={{
                opacity:   hovered ? 1 : 0,
                transform: hovered ? 'translateX(0) scale(1)' : 'translateX(-8px) scale(0.95)',
                transition: 'all 0.35s cubic-bezier(0.4,0,0.2,1)',
                position:  hovered ? 'relative' : 'absolute',
                pointerEvents: 'none',
              }}>
          {corrige}
        </span>
      </div>
    </td>
  )
}

export default function CorrectionTable() {
  const [filter,     setFilter]     = useState('all')
  const [search,     setSearch]     = useState('')
  const [hoveredRow, setHoveredRow] = useState(null)

  const filtered = CORRECTIONS.filter(c => {
    const matchFilter = filter === 'all' || c.statut === filter
    const matchSearch = search === '' ||
      c.probleme.toLowerCase().includes(search.toLowerCase()) ||
      c.brut.toLowerCase().includes(search.toLowerCase())
    return matchFilter && matchSearch
  })

  return (
    <section className="px-6 py-4">
      <div className="max-w-screen-2xl mx-auto">

        {/* Header + contrôles */}
        <div className="flex flex-wrap items-center justify-between gap-3 mb-3">
          <h2 className="text-[#FFD700] text-xs tracking-[0.3em] font-bold text-neon-gold">
            ▶ 20 RÈGLES DE CORRECTION
            <span className="ml-2 text-gray-600 normal-case tracking-normal font-normal">
              — survolez une ligne pour voir la correction
            </span>
          </h2>

          <div className="flex gap-2 items-center flex-wrap">
            <div className="relative">
              <Search size={12} className="absolute left-2 top-1/2 -translate-y-1/2 text-gray-500" />
              <input
                className="bg-[#111] border border-gray-700 rounded text-xs pl-6 pr-3 py-1.5
                           text-gray-300 focus:outline-none focus:border-[#E8002D] w-40"
                placeholder="Rechercher..."
                value={search}
                onChange={e => setSearch(e.target.value)}
              />
            </div>
            {['all','ok','warn'].map(f => (
              <button key={f} onClick={() => setFilter(f)}
                className={`text-xs px-3 py-1.5 rounded border transition-all font-bold tracking-wider
                  ${filter === f
                    ? f === 'ok'   ? 'bg-[#00ff8822] border-[#00ff88] text-[#00ff88]'
                    : f === 'warn' ? 'bg-[#FFD70022] border-[#FFD700] text-[#FFD700]'
                                   : 'bg-[#E8002D22] border-[#E8002D] text-[#E8002D]'
                    : 'border-gray-700 text-gray-500 hover:border-gray-500'}`}>
                {f === 'all' ? 'TOUT' : f === 'ok' ? '✅ OK' : '⚠️ WARN'}
              </button>
            ))}
          </div>
        </div>

        <div className="card-bg border border-gray-800 rounded-lg overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-xs font-mono">
              <thead>
                <tr className="border-b border-gray-700"
                    style={{ background: 'linear-gradient(90deg,#1a0000,#111)' }}>
                  <th className="px-3 py-2.5 text-[#E8002D] text-left w-8">#</th>
                  <th className="px-3 py-2.5 text-[#FFD700] text-left">PROBLÈME DÉTECTÉ</th>
                  <th className="px-3 py-2.5 text-gray-400 text-left">BRUT → CORRIGÉ</th>
                  <th className="px-3 py-2.5 text-gray-400 text-center w-16">STATUT</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((c, i) => {
                  const isHov = hoveredRow === c.id
                  return (
                    <tr key={c.id}
                        onMouseEnter={() => setHoveredRow(c.id)}
                        onMouseLeave={() => setHoveredRow(null)}
                        className="border-b border-gray-800/50 cursor-default"
                        style={{
                          background: isHov
                            ? c.statut === 'warn' ? '#FFD70012' : '#E8002D0e'
                            : i % 2 === 0 ? 'transparent' : '#ffffff04',
                          transition: 'background 0.2s',
                        }}>

                      {/* Numéro avec indicateur de correction */}
                      <td className="px-3 py-2.5 text-[#E8002D] font-bold">
                        <span className="relative">
                          {String(c.id).padStart(2,'0')}
                          {isHov && (
                            <span className="absolute -right-2 -top-1 h-1.5 w-1.5 rounded-full
                                             bg-[#FFD700] animate-blink" />
                          )}
                        </span>
                      </td>

                      {/* Problème */}
                      <td className="px-3 py-2.5">
                        <span className={`transition-colors duration-200 ${
                          isHov ? 'text-white' : 'text-gray-400'}`}>
                          {c.probleme}
                        </span>
                      </td>

                      {/* Effet correction */}
                      <CorrectionCell brut={c.brut} corrige={c.corrige} hovered={isHov} />

                      {/* Statut */}
                      <td className="px-3 py-2.5 text-center">
                        {c.statut === 'ok'
                          ? <CheckCircle size={14} className="inline"
                              style={{ color: '#00ff88',
                                       filter: isHov ? 'drop-shadow(0 0 6px #00ff88)' : 'none',
                                       transform: isHov ? 'scale(1.2)' : 'scale(1)',
                                       transition: 'all 0.2s' }} />
                          : <AlertTriangle size={14} className="inline"
                              style={{ color: '#FFD700',
                                       filter: isHov ? 'drop-shadow(0 0 6px #FFD700)' : 'none',
                                       transform: isHov ? 'scale(1.2)' : 'scale(1)',
                                       transition: 'all 0.2s' }} />}
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>

          <div className="px-3 py-2 border-t border-gray-800 text-gray-600 text-xs flex justify-between">
            <span>{filtered.length} / {CORRECTIONS.length} règles affichées</span>
            <span>
              <span className="text-[#00ff88]">{CORRECTIONS.filter(c => c.statut==='ok').length} OK</span>
              {' · '}
              <span className="text-[#FFD700]">{CORRECTIONS.filter(c => c.statut==='warn').length} WARN</span>
            </span>
          </div>
        </div>
      </div>
    </section>
  )
}
