/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        'bg-void': '#0a0710',
        'bg-panel': '#150f24',
        'purple-deep': '#472463',
        'purple-mid': '#905fa8',
        'purple-glow': '#c9a6e0',
        'text-primary': '#f3eefb',
        'text-muted': '#9c8fb5',
      },
      fontFamily: {
        display: ['"Chakra Petch"', 'sans-serif'],
        body: ['"Inter"', 'sans-serif'],
      },
    },
  },
  plugins: [],
}

