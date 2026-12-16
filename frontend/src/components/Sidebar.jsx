import { Activity, AlertTriangle, BarChart3, Boxes, ChevronLeft, Gauge, Lightbulb, Settings2, ShieldAlert, Sparkles } from 'lucide-react'
import { NavLink } from 'react-router-dom'

const links = [
  { label: 'Overview', path: '/', icon: Gauge },
  { label: 'Production Monitoring', path: '/monitoring', icon: Activity },
  { label: 'Risk Intelligence', path: '/risks', icon: ShieldAlert },
  { label: 'Alerts & Escalations', path: '/alerts', icon: AlertTriangle, badge: '4' },
  { label: 'Recommendations', path: '/recommendations', icon: Lightbulb },
  { label: 'Reports', path: '/reports', icon: BarChart3 },
]

export default function Sidebar({ mobileOpen, onNavigate }) {
  return (
    <aside className={`sidebar ${mobileOpen ? 'mobile-open' : ''}`}>
      <div className="brand-row">
        <div className="brand-mark"><Boxes size={21} strokeWidth={2.2} /></div>
        <div className="brand-copy"><strong>PlantPulse<span> AI</span></strong><small>OPERATIONS INTELLIGENCE</small></div>
        <button className="mobile-close" aria-label="Close menu" onClick={onNavigate}><ChevronLeft size={18} /></button>
      </div>
      <div className="plant-select"><div className="plant-avatar">N</div><div><span className="plant-label">ACTIVE FACILITY</span><strong>Northstar Plant <span className="online-indicator" /></strong></div><span className="plant-chevron">⌄</span></div>
      <div className="nav-section-label">WORKSPACE</div>
      <nav className="side-nav">
        {links.map(({ label, path, icon: Icon, badge }) => (
          <NavLink key={path} to={path} end={path === '/'} onClick={onNavigate} className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
            <Icon size={18} strokeWidth={1.8} /><span>{label}</span>{badge && <small className="nav-badge">{badge}</small>}
          </NavLink>
        ))}
      </nav>
      <div className="sidebar-spacer" />
      <div className="ai-status-card">
        <div className="ai-status-title"><span><Sparkles size={15} /> Pulse AI</span><span className="live-pill">ON DEMAND</span></div>
        <p>Run machine-risk analysis on demo sensor readings. Other risk categories remain sample signals.</p>
        <div className="ai-status-foot"><span><i /> Demo mode · sample signals</span><span>AI on demand</span></div>
      </div>
      <NavLink to="/settings" onClick={onNavigate} className={({ isActive }) => `nav-link settings-link ${isActive ? 'active' : ''}`}><Settings2 size={18} strokeWidth={1.8} /><span>Settings</span></NavLink>
      <div className="sidebar-profile">
        <div className="profile-avatar">AM</div>
        <div className="profile-copy"><strong>Alex Morgan</strong><span>Plant Manager</span></div>
        <span className="profile-menu">···</span>
      </div>
      <div className="sidebar-version">PLANTPULSE AI <span>v1.0.4</span></div>
    </aside>
  )
}
