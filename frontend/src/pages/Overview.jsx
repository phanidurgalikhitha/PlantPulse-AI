import { useEffect, useState } from 'react'
import { useNavigate, useOutletContext } from 'react-router-dom'
import { Activity, AlertTriangle, ArrowUpRight, Boxes, CircleCheck, Factory, Gauge, PackageCheck, Sparkles, Truck, Wrench } from 'lucide-react'
import { Area, AreaChart, Bar, BarChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { downtimeTrend, outputTrend, riskDistribution, risks } from '../data/sampleData'
import { PageHeading, Panel, SectionHeading, SeverityBadge, StatCard, TextLink } from '../components/Ui'
import { fetchOverview } from '../services/api'

const chartTooltip = { contentStyle: { borderRadius: 12, border: '1px solid #e8edf3', boxShadow: '0 8px 24px #172a3a12', fontSize: 12 }, itemStyle: { color: '#334155' } }
const demoDashboard = {
  productionEfficiency: 87.4,
  activeRiskCount: 5,
  operationalMachines: 18,
  totalMachines: 20,
  materialAvailability: 92.8,
  qualityPassRate: 98.2,
  onTimeDelivery: 94.6,
}

export default function Overview() {
  const navigate = useNavigate()
  const { query = '' } = useOutletContext()
  const [dashboard, setDashboard] = useState(null)
  const [dashboardLoading, setDashboardLoading] = useState(true)
  const [dashboardError, setDashboardError] = useState('')
  const [retryCount, setRetryCount] = useState(0)
  const today = new Intl.DateTimeFormat('en-US', { weekday: 'long', month: 'long', day: 'numeric', year: 'numeric' }).format(new Date()).toUpperCase()
  const visibleRisks = risks.filter((risk) => `${risk.title} ${risk.category} ${risk.line}`.toLowerCase().includes(query.toLowerCase())).slice(0, 3)

  useEffect(() => {
    let active = true
    setDashboardLoading(true)
    setDashboardError('')
    fetchOverview()
      .then((data) => {
        if (active) setDashboard(data)
      })
      .catch((error) => {
        if (!active) return
        setDashboard(null)
        setDashboardError(error.message || 'Unable to reach the backend.')
      })
      .finally(() => {
        if (active) setDashboardLoading(false)
      })
    return () => { active = false }
  }, [retryCount])

  const metrics = dashboard || demoDashboard
  const formatMetric = (value, formatter) => dashboardLoading ? '—' : formatter(value)
  const metricChange = (demoChange) => dashboardLoading || dashboard ? undefined : demoChange
  const metricNote = (demoNote) => dashboardLoading ? 'Waiting for API' : dashboard ? 'Current backend value' : demoNote
  return (
    <>
      <PageHeading eyebrow={today} title="Good morning, Alex" description="Here’s your plant’s operational pulse for today." action={<button className="button button-outline" onClick={() => navigate('/reports')}><Activity size={16} /> View reports</button>} />
      <div className={`dashboard-connection ${dashboardError ? 'error' : dashboardLoading ? 'loading' : 'connected'}`} role={dashboardError ? 'alert' : 'status'}>
        <span className="connection-indicator" />
        <span>{dashboardLoading ? 'Loading dashboard metrics…' : dashboardError ? `Backend unavailable — showing demo KPI values. ${dashboardError}` : 'Dashboard metrics connected to the Spring Boot backend.'}</span>
        {dashboardError && <button onClick={() => setRetryCount((count) => count + 1)}>Retry</button>}
      </div>
      <div className="overview-banner">
        <div className="banner-icon"><Sparkles size={18} /></div>
        <div className="banner-copy"><strong>Plant health is steady, with 2 areas that need your attention.</strong><span>Pulse AI is tracking 5 production lines and has identified 1 critical risk.</span></div>
        <button onClick={() => navigate('/risks')}>Review risk signals <ArrowUpRight size={15} /></button>
      </div>
      <div className="stats-grid">
        <StatCard icon={Gauge} label="Production efficiency" value={formatMetric(metrics.productionEfficiency, (value) => `${value.toFixed(1)}%`)} change={metricChange('+2.4%')} note={metricNote('vs. last week')} tone="blue" />
        <StatCard icon={AlertTriangle} label="Active risks" value={formatMetric(metrics.activeRiskCount, (value) => String(value).padStart(2, '0'))} change={metricChange('-1')} note={metricNote('vs. yesterday')} tone="orange" />
        <StatCard icon={Factory} label="Machines operational" value={formatMetric(metrics.operationalMachines, (value) => `${value}/${metrics.totalMachines}`)} change={metricChange('+1')} note={dashboardLoading ? 'Waiting for API' : 'across all lines'} tone="green" />
        <StatCard icon={Boxes} label="Material availability" value={formatMetric(metrics.materialAvailability, (value) => `${value.toFixed(1)}%`)} change={metricChange('-1.2%')} note={metricNote('vs. last week')} tone="purple" />
        <StatCard icon={CircleCheck} label="Quality pass rate" value={formatMetric(metrics.qualityPassRate, (value) => `${value.toFixed(1)}%`)} change={metricChange('+0.6%')} note={metricNote('vs. last week')} tone="cyan" />
        <StatCard icon={Truck} label="On-time delivery" value={formatMetric(metrics.onTimeDelivery, (value) => `${value.toFixed(1)}%`)} change={metricChange('+1.8%')} note={metricNote('this month')} tone="blue" />
      </div>

      <div className="dashboard-grid">
        <Panel className="chart-panel output-panel">
          <SectionHeading title="Production output" subtitle="Units produced vs. daily target" action={<span className="chart-period">This week <span>⌄</span></span>} />
          <div className="chart-legend"><span><i className="legend-dot actual" />Actual output</span><span><i className="legend-dot target" />Target</span><strong>24,180 <small>units</small></strong></div>
          <div className="chart-box"><ResponsiveContainer width="100%" height="100%"><AreaChart data={outputTrend} margin={{ top: 8, right: 4, left: -18, bottom: 0 }}><defs><linearGradient id="outputFill" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stopColor="#2787ed" stopOpacity={0.17} /><stop offset="100%" stopColor="#2787ed" stopOpacity={0} /></linearGradient></defs><CartesianGrid stroke="#edf1f5" vertical={false} /><XAxis dataKey="day" axisLine={false} tickLine={false} tick={{ fill: '#93a0ae', fontSize: 11 }} dy={10} /><YAxis axisLine={false} tickLine={false} tick={{ fill: '#93a0ae', fontSize: 11 }} tickFormatter={(value) => `${value / 1000}k`} /><Tooltip {...chartTooltip} /><Area type="monotone" dataKey="target" name="Target" stroke="#c5d0dc" strokeDasharray="4 5" strokeWidth={2} fill="none" /><Area type="monotone" dataKey="actual" name="Actual" stroke="#3188ed" strokeWidth={2.5} fill="url(#outputFill)" activeDot={{ r: 5, strokeWidth: 0 }} /></AreaChart></ResponsiveContainer></div>
        </Panel>
        <Panel className="chart-panel downtime-panel">
          <SectionHeading title="Machine downtime" subtitle="Unplanned downtime · hours" action={<button className="icon-action" aria-label="More downtime options">···</button>} />
          <div className="downtime-summary"><strong>16.9 <small>hrs</small></strong><span className="change negative"><ArrowUpRight size={14} /> 8.2%</span><small>vs. last week</small></div>
          <div className="chart-box short"><ResponsiveContainer width="100%" height="100%"><BarChart data={downtimeTrend} margin={{ top: 4, right: 0, left: -22, bottom: 0 }}><CartesianGrid stroke="#edf1f5" vertical={false} /><XAxis dataKey="day" axisLine={false} tickLine={false} tick={{ fill: '#93a0ae', fontSize: 10 }} dy={7} /><YAxis axisLine={false} tickLine={false} tick={{ fill: '#93a0ae', fontSize: 10 }} /><Tooltip {...chartTooltip} /><Bar dataKey="hours" name="Downtime" fill="#f3a34d" radius={[4, 4, 0, 0]} barSize={20} /></BarChart></ResponsiveContainer></div>
        </Panel>
      </div>

      <div className="dashboard-grid second-row">
        <Panel className="risk-insights-panel">
          <SectionHeading title="AI early warning insights" subtitle="Signals that may impact your operations" action={<TextLink onClick={() => navigate('/risks')}>All insights</TextLink>} />
          <div className="insight-list">
            {visibleRisks.length ? visibleRisks.map((risk) => <div className="insight-row" key={risk.id}>
              <div className={`insight-icon ${risk.severity.toLowerCase()}`}>{risk.category.includes('Machine') ? <Wrench size={17} /> : risk.category.includes('Material') ? <Boxes size={17} /> : <PackageCheck size={17} />}</div>
              <div className="insight-main"><strong>{risk.title}</strong><span>{risk.category} <b>·</b> {risk.line.split(' · ')[1]}</span></div>
              <div className="insight-impact"><span>RISK SCORE</span><strong>{risk.score}<small>/100</small></strong></div>
              <SeverityBadge value={risk.severity} />
              <div className="impact-copy">{risk.impact}</div>
            </div>) : <div className="empty-state"><strong>No matching insights</strong><span>Try a different search.</span></div>}
          </div>
          <div className="insights-foot"><span><span className="pulse-dot" /> Last analysis 4 min ago</span><span>Sample insights · Not live AI predictions</span></div>
        </Panel>
        <Panel className="distribution-panel">
          <SectionHeading title="Risk distribution" subtitle="Active risks by category" />
          <div className="distribution-chart"><ResponsiveContainer width="100%" height="100%"><PieChart><Pie data={riskDistribution} dataKey="value" nameKey="name" innerRadius={54} outerRadius={76} paddingAngle={4} stroke="none">{riskDistribution.map((entry) => <Cell key={entry.name} fill={entry.color} />)}</Pie><Tooltip {...chartTooltip} formatter={(value) => [`${value}%`, 'Share']} /></PieChart></ResponsiveContainer><div className="donut-label"><strong>05</strong><span>active risks</span></div></div>
          <div className="distribution-legend">{riskDistribution.map((item) => <div key={item.name}><span><i style={{ background: item.color }} />{item.name}</span><strong>{item.value}%</strong></div>)}</div>
        </Panel>
      </div>
      <div className="overview-footnote"><span><span className="pulse-dot" /> All systems operational</span><span>Last synced 2 minutes ago <span className="foot-sep">·</span> <button onClick={() => navigate('/monitoring')}>View production floor <ArrowUpRight size={13} /></button></span></div>
    </>
  )
}
