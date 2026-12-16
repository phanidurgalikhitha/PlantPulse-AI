import { useOutletContext } from 'react-router-dom'
import { Activity, AlertTriangle, Cpu, Gauge, Thermometer, Vibrate, Wrench } from 'lucide-react'
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { downtimeTrend, lines } from '../data/sampleData'
import { PageHeading, Panel, SectionHeading, StatusBadge } from '../components/Ui'

const trend = downtimeTrend.map((point, index) => ({ ...point, vibration: [2.4, 2.8, 3.1, 2.6, 4.7, 3.8, 2.9][index], temperature: [66, 69, 71, 68, 78, 74, 70][index] }))

export default function Monitoring() {
  const { query = '' } = useOutletContext()
  const visibleLines = lines.filter((line) => `${line.id} ${line.name} ${line.product} ${line.status}`.toLowerCase().includes(query.toLowerCase()))
  const operational = lines.filter((line) => line.status === 'Operational').length
  return (
    <>
      <PageHeading eyebrow="LIVE OPERATIONS" title="Production monitoring" description="A real-time view of line performance and machine health." action={<button className="button button-outline"><span className="pulse-dot" /> Live monitoring</button>} />
      <div className="monitor-summary">
        <div><span className="mini-icon green"><Activity size={16} /></span><span>Operational</span><strong>{operational}<small> / {lines.length} lines</small></strong></div>
        <div><span className="mini-icon orange"><AlertTriangle size={16} /></span><span>Needs attention</span><strong>2<small> lines</small></strong></div>
        <div><span className="mini-icon blue"><Gauge size={16} /></span><span>Average efficiency</span><strong>87.4<small>%</small></strong></div>
        <div><span className="mini-icon purple"><Cpu size={16} /></span><span>Connected sensors</span><strong>48<small> / 50</small></strong></div>
      </div>
      <Panel className="lines-panel">
        <SectionHeading title="Production lines" subtitle="Machine status and current shift performance" action={<span className="chart-period">Current shift <span>⌄</span></span>} />
        <div className="table-scroll"><table className="data-table lines-table"><thead><tr><th>LINE / PRODUCT</th><th>STATUS</th><th>OUTPUT</th><th>SHIFT TARGET</th><th>DOWNTIME</th><th>TEMPERATURE</th><th>VIBRATION</th></tr></thead><tbody>
          {visibleLines.map((line) => <tr key={line.id}><td><div className="line-title">{line.name}</div><span className="table-subtext">{line.id} <b>·</b> {line.product}</span></td><td><StatusBadge value={line.status} /></td><td><strong>{line.output.toLocaleString()}</strong><span className="table-subtext"> units</span></td><td><div className="target-cell"><strong>{line.target.toLocaleString()}</strong><div className="progress-track"><span style={{ width: `${line.efficiency}%`, background: line.efficiency < 70 ? '#f07865' : line.efficiency < 85 ? '#f5ad4e' : '#2db88b' }} /></div></div></td><td>{line.downtime}</td><td><span className={line.temperature !== '—' && parseInt(line.temperature) > 85 ? 'metric-warning' : ''}><Thermometer size={14} /> {line.temperature}</span></td><td><span className={line.vibration !== '—' && parseFloat(line.vibration) > 5 ? 'metric-warning' : ''}><Vibrate size={14} /> {line.vibration}</span></td></tr>)}
          {!visibleLines.length && <tr><td colSpan="7"><div className="empty-state"><strong>No production lines found</strong><span>Try adjusting your search.</span></div></td></tr>}
        </tbody></table></div>
        <div className="table-foot">Showing {visibleLines.length} of {lines.length} production lines <span>Shift 1 · 06:00 – 14:00</span></div>
      </Panel>
      <div className="dashboard-grid monitor-charts">
        <Panel className="chart-panel"><SectionHeading title="Machine health signals" subtitle="Average sensor readings across all lines" /><div className="chart-legend"><span><i className="legend-dot actual" />Vibration (mm/s)</span><span><i className="legend-dot temp" />Temperature (°C)</span></div><div className="chart-box"><ResponsiveContainer width="100%" height="100%"><AreaChart data={trend} margin={{ top: 8, right: 6, left: -16, bottom: 0 }}><CartesianGrid stroke="#edf1f5" vertical={false} /><XAxis dataKey="day" axisLine={false} tickLine={false} tick={{ fill: '#93a0ae', fontSize: 11 }} /><YAxis axisLine={false} tickLine={false} tick={{ fill: '#93a0ae', fontSize: 11 }} /><Tooltip /><Area dataKey="temperature" name="Temperature" type="monotone" stroke="#f3a34d" fill="#f3a34d" fillOpacity={0.08} strokeWidth={2} /><Area dataKey="vibration" name="Vibration" type="monotone" stroke="#438ff0" fill="#438ff0" fillOpacity={0.08} strokeWidth={2} /></AreaChart></ResponsiveContainer></div></Panel>
        <Panel className="machine-note"><div className="note-icon"><Wrench size={18} /></div><div className="eyebrow">MACHINE HEALTH NOTE</div><h3>LN-04 needs a closer look</h3><p>Casting & finishing has elevated temperature and vibration readings. Schedule an inspection to prevent further production loss.</p><div className="note-meta"><span className="mini-icon orange"><AlertTriangle size={15} /></span><span>Critical line status</span><strong>96°C <small>peak temperature</small></strong></div></Panel>
      </div>
      <p className="data-disclaimer">Demonstration data · Sensor values are illustrative and not connected to live equipment.</p>
    </>
  )
}
