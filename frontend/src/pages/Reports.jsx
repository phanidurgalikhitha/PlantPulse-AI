import { useMemo, useState } from 'react'
import { Bar, BarChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { ArrowDownToLine, BarChart3, CircleCheck, Clock3, FileText, ShieldAlert, Sparkles, TrendingUp } from 'lucide-react'
import { productionReport, riskDistribution } from '../data/sampleData'
import { PageHeading, Panel, SectionHeading, StatCard } from '../components/Ui'

const quality = [{ month: 'Jul', pass: 97.4 }, { month: 'Aug', pass: 98.1 }, { month: 'Sep', pass: 97.2 }, { month: 'Oct', pass: 98.5 }, { month: 'Nov', pass: 97.9 }, { month: 'Dec', pass: 98.2 }]
const tooltipStyle = { contentStyle: { borderRadius: 12, border: '1px solid #e8edf3', boxShadow: '0 8px 24px #172a3a12', fontSize: 12 } }

export default function Reports() {
  const [exported, setExported] = useState(false)
  const [period, setPeriod] = useState('Last 6 months')
  const outputSum = useMemo(() => Math.round(productionReport.reduce((sum, item) => sum + item.output, 0) / productionReport.length), [])
  const exportReport = () => {
    const rows = [['Month', 'Production attainment (%)', 'Target (%)', 'Quality pass rate (%)'], ...productionReport.map((item, index) => [item.month, item.output, item.target, quality[index].pass])]
    const csv = rows.map((row) => row.map((field) => `"${String(field).replaceAll('"', '""')}"`).join(',')).join('\r\n')
    const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }))
    const link = document.createElement('a')
    link.href = url
    link.download = 'plantpulse-performance-report.csv'
    link.click()
    URL.revokeObjectURL(url)
    setExported(true)
    window.setTimeout(() => setExported(false), 2500)
  }
  return (
    <>
      <PageHeading eyebrow="PLANT PERFORMANCE" title="Reports & analytics" description="A clear view of operational performance and business impact." action={<button className="button button-primary" onClick={exportReport}><ArrowDownToLine size={16} /> {exported ? 'Report exported' : 'Export report'}</button>} />
      <div className="report-toolbar"><div><span className="report-period-icon"><FileText size={16} /></span><div><strong>Plant performance overview</strong><small>Northstar Plant · Demonstration data</small></div></div><select value={period} onChange={(event) => setPeriod(event.target.value)} aria-label="Select report period">{['Last 6 months', 'Last 30 days', 'This quarter'].map((item) => <option key={item}>{item}</option>)}</select></div>
      <div className="stats-grid reports-stats">
        <StatCard icon={TrendingUp} label="Avg. production attainment" value={`${outputSum}%`} change="+3.2%" note="vs. previous period" tone="blue" />
        <StatCard icon={Clock3} label="Unplanned downtime" value="15.9 hrs" change="-12.4%" note="vs. previous period" tone="orange" />
        <StatCard icon={CircleCheck} label="Quality pass rate" value="98.2%" change="+0.8%" note="vs. previous period" tone="green" />
        <StatCard icon={ShieldAlert} label="Disruption risk events" value="12" change="-2" note="vs. previous period" tone="purple" />
      </div>
      <div className="dashboard-grid reports-chart-grid">
        <Panel className="chart-panel"><SectionHeading title="Production performance" subtitle="Monthly attainment against target" action={<span className="report-mini-trend"><TrendingUp size={14} /> +3.2%</span>} /><div className="chart-legend"><span><i className="legend-dot actual" />Actual</span><span><i className="legend-dot target" />Target</span></div><div className="chart-box"><ResponsiveContainer width="100%" height="100%"><BarChart data={productionReport} margin={{ top: 8, right: 4, left: -18, bottom: 0 }}><CartesianGrid stroke="#edf1f5" vertical={false} /><XAxis dataKey="month" axisLine={false} tickLine={false} tick={{ fill: '#93a0ae', fontSize: 11 }} dy={8} /><YAxis domain={[60, 100]} axisLine={false} tickLine={false} tick={{ fill: '#93a0ae', fontSize: 11 }} /><Tooltip {...tooltipStyle} formatter={(value) => [`${value}%`]} /><Bar dataKey="output" name="Actual" fill="#3989ec" radius={[4, 4, 0, 0]} barSize={24} /><Bar dataKey="target" name="Target" fill="#dbe6f2" radius={[4, 4, 0, 0]} barSize={24} /></BarChart></ResponsiveContainer></div></Panel>
        <Panel className="chart-panel"><SectionHeading title="Quality analysis" subtitle="First-pass quality rate by month" /><div className="quality-score"><strong>98.2<span>%</span></strong><span><CircleCheck size={15} /> Within target</span></div><div className="chart-box short"><ResponsiveContainer width="100%" height="100%"><BarChart data={quality} margin={{ top: 4, right: 0, left: -20, bottom: 0 }}><CartesianGrid stroke="#edf1f5" vertical={false} /><XAxis dataKey="month" axisLine={false} tickLine={false} tick={{ fill: '#93a0ae', fontSize: 10 }} /><YAxis domain={[94, 100]} axisLine={false} tickLine={false} tick={{ fill: '#93a0ae', fontSize: 10 }} /><Tooltip {...tooltipStyle} formatter={(value) => [`${value}%`]} /><Bar dataKey="pass" name="Pass rate" fill="#27b98a" radius={[4, 4, 0, 0]} barSize={22} /></BarChart></ResponsiveContainer></div></Panel>
      </div>
      <div className="dashboard-grid reports-bottom-grid">
        <Panel className="report-impact"><SectionHeading title="Business impact summary" subtitle="Estimated operational exposure this period" /><div className="impact-summary-row"><span className="impact-summary-icon orange"><Clock3 size={17} /></span><div><strong>15.9 hours</strong><small>Unplanned downtime across all lines</small></div><span className="impact-trend positive">↓ 12.4%</span></div><div className="impact-summary-row"><span className="impact-summary-icon red"><ShieldAlert size={17} /></span><div><strong>12 risk events</strong><small>4 events required escalation</small></div><span className="impact-trend positive">↓ 2 events</span></div><div className="impact-summary-row"><span className="impact-summary-icon green"><CircleCheck size={17} /></span><div><strong>98.2% quality pass</strong><small>Above the 97.5% plant target</small></div><span className="impact-trend positive">↑ 0.8%</span></div></Panel>
        <Panel className="report-risk-panel"><SectionHeading title="Risk history" subtitle="Share of recorded signals" /><div className="report-risk-chart"><ResponsiveContainer width="100%" height="100%"><PieChart><Pie data={riskDistribution} dataKey="value" nameKey="name" innerRadius={45} outerRadius={65} paddingAngle={3} stroke="none">{riskDistribution.map((item) => <Cell key={item.name} fill={item.color} />)}</Pie><Tooltip {...tooltipStyle} formatter={(value) => [`${value}%`]} /></PieChart></ResponsiveContainer><div className="report-risk-legend">{riskDistribution.slice(0, 4).map((item) => <span key={item.name}><i style={{ background: item.color }} />{item.name}<b>{item.value}%</b></span>)}</div></div></Panel>
      </div>
      <div className="report-disclaimer"><Sparkles size={14} /> This report uses illustrative demonstration data. Exported CSV reflects only the sample metrics displayed here.</div>
    </>
  )
}
