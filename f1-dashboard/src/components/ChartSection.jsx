import React, { useState, useEffect } from 'react'
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  PieChart, Pie, Cell, Legend, LineChart, Line, ReferenceLine
} from 'recharts'
import { PILOTES, ERREURS_PAR_CATEGORIE, VEHICULES } from '../data/mockData'
import { BarChart2, PieChart as PieIcon, Activity } from 'lucide-react'

/* ── Tooltips personnalisés ──────────────────────────── */
const TooltipBar = ({ active, payload }) => {
  if (!active || !payload?.length) return null
  const p = payload[0].payload
  return (
    <div className="bg-[#0d0d0d] border border-[#E8002D44] rounded p-2.5 text-xs font-mono shadow-xl">
      <div className="text-[#FFD700] font-bold mb-1">{p.nom}</div>
      <div className="text-[#E8002D]">{payload[0].value} pts</div>
      <div className="text-gray-500">{p.equipe}</div>
    </div>
  )
}

const TooltipPie = ({ active, payload }) => {
  if (!active || !payload?.length) return null
  const d = payload[0]
  return (
    <div className="bg-[#0d0d0d] border border-gray-700 rounded p-2.5 text-xs font-mono shadow-xl">
      <div className="font-bold mb-1" style={{ color: d.payload.fill }}>{d.name}</div>
      <div className="text-white">{d.value} erreurs</div>
      <div className="text-gray-500">{Math.round(d.value / 22 * 100)}% du total</div>
    </div>
  )
}

const TooltipLine = ({ active, payload }) => {
  if (!active || !payload?.length) return null
  return (
    <div className="bg-[#0d0d0d] border border-[#00ff8844] rounded p-2 text-xs font-mono">
      <div className="text-[#00ff88] font-bold">{payload[0].payload.modele}</div>
      <div className="text-gray-300">{payload[0].value} CV</div>
    </div>
  )
}

/* ── Label personnalisé pour les barres ─────────────── */
const CustomBarLabel = ({ x, y, width, value }) => (
  <text x={x + width / 2} y={y - 4} textAnchor="middle"
        fontSize="9" fill="#666" fontFamily="monospace">{value}</text>
)

/* ── Tabs ────────────────────────────────────────────── */
const TABS = [
  { id: 'bar',  label: 'Points',    Icon: BarChart2 },
  { id: 'pie',  label: 'Erreurs',   Icon: PieIcon  },
  { id: 'line', label: 'Puissance', Icon: Activity  },
]

export default function ChartSection() {
  const [tab,    setTab]    = useState('bar')
  const [loaded, setLoaded] = useState(false)

  // Délai d'apparition pour l'animation d'entrée des charts
  useEffect(() => {
    const t = setTimeout(() => setLoaded(true), 400)
    return () => clearTimeout(t)
  }, [])

  const barData = PILOTES.map(p => ({ nom: p.nom, points: p.points, equipe: p.equipe }))
  const lineData = VEHICULES.map(v => ({ modele: v.modele, puissance: v.puissance }))

  return (
    <section className="px-6 py-4">
      <div className="max-w-screen-2xl mx-auto">

        {/* Titre + onglets */}
        <div className="flex flex-wrap items-center justify-between gap-3 mb-3">
          <h2 className="text-[#FFD700] text-xs tracking-[0.3em] font-bold text-neon-gold">
            ▶ ANALYSE STATISTIQUE
          </h2>
          <div className="flex gap-1">
            {TABS.map(({ id, label, Icon }) => (
              <button key={id} onClick={() => setTab(id)}
                      className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded border
                                 font-bold tracking-wider transition-all duration-200"
                      style={{
                        background:  tab === id ? '#E8002D22' : 'transparent',
                        borderColor: tab === id ? '#E8002D'   : '#333',
                        color:       tab === id ? '#E8002D'   : '#666',
                        boxShadow:   tab === id ? '0 0 8px #E8002D44' : 'none',
                      }}>
                <Icon size={11} />{label}
              </button>
            ))}
          </div>
        </div>

        <div className="card-bg border border-gray-800 rounded-xl p-4 overflow-hidden"
             style={{ opacity: loaded ? 1 : 0, transform: loaded ? 'translateY(0)' : 'translateY(12px)',
                      transition: 'all 0.5s ease-out' }}>

          {/* ── Bar chart ── */}
          {tab === 'bar' && (
            <>
              <div className="text-[#E8002D] text-xs font-bold tracking-widest mb-3">
                CHAMPIONNAT PILOTES 2024 — POINTS MARQUÉS
              </div>
              <ResponsiveContainer width="100%" height={240}>
                <BarChart data={barData} margin={{ top:20, right:10, left:-15, bottom:5 }}
                          barCategoryGap="25%">
                  <CartesianGrid strokeDasharray="2 4" stroke="#1a1a1a" vertical={false}/>
                  <XAxis dataKey="nom" tick={{ fill:'#555', fontSize:9, fontFamily:'monospace' }}
                         axisLine={{ stroke:'#222' }} tickLine={false} />
                  <YAxis tick={{ fill:'#444', fontSize:9, fontFamily:'monospace' }}
                         axisLine={false} tickLine={false} />
                  <Tooltip content={<TooltipBar />} cursor={{ fill:'#ffffff06' }} />
                  <ReferenceLine y={100} stroke="#333" strokeDasharray="3 3"/>
                  <Bar dataKey="points" radius={[4,4,0,0]}
                       label={<CustomBarLabel />}>
                    {barData.map((_, i) => {
                      const fills = ['#E8002D','#FFD700','#E8002D88','#FF8000','#358C7588','#E8002D66','#27F4D288']
                      return (
                        <Cell key={i} fill={fills[i] || '#333'}
                              style={{ filter: i < 2 ? `drop-shadow(0 0 5px ${fills[i]})` : 'none' }}/>
                      )
                    })}
                  </Bar>
                </BarChart>
              </ResponsiveContainer>
              {/* Légende podium */}
              <div className="flex gap-3 mt-2 text-[10px] font-mono justify-end">
                {[['🥇','Verstappen','#E8002D'],['🥈','Norris','#FFD700'],['🥉','Leclerc','#E8002D88']].map(([m,n,c]) => (
                  <span key={n} style={{ color: c }}>{m} {n}</span>
                ))}
              </div>
            </>
          )}

          {/* ── Pie chart ── */}
          {tab === 'pie' && (
            <>
              <div className="text-[#E8002D] text-xs font-bold tracking-widest mb-3">
                RÉPARTITION DES ERREURS PAR CATÉGORIE — 22 ANOMALIES
              </div>
              <div className="flex flex-col md:flex-row items-center gap-4">
                <ResponsiveContainer width="100%" height={240}>
                  <PieChart>
                    <Pie data={ERREURS_PAR_CATEGORIE}
                         cx="50%" cy="50%"
                         innerRadius={65} outerRadius={95}
                         paddingAngle={5} dataKey="value" stroke="none"
                         animationBegin={200} animationDuration={900}>
                      {ERREURS_PAR_CATEGORIE.map((e, i) => (
                        <Cell key={i} fill={e.fill}
                              style={{ filter: `drop-shadow(0 0 8px ${e.fill}88)`,
                                       cursor: 'pointer' }}/>
                      ))}
                    </Pie>
                    <Tooltip content={<TooltipPie />} />
                    <Legend formatter={(v, entry) => (
                      <span style={{ color: entry.color, fontSize: 10, fontFamily: 'monospace' }}>
                        {v}
                      </span>
                    )} iconType="circle" iconSize={8} />
                  </PieChart>
                </ResponsiveContainer>
                {/* Stats texte */}
                <div className="shrink-0 space-y-2 min-w-[140px]">
                  {ERREURS_PAR_CATEGORIE.map(e => (
                    <div key={e.name} className="flex items-center gap-2">
                      <div className="h-2 w-2 rounded-full shrink-0"
                           style={{ background: e.fill, boxShadow: `0 0 4px ${e.fill}` }}/>
                      <span className="text-[10px] text-gray-400 flex-1 font-mono">{e.name}</span>
                      <span className="text-[10px] font-bold font-mono" style={{ color: e.fill }}>
                        {e.value}
                      </span>
                    </div>
                  ))}
                  <div className="border-t border-gray-800 pt-2 text-[10px] font-mono">
                    <span className="text-gray-500">TOTAL </span>
                    <span className="text-[#E8002D] font-bold">
                      {ERREURS_PAR_CATEGORIE.reduce((s,e) => s + e.value, 0)}
                    </span>
                  </div>
                </div>
              </div>
            </>
          )}

          {/* ── Line chart puissance ── */}
          {tab === 'line' && (
            <>
              <div className="text-[#E8002D] text-xs font-bold tracking-widest mb-3">
                PUISSANCE MOTEUR PAR MONOPLACE — CV (DONNÉES CORRIGÉES)
              </div>
              <ResponsiveContainer width="100%" height={240}>
                <LineChart data={lineData} margin={{ top:20, right:20, left:-15, bottom:5 }}>
                  <CartesianGrid strokeDasharray="2 4" stroke="#1a1a1a" />
                  <XAxis dataKey="modele" tick={{ fill:'#555', fontSize:9, fontFamily:'monospace' }}
                         axisLine={{ stroke:'#222' }} tickLine={false} />
                  <YAxis domain={[900, 1100]} tick={{ fill:'#444', fontSize:9, fontFamily:'monospace' }}
                         axisLine={false} tickLine={false} />
                  <Tooltip content={<TooltipLine />} cursor={{ stroke:'#E8002D33', strokeWidth:1 }}/>
                  <ReferenceLine y={1000} stroke="#E8002D44" strokeDasharray="4 2"
                                 label={{ value:'1000 CV', fill:'#E8002D55', fontSize:9 }}/>
                  <Line type="monotone" dataKey="puissance" stroke="#00ff88" strokeWidth={2.5}
                        dot={{ fill:'#00ff88', r:4, strokeWidth:0 }}
                        activeDot={{ fill:'#00ff88', r:6, boxShadow:'0 0 8px #00ff88' }}
                        style={{ filter:'drop-shadow(0 0 4px #00ff88)' }}
                        animationDuration={1200} />
                </LineChart>
              </ResponsiveContainer>
              <div className="text-[10px] text-gray-600 font-mono text-right mt-1">
                Moyenne : {Math.round(VEHICULES.reduce((s,v) => s + v.puissance, 0) / VEHICULES.length)} CV
              </div>
            </>
          )}
        </div>
      </div>
    </section>
  )
}
