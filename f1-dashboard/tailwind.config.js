/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        carbon:  '#0a0a0a',
        ferrari: '#E8002D',
        gold:    '#FFD700',
        neon:    '#00ff88',
      },
      fontFamily: {
        racing: ['Share Tech Mono', 'Courier New', 'monospace'],
      },
      keyframes: {
        blink:   { '0%,100%': { opacity: 1 }, '50%': { opacity: 0 } },
        scroll:  { '0%': { transform: 'translateY(0)' }, '100%': { transform: 'translateY(-50%)' } },
        speedIn: { '0%': { width: '0%' }, '100%': { width: 'var(--target-w)' } },
        pulse2:  { '0%,100%': { boxShadow: '0 0 6px #E8002D' }, '50%': { boxShadow: '0 0 22px #E8002D, 0 0 40px #E8002D44' } },
      },
      animation: {
        blink:   'blink 1s step-start infinite',
        scroll:  'scroll 18s linear infinite',
        pulse2:  'pulse2 2s ease-in-out infinite',
      },
    },
  },
  plugins: [],
}
