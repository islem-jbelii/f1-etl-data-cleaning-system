import React, { useEffect, useState } from 'react'
import { Radio, X } from 'lucide-react'

const MESSAGES = [
  { id: 1, delay: 1200,  msg: 'BOX BOX BOX — 27 corrections appliquées',    color: '#E8002D' },
  { id: 2, delay: 4000,  msg: 'COMPILATION RÉUSSIE — 0 erreur javac',        color: '#00ff88' },
  { id: 3, delay: 7000,  msg: 'JSON EXPORTÉ — donnees_corrigees.json',        color: '#FFD700' },
  { id: 4, delay: 10500, msg: 'DOUBLONS ÉLIMINÉS — id=1 ignoré',              color: '#00aaff' },
  { id: 5, delay: 14000, msg: 'PIPELINE TERMINÉ — 5 entités traitées',        color: '#00ff88' },
]

function Toast({ message, color, onClose }) {
  const [visible, setVisible] = useState(false)

  useEffect(() => {
    // Entrée
    const t1 = setTimeout(() => setVisible(true), 30)
    // Auto-fermeture après 3.5 s
    const t2 = setTimeout(() => { setVisible(false); setTimeout(onClose, 400) }, 3500)
    return () => { clearTimeout(t1); clearTimeout(t2) }
  }, [onClose])

  return (
    <div className="flex items-center gap-3 px-4 py-3 rounded-lg border font-mono text-xs
                    shadow-2xl cursor-pointer transition-all duration-300"
         style={{
           background:   `linear-gradient(135deg, #111 0%, #1a1a1a 100%)`,
           borderColor:  color + '88',
           boxShadow:    `0 0 20px ${color}44, 0 4px 24px #00000088`,
           opacity:      visible ? 1 : 0,
           transform:    visible ? 'translateX(0)' : 'translateX(120%)',
         }}
         onClick={() => { setVisible(false); setTimeout(onClose, 400) }}>

      {/* Animated radio icon */}
      <div className="relative shrink-0">
        <Radio size={16} style={{ color }} />
        <span className="absolute -top-0.5 -right-0.5 h-2 w-2 rounded-full animate-blink"
              style={{ background: color, boxShadow: `0 0 6px ${color}` }} />
      </div>

      {/* Message */}
      <div>
        <div className="text-[9px] tracking-[0.3em] mb-0.5" style={{ color: color + 'aa' }}>
          🎙️ F1 RADIO — INGÉNIEUR DE COURSE
        </div>
        <div className="font-bold tracking-wide" style={{ color }}>
          {message}
        </div>
      </div>

      {/* Close */}
      <button className="ml-2 text-gray-600 hover:text-gray-400 shrink-0"
              onClick={e => { e.stopPropagation(); setVisible(false); setTimeout(onClose, 400) }}>
        <X size={12} />
      </button>
    </div>
  )
}

export default function RadioToast() {
  const [queue, setQueue] = useState([])

  useEffect(() => {
    const timers = MESSAGES.map(m =>
      setTimeout(() => {
        setQueue(q => [...q, m])
      }, m.delay)
    )
    return () => timers.forEach(clearTimeout)
  }, [])

  const dismiss = (id) => setQueue(q => q.filter(m => m.id !== id))

  if (queue.length === 0) return null

  return (
    <div className="fixed bottom-6 right-6 z-50 flex flex-col gap-2 items-end pointer-events-none"
         style={{ maxWidth: '340px' }}>
      {queue.map(m => (
        <div key={m.id} className="pointer-events-auto w-full">
          <Toast message={m.msg} color={m.color} onClose={() => dismiss(m.id)} />
        </div>
      ))}
    </div>
  )
}
