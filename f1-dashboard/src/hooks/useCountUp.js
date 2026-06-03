import { useEffect, useState, useRef } from 'react'

/**
 * Hook personnalisé : incrémente une valeur de 0 à `target` sur `duration` ms.
 * Utilise requestAnimationFrame pour une animation fluide.
 *
 * @param {number} target   - valeur finale
 * @param {number} duration - durée totale en ms (défaut 1400)
 * @param {number} delay    - délai avant démarrage en ms (défaut 0)
 * @param {number} decimals - nombre de décimales affichées (défaut 0)
 */
export function useCountUp(target, duration = 1400, delay = 0, decimals = 0) {
  const [value, setValue] = useState(0)
  const rafRef  = useRef(null)
  const startTs = useRef(null)

  useEffect(() => {
    let timeout
    const run = () => {
      startTs.current = null
      rafRef.current = requestAnimationFrame(function step(ts) {
        if (!startTs.current) startTs.current = ts
        const elapsed  = ts - startTs.current
        const progress = Math.min(elapsed / duration, 1)
        // easeOutExpo
        const ease = progress === 1 ? 1 : 1 - Math.pow(2, -10 * progress)
        setValue(parseFloat((ease * target).toFixed(decimals)))
        if (progress < 1) {
          rafRef.current = requestAnimationFrame(step)
        }
      })
    }
    timeout = setTimeout(run, delay)
    return () => {
      clearTimeout(timeout)
      if (rafRef.current) cancelAnimationFrame(rafRef.current)
    }
  }, [target, duration, delay, decimals])

  return value
}
