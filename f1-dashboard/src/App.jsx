import React from 'react'
import Header             from './components/Header'
import StatsBar           from './components/StatsBar'
import CorrectionTable    from './components/CorrectionTable'
import PiloteCard         from './components/PiloteCard'
import CircuitMap         from './components/CircuitMap'
import LogStream          from './components/LogStream'
import ChartSection       from './components/ChartSection'
import PitStopPanel       from './components/PitStopPanel'
import VehiculePanel      from './components/VehiculePanel'
import LiveTimingBoard    from './components/LiveTimingBoard'
import ParticleCanvas     from './components/ParticleCanvas'
import CheckeredSeparator from './components/CheckeredSeparator'
import RadioToast         from './components/RadioToast'

export default function App() {
  return (
    <div className="relative min-h-screen bg-carbon text-gray-300 font-racing">

      {/* ── Couche 0 : Effets de fond ── */}
      <ParticleCanvas />
      {/* Scan line CRT */}
      <div className="scan-line" />

      {/* ── Couche 1 : Contenu ── */}
      <div className="relative" style={{ zIndex: 1 }}>
        <Header />

        <main className="pb-16">

          {/* ① KPIs globaux */}
          <StatsBar />

          <CheckeredSeparator label="LIVE TIMING" />

          {/* ② Tableau de bord live — nouveau */}
          <LiveTimingBoard />

          <CheckeredSeparator label="PILOTES" />

          {/* ③ Grille pilotes */}
          <PiloteCard />

          <CheckeredSeparator label="MONOPLACES" />

          {/* ④ Fiches techniques — nouveau */}
          <VehiculePanel />

          <CheckeredSeparator label="CIRCUITS" />

          {/* ⑤ Circuits avec tracés SVG */}
          <CircuitMap />

          <CheckeredSeparator label="PIT STOPS" />

          {/* ⑥ Arrêts aux stands */}
          <PitStopPanel />

          <CheckeredSeparator label="RÈGLES DE CORRECTION" />

          {/* ⑦ 20 corrections interactives */}
          <CorrectionTable />

          <CheckeredSeparator label="ANALYSES & LOGS" />

          {/* ⑧ Charts 3 onglets + terminal */}
          <div className="grid grid-cols-1 xl:grid-cols-3 gap-0">
            <div className="xl:col-span-2">
              <ChartSection />
            </div>
            <div className="xl:col-span-1">
              <LogStream />
            </div>
          </div>

        </main>

        {/* Footer */}
        <footer className="border-t border-gray-800 px-6 py-4"
                style={{ background:'linear-gradient(180deg,#0a0a0a,#050505)' }}>
          <div className="max-w-screen-2xl mx-auto flex flex-wrap justify-between items-center
                          gap-3 text-[10px] font-mono">
            <div className="flex items-center gap-3">
              <svg width="28" height="18" viewBox="0 0 56 36" fill="none">
                <rect width="56" height="36" rx="4" fill="#E8002D"/>
                <text x="4" y="26" fontSize="22" fontWeight="900" fontFamily="monospace" fill="white">F1</text>
              </svg>
              <span className="text-gray-600">DATA CORRECTION SYSTEM v1.0.0</span>
            </div>
            <div className="flex gap-4 text-gray-700">
              <span>Java 17 · 20 règles</span>
              <span className="text-[#E8002D]">27 corrections</span>
              <span>5 entités traitées</span>
            </div>
            <div className="flex gap-3 text-gray-700">
              <span>React 18</span>
              <span>Vite 5</span>
              <span>Tailwind</span>
              <span>Recharts</span>
            </div>
          </div>
        </footer>
      </div>

      {/* ── Couche 2 : Overlays ── */}
      <RadioToast />
    </div>
  )
}
