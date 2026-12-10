/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        brand: {
          50: '#f0fdf4',
          500: '#22a06a',
          600: '#168a59',
          700: '#126e49',
        },
      },
    },
  },
  plugins: [],
}
