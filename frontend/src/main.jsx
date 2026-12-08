import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App.jsx'
import './styles/globals.css'

// Apply stored theme immediately before React mounts (prevents flash)
try {
  const stored = localStorage.getItem('cov-theme')
  const theme  = stored ? JSON.parse(stored)?.state?.theme : 'light'
  document.documentElement.setAttribute('data-theme', theme || 'light')
} catch {
  document.documentElement.setAttribute('data-theme', 'light')
}

const rootEl = document.getElementById('root')
if (!rootEl) {
  document.body.innerHTML = '<h1 style="color:red;padding:2rem">ERROR: #root element not found in index.html</h1>'
} else {
  ReactDOM.createRoot(rootEl).render(
    <React.StrictMode>
      <App />
    </React.StrictMode>
  )
}
