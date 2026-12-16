import { useState } from 'react'
import { Outlet, useLocation } from 'react-router-dom'
import Sidebar from '../components/Sidebar'
import Topbar from '../components/Topbar'

export default function MainLayout() {
  const [query, setQuery] = useState('')
  const [mobileOpen, setMobileOpen] = useState(false)
  const location = useLocation()

  return (
    <div className="app-shell">
      <Sidebar mobileOpen={mobileOpen} onNavigate={() => setMobileOpen(false)} />
      {mobileOpen && <button className="sidebar-backdrop" aria-label="Close menu" onClick={() => setMobileOpen(false)} />}
      <main className="main-area">
        <Topbar query={query} setQuery={setQuery} onMenu={() => setMobileOpen(true)} />
        <div className="content-area" key={location.pathname}>
          <Outlet context={{ query }} />
        </div>
        <footer className="app-footer"><span>PlantPulse AI <span className="footer-dot">•</span> Operations intelligence</span><span>Demo environment · Sample data</span></footer>
      </main>
    </div>
  )
}
