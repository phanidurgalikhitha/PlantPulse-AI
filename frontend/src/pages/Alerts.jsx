import { useMemo, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { AlertTriangle, ArrowUpRight, Check, ChevronDown, Plus, Search, X } from 'lucide-react'
import { initialAlerts } from '../data/sampleData'
import usePersistentState from '../hooks/usePersistentState'
import { EmptyState, PageHeading, Panel, SectionHeading, SeverityBadge, StatusBadge } from '../components/Ui'

const teams = ['Maintenance', 'Procurement', 'Quality', 'Operations', 'Planning']

export default function Alerts() {
  const { query = '' } = useOutletContext()
  const [alerts, setAlerts] = usePersistentState('plantpulse-alerts', initialAlerts)
  const [severity, setSeverity] = useState('All severities')
  const [status, setStatus] = useState('All statuses')
  const [modal, setModal] = useState(null)
  const [form, setForm] = useState({ title: '', category: 'Machine downtime', severity: 'Medium', team: 'Maintenance', line: 'Assembly line A · LN-01', detail: '' })
  const filtered = useMemo(() => alerts.filter((alert) =>
    (severity === 'All severities' || alert.severity === severity) &&
    (status === 'All statuses' || alert.status === status) &&
    `${alert.id} ${alert.title} ${alert.category} ${alert.team} ${alert.line}`.toLowerCase().includes(query.toLowerCase()),
  ), [alerts, severity, status, query])
  const updateAlert = (id, patch) => setAlerts((current) => current.map((item) => item.id === id ? { ...item, ...patch } : item))
  const createAlert = (event) => {
    event.preventDefault()
    if (!form.title.trim()) return
    const nextNumber = alerts.reduce((max, alert) => Math.max(max, Number(alert.id.slice(4)) || 0), 0) + 1
    const next = { ...form, id: `ALT-${String(nextNumber).padStart(4, '0')}`, created: 'Just now', status: 'Open' }
    setAlerts((current) => [next, ...current])
    setModal(null)
    setForm({ title: '', category: 'Machine downtime', severity: 'Medium', team: 'Maintenance', line: 'Assembly line A · LN-01', detail: '' })
  }
  const activeCount = alerts.filter((alert) => alert.status !== 'Resolved').length

  return (
    <>
      <PageHeading eyebrow="OPERATIONS RESPONSE" title="Alerts & escalations" description="Coordinate response across teams and keep production moving." action={<button className="button button-primary" onClick={() => setModal({ type: 'create' })}><Plus size={16} /> Create alert</button>} />
      <div className="alert-summary">
        <div><span className="alert-summary-icon red"><AlertTriangle size={17} /></span><span><strong>{activeCount} active alerts</strong><small>Requiring team attention</small></span></div>
        <div className="alert-summary-divider" />
        <div><span className="severity-badge critical">1 Critical</span><span className="severity-badge high">1 High</span><span className="severity-badge medium">1 Medium</span></div>
        <div className="alert-response-note"><i /> Response teams online</div>
      </div>
      <Panel className="alerts-panel">
        <SectionHeading title="Alert inbox" subtitle={`${filtered.length} alerts in this view`} action={<div className="filter-row"><label className="table-search"><Search size={14} /><input placeholder="Search alerts" value={query} readOnly /></label><select value={severity} onChange={(event) => setSeverity(event.target.value)} aria-label="Filter by severity">{['All severities', 'Critical', 'High', 'Medium', 'Low'].map((value) => <option key={value}>{value}</option>)}</select><select value={status} onChange={(event) => setStatus(event.target.value)} aria-label="Filter by status">{['All statuses', 'Open', 'In Progress', 'Resolved'].map((value) => <option key={value}>{value}</option>)}</select></div>} />
        {filtered.length ? <div className="table-scroll"><table className="data-table alerts-table"><thead><tr><th>ALERT</th><th>CATEGORY</th><th>SEVERITY</th><th>ASSIGNED TEAM</th><th>CREATED</th><th>STATUS</th><th></th></tr></thead><tbody>
          {filtered.map((alert) => <tr key={alert.id}><td><button className="alert-title-button" onClick={() => setModal({ type: 'details', alert })}><span className="alert-id">{alert.id}</span><strong>{alert.title}</strong><small>{alert.line}</small></button></td><td>{alert.category}</td><td><SeverityBadge value={alert.severity} /></td><td><select className="inline-select" value={alert.team} onChange={(event) => updateAlert(alert.id, { team: event.target.value })} aria-label={`Assign ${alert.id} to team`}>{teams.map((team) => <option key={team}>{team}</option>)}</select></td><td className="created-cell">{alert.created}</td><td><select className={`status-select ${alert.status.toLowerCase().replaceAll(' ', '-')}`} value={alert.status} onChange={(event) => updateAlert(alert.id, { status: event.target.value })} aria-label={`Change status of ${alert.id}`}>{['Open', 'In Progress', 'Resolved'].map((value) => <option key={value}>{value}</option>)}</select></td><td><button className="table-more" aria-label={`View ${alert.id}`} onClick={() => setModal({ type: 'details', alert })}>···</button></td></tr>)}
        </tbody></table></div> : <EmptyState title="No alerts match your filters" message="Try a different search, severity, or status." />}
        <div className="table-foot">Saved to this browser <span>{alerts.length} total alerts</span></div>
      </Panel>
      <div className="alert-tip"><span className="tip-icon"><Check size={16} /></span><span><strong>Good response coordination reduces downtime.</strong> Assign each alert to the team best equipped to investigate.</span><button onClick={() => setModal({ type: 'create' })}>Create an alert <ArrowUpRight size={14} /></button></div>

      {modal && <div className="modal-backdrop" onMouseDown={(event) => { if (event.target === event.currentTarget) setModal(null) }}>
        <div className="modal-card" role="dialog" aria-modal="true" aria-labelledby="modal-title">
          <div className="modal-heading"><div><span className="eyebrow">{modal.type === 'create' ? 'NEW ESCALATION' : modal.alert.id}</span><h2 id="modal-title">{modal.type === 'create' ? 'Create an alert' : modal.alert.title}</h2></div><button className="modal-close" aria-label="Close dialog" onClick={() => setModal(null)}><X size={18} /></button></div>
          {modal.type === 'create' ? <form className="alert-form" onSubmit={createAlert}>
            <label>Alert title<input autoFocus required maxLength={100} value={form.title} onChange={(event) => setForm({ ...form, title: event.target.value })} placeholder="What needs attention?" /></label>
            <div className="form-grid"><label>Category<select value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })}>{['Machine downtime', 'Material shortages', 'Quality deviations', 'Workforce shortages', 'Customer demand', 'Maintenance'].map((value) => <option key={value}>{value}</option>)}</select></label><label>Severity<select value={form.severity} onChange={(event) => setForm({ ...form, severity: event.target.value })}>{['Critical', 'High', 'Medium', 'Low'].map((value) => <option key={value}>{value}</option>)}</select></label></div>
            <div className="form-grid"><label>Production line<input value={form.line} onChange={(event) => setForm({ ...form, line: event.target.value })} /></label><label>Assigned team<select value={form.team} onChange={(event) => setForm({ ...form, team: event.target.value })}>{teams.map((value) => <option key={value}>{value}</option>)}</select></label></div>
            <label>Details<textarea rows="3" value={form.detail} onChange={(event) => setForm({ ...form, detail: event.target.value })} placeholder="Add context for the response team..." /></label>
            <div className="modal-actions"><button type="button" className="button button-outline" onClick={() => setModal(null)}>Cancel</button><button type="submit" className="button button-primary"><Plus size={15} /> Create alert</button></div>
          </form> : <div className="alert-details">
            <div className="detail-badges"><SeverityBadge value={modal.alert.severity} /><StatusBadge value={modal.alert.status} /></div>
            <p>{modal.alert.detail || 'No additional details were provided.'}</p>
            <div className="detail-grid"><div><span>CATEGORY</span><strong>{modal.alert.category}</strong></div><div><span>PRODUCTION LINE</span><strong>{modal.alert.line}</strong></div><div><span>ASSIGNED TEAM</span><strong>{modal.alert.team}</strong></div><div><span>CREATED</span><strong>{modal.alert.created}</strong></div></div>
            <div className="modal-actions"><button className="button button-outline" onClick={() => setModal(null)}>Close</button><button className="button button-primary" onClick={() => { updateAlert(modal.alert.id, { status: modal.alert.status === 'Resolved' ? 'Open' : 'Resolved' }); setModal(null) }}>{modal.alert.status === 'Resolved' ? 'Reopen alert' : 'Mark resolved'} <ChevronDown size={15} /></button></div>
          </div>}
        </div>
      </div>}
    </>
  )
}
