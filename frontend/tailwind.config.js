/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx,ts,tsx}'],
  theme: {
    extend: {
      colors: {
        navy: { 800: '#142B4A', 900: '#0D1E33' },
        teal: {
          50: '#E7F5F2', 100: '#C8EBE5', 200: '#9DD8CE',
          300: '#6DC4B8', 400: '#3DB0A2', 500: '#0D9488',
          600: '#0D9488', 700: '#0A7A71', 800: '#086059', 900: '#064D48'
        },
        slate: {
          50: '#F5F7FA', 100: '#EEF2F7', 200: '#E2E8F0',
          300: '#CBD5E1', 400: '#94A3B8', 500: '#64748B',
          600: '#475569', 700: '#334155', 800: '#1E293B', 900: '#0F172A'
        }
      },
      fontFamily: { sans: ['Inter', 'system-ui', 'sans-serif'] },
      boxShadow: {
        card: '0 1px 3px 0 rgb(0 0 0 / 0.08), 0 1px 2px -1px rgb(0 0 0 / 0.05)',
        elevated: '0 4px 12px 0 rgb(0 0 0 / 0.08)',
      }
    }
  },
  plugins: []
}
