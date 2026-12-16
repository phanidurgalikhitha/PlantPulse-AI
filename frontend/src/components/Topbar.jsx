import { Bell, ChevronDown, Menu, Search } from 'lucide-react'
import { useLocation } from 'react-router-dom'

const pageNames = {
  '/': 'Overview',
  '/monitoring': 'Production monitoring',
  '/risks': 'Risk intelligence',
  '/alerts': 'Alerts & escalations',
  '/recommendations': 'Recommendations',
  '/reports': 'Reports',
  '/settings': 'Settings',
}

export default function Topbar({ query, setQuery, onMenu }) {
  const location = useLocation()
  const date = new Intl.DateTimeFormat('en-US', { weekday: 'short', month: 'short', day: 'numeric' }).format(new Date())
  return (
    <header className="topbar">
      <button className="mobile-menu" aria-label="Open menu" onClick={onMenu}><Menu size={21} /></button>
      <div className="breadcrumb"><span>Northstar Plant</span><span className="crumb-slash">/</span><strong>{pageNames[location.pathname] || 'Overview'}</strong></div>
      <div className="topbar-right">
        <label className="search-box"><Search size={16} /><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search anything..." /><kbd>⌘ K</kbd></label>
        <div className="topbar-date">{date}</div>
        <button className="notification-button" aria-label="Notifications"><Bell size={18} /><i /></button>
        <div className="topbar-user"><div className="topbar-avatar">AM</div><ChevronDown size={14} /></div>
      </div>
    </header>
  )
}
