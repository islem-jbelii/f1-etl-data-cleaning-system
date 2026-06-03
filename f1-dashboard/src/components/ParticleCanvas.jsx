import React, { useEffect, useRef } from 'react'

const COLORS = ['#E8002D', '#FFD700', '#00ff88', '#00aaff', '#ffffff', '#ff8800']

/**
 * Canvas de particules légères style confettis de podium.
 * Les particules tombent doucement avec une légère dérive horizontale sinusoïdale.
 * Opacité très faible pour ne pas gêner la lisibilité.
 */
export default function ParticleCanvas() {
  const canvasRef = useRef(null)

  useEffect(() => {
    const canvas = canvasRef.current
    if (!canvas) return
    const ctx = canvas.getContext('2d')

    // Redimensionnement
    const resize = () => {
      canvas.width  = window.innerWidth
      canvas.height = window.innerHeight
    }
    resize()
    window.addEventListener('resize', resize)

    // Génération des particules
    const COUNT = 55
    const particles = Array.from({ length: COUNT }, (_, i) => ({
      x:     Math.random() * window.innerWidth,
      y:     Math.random() * window.innerHeight,
      r:     Math.random() * 2.5 + 0.5,
      color: COLORS[Math.floor(Math.random() * COLORS.length)],
      speed: Math.random() * 0.4 + 0.15,
      drift: Math.random() * 0.6 - 0.3,   // dérive horizontale
      phase: Math.random() * Math.PI * 2,  // phase sinusoïdale individuelle
      alpha: Math.random() * 0.18 + 0.05,
      // Certaines particules sont des rectangles (confetti)
      shape: Math.random() > 0.5 ? 'rect' : 'circle',
      w:     Math.random() * 5 + 2,
      h:     Math.random() * 3 + 1,
      angle: Math.random() * Math.PI,
      spin:  (Math.random() - 0.5) * 0.04,
    }))

    let frame = 0
    let raf

    const draw = () => {
      ctx.clearRect(0, 0, canvas.width, canvas.height)
      frame++

      particles.forEach(p => {
        // Mouvement
        p.y += p.speed
        p.x += Math.sin(frame * 0.01 + p.phase) * p.drift
        p.angle += p.spin

        // Reboucler en haut
        if (p.y > canvas.height + 10) {
          p.y = -10
          p.x = Math.random() * canvas.width
        }
        if (p.x > canvas.width + 10)  p.x = -10
        if (p.x < -10) p.x = canvas.width + 10

        ctx.save()
        ctx.globalAlpha = p.alpha
        ctx.fillStyle   = p.color
        ctx.translate(p.x, p.y)
        ctx.rotate(p.angle)

        if (p.shape === 'circle') {
          ctx.beginPath()
          ctx.arc(0, 0, p.r, 0, Math.PI * 2)
          ctx.fill()
        } else {
          ctx.fillRect(-p.w / 2, -p.h / 2, p.w, p.h)
        }
        ctx.restore()
      })

      raf = requestAnimationFrame(draw)
    }

    draw()
    return () => {
      cancelAnimationFrame(raf)
      window.removeEventListener('resize', resize)
    }
  }, [])

  return (
    <canvas
      ref={canvasRef}
      className="fixed inset-0 pointer-events-none"
      style={{ zIndex: 0, opacity: 0.65 }}
    />
  )
}
