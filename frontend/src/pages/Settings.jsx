import { useState } from 'react'
import { Bell, Building2, Check, Database, Globe2, ShieldCheck, SlidersHorizontal, UserRound } from 'lucide-react'
import { PageHeading, Panel, SectionHeading } from '../components/Ui'
import usePersistentState from '../hooks/usePersistentState'

function Toggle({ checked, onChange, label }) {
  return <button role="switch" aria-checked={checked} aria-label={label} className={`toggle ${checked ? 'on' : ''}`} onClick={() => onChange(!checked)}><span /></button>
}

export default function Settings() {
  const [preferences, setPreferences] = usePersistentState('plantpulse-settings', { email: true, critical: true, weekly: false, compact: false, demo: true })
  const [saved, setSaved] = useState(false)
  const toggle = (key, value) => { setPreferences((current) => ({ ...current, [key]: value })); setSaved(false) }
  return (
    <>
      <PageHeading eyebrow="WORKSPACE PREFERENCES" title="Settings" description="Manage your facility profile and notification preferences." action={saved && <span className="saved-note"><Check size={15} /> Preferences saved</span>} />
      <div className="settings-layout">
        <nav className="settings-nav"><a className="selected"><UserRound size={16} /> Profile</a><a><Building2 size={16} /> Facility</a><a><Bell size={16} /> Notifications</a><a><SlidersHorizontal size={16} /> Preferences</a><a><ShieldCheck size={16} /> Security</a></nav>
        <div className="settings-content">
          <Panel className="settings-panel"><SectionHeading title="Your profile" subtitle="Personal details for your PlantPulse workspace" /><div className="profile-settings"><div className="profile-avatar large">AM</div><div><strong>Alex Morgan</strong><span>Plant Manager</span></div><button className="button button-outline">Change photo</button></div><div className="settings-form-grid"><label>Full name<input defaultValue="Alex Morgan" /></label><label>Work email<input defaultValue="alex.morgan@northstar.example" type="email" /></label><label>Role<input defaultValue="Plant Manager" /></label><label>Time zone<select defaultValue="America/Chicago"><option value="America/Chicago">Central Time (US & Canada)</option><option value="America/New_York">Eastern Time (US & Canada)</option><option value="Europe/London">London</option></select></label></div></Panel>
          <Panel className="settings-panel"><SectionHeading title="Notifications" subtitle="Choose which updates you want to receive" /><div className="preference-row"><div><strong>Critical risk alerts</strong><span>Get notified when a critical disruption signal is identified.</span></div><Toggle label="Critical risk alerts" checked={preferences.critical} onChange={(value) => toggle('critical', value)} /></div><div className="preference-row"><div><strong>Email notifications</strong><span>Receive important alerts and escalations by email.</span></div><Toggle label="Email notifications" checked={preferences.email} onChange={(value) => toggle('email', value)} /></div><div className="preference-row"><div><strong>Weekly performance digest</strong><span>A weekly summary of production, downtime, and quality.</span></div><Toggle label="Weekly performance digest" checked={preferences.weekly} onChange={(value) => toggle('weekly', value)} /></div></Panel>
          <Panel className="settings-panel"><SectionHeading title="Workspace" subtitle="Application and data settings" /><div className="preference-row"><div className="setting-icon"><Globe2 size={17} /><div><strong>Northstar Plant</strong><span>Active facility · Chicago, Illinois</span></div></div><span className="connection-pill"><i /> Connected</span></div><div className="preference-row"><div className="setting-icon"><Database size={17} /><div><strong>Demo data mode</strong><span>Uses local sample data. No live backend connection.</span></div></div><Toggle label="Demo data mode" checked={preferences.demo} onChange={(value) => toggle('demo', value)} /></div></Panel>
          <div className="settings-save"><span><ShieldCheck size={15} /> Your preferences are stored in this browser.</span><button className="button button-primary" onClick={() => setSaved(true)}><Check size={15} /> Save changes</button></div>
        </div>
      </div>
    </>
  )
}
