import { useMemo, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { AlertTriangle, ArrowRight, LoaderCircle, ShieldAlert, Sparkles } from 'lucide-react'
import { Cell, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts'
import { lines, risks } from '../data/sampleData'
import { EmptyState, PageHeading, Panel, SectionHeading, SeverityBadge } from '../components/Ui'
import { runAiAnalysis } from '../services/api'

const scoreColor = (score) => score >= 75 ? '#ef7868' : score >= 50 ? '#f3aa4d' : '#31b88b'

const dueDaysLabel = (days) => {
  if (!Number.isInteger(days)) return 'Not available'
  if (days < 0) return `Overdue by ${Math.abs(days)} day${days === -1 ? '' : 's'}`
  if (days === 0) return 'Due today'
  return `${days} day${days === 1 ? '' : 's'} remaining`
}

const numericReading = (value) => {
  const reading = Number.parseFloat(value)
  return Number.isFinite(reading) ? reading : undefined
}

const demoAnalysisPayload = {
  machines: lines.map((line, index) => {
    const reading = {
      machine_id: `MC-${101 + index}`,
      production_line: `${line.name} · ${line.id}`,
      status: line.status,
    }
    const temperature = numericReading(line.temperature)
    const vibration = numericReading(line.vibration)
    const downtime = numericReading(line.downtime)
    if (temperature !== undefined) reading.temperature_c = temperature
    if (vibration !== undefined) reading.vibration_mm_s = vibration
    if (downtime !== undefined) reading.downtime_hours = downtime
    return reading
  }),
}

const analysisErrorMessage = (error) => {
  const detail = error.response?.data?.detail
  if (typeof detail === 'string') return detail
  if (Array.isArray(detail)) {
    const messages = detail.map((item) => item?.msg).filter(Boolean)
    if (messages.length) return messages.join(' ')
  }
  return error.message || 'The AI service could not complete the analysis.'
}

const renderAiRiskCard = (risk) => (
  <article className="ai-risk-card" key={risk.risk_id}>
    <div className="risk-score"><strong style={{ color: scoreColor(risk.score) }}>{risk.score}</strong><span>RISK SCORE</span><div className="risk-score-track"><i style={{ width: `${risk.score}%`, background: scoreColor(risk.score) }} /></div></div>
    <div className="ai-risk-card-main">
      <div className="risk-card-top"><span className="risk-id">{risk.risk_id}</span><span className="risk-category">{risk.category}</span><SeverityBadge value={risk.level} /></div>
      <h3>{risk.title}</h3>
      <span className="risk-line">Affected line: {risk.affected_line}</span>
      {risk.demand_details && <div className="ai-demand-facts">
        <div><span>Urgent orders</span><strong>{risk.demand_details.urgent_orders}</strong></div>
        <div><span>Urgent units</span><strong>{risk.demand_details.urgent_units}</strong></div>
        <div><span>Nearest urgent due</span><strong>{dueDaysLabel(risk.demand_details.nearest_due_days)}</strong></div>
        <div><span>Available capacity</span><strong>{Number.isInteger(risk.demand_details.available_capacity_units) ? risk.demand_details.available_capacity_units : 'Unknown · not stored'}</strong></div>
      </div>}
      <div className="ai-risk-details">
        <div><strong>Contributing factors</strong><ul>{risk.contributing_factors.map((factor, index) => <li key={`${risk.risk_id}-factor-${index}`}>{factor}</li>)}</ul></div>
        <div className="action-callout"><span>BUSINESS IMPACT</span><p>{risk.business_impact}</p><strong>Recommendations</strong>
          {risk.recommendations.length ? <ul>{risk.recommendations.map((recommendation, index) => <li key={`${risk.risk_id}-recommendation-${index}`}><b>{recommendation.title}</b><span>{recommendation.reason}</span><small>{recommendation.priority} priority · {recommendation.responsible_team}</small></li>)}</ul> : <small>No recommendations returned for this risk.</small>}
        </div>
      </div>
    </div>
  </article>
)

export default function RiskIntelligence() {
  const { query = '' } = useOutletContext()
  const [category, setCategory] = useState('All categories')
  const [severity, setSeverity] = useState('All severities')
  const [selected, setSelected] = useState(null)
  const [analysis, setAnalysis] = useState(null)
  const [analysisState, setAnalysisState] = useState('idle')
  const [analysisError, setAnalysisError] = useState('')
  const liveRisks = analysis?.risks ?? []
  const machineRisks = liveRisks.filter((risk) => risk.category === 'Machine downtime')
  const qualityRisks = liveRisks.filter((risk) => risk.category === 'Quality deviations')
  const materialRisks = liveRisks.filter((risk) => risk.category === 'Material shortages')
  const workforceRisks = liveRisks.filter((risk) => risk.category === 'Workforce shortages')
  const demandRisks = liveRisks.filter((risk) => risk.category === 'Changing customer demand')
  const submittedSources = [
    machineRisks.length && 'demo machine readings',
    qualityRisks.length && 'database quality records',
    materialRisks.length && 'database material records',
    workforceRisks.length && 'database workforce records',
    demandRisks.length && 'database customer orders',
  ].filter(Boolean)
  const categories = ['All categories', ...new Set(risks.map((risk) => risk.category))]
  const filtered = useMemo(() => risks.filter((risk) =>
    (category === 'All categories' || risk.category === category) &&
    (severity === 'All severities' || risk.severity === severity) &&
    `${risk.title} ${risk.category} ${risk.line} ${risk.team}`.toLowerCase().includes(query.toLowerCase()),
  ), [category, severity, query])
  const runAnalysis = async () => {
    setAnalysisState('loading')
    setAnalysisError('')
    try {
      const result = await runAiAnalysis(demoAnalysisPayload)
      if (!result || !Array.isArray(result.risks)) {
        throw new Error('The AI service returned an unexpected response.')
      }
      setAnalysis(result)
      setAnalysisState(result.risks.length ? 'success' : 'empty')
    } catch (error) {
      setAnalysis(null)
      setAnalysisError(analysisErrorMessage(error))
      setAnalysisState('error')
    }
  }
  const critical = risks.filter((risk) => risk.severity === 'Critical').length
  const average = Math.round(risks.reduce((total, risk) => total + risk.score, 0) / risks.length)
  return (
    <>
      <PageHeading eyebrow="PULSE AI · RISK MODEL" title="Risk intelligence" description="Early signals across your production network, ranked by potential impact." action={<button className="button button-primary" onClick={runAnalysis} disabled={analysisState === 'loading'} aria-busy={analysisState === 'loading'}>{analysisState === 'loading' ? <LoaderCircle className="analysis-spinner" size={16} /> : <Sparkles size={16} />}{analysisState === 'loading' ? 'Analyzing live risk data…' : 'Run AI analysis'}</button>} />
      <Panel className="ai-analysis-panel">
        <SectionHeading title="Live AI machine, quality, material, workforce + demand analysis" subtitle="Analyzes five demo machines and available quality, material, workforce, and customer-order records. Available production capacity is not stored, so capacity-based demand scoring is unavailable. Other categories remain sample signals." />
        {analysisState === 'idle' && <div className="ai-analysis-state" role="status">Run an analysis to send demo machine readings and available database records to the AI service.</div>}
        {analysisState === 'loading' && <div className="ai-analysis-state" role="status" aria-live="polite"><LoaderCircle className="analysis-spinner" size={16} /> Sending machine readings and loading database quality, material, workforce, and order records…</div>}
        {analysisState === 'error' && <div className="ai-analysis-state ai-analysis-error" role="alert"><strong>Analysis failed</strong><span>{analysisError}</span></div>}
        {analysisState === 'empty' && <div className="ai-analysis-state"><EmptyState title="No live risks returned" message="The AI service completed the analysis but returned no live category risks." /></div>}
        {analysisState === 'success' && <div className="ai-analysis-results">
          <div className="ai-analysis-meta">
            <strong>{analysis.input_source === 'submitted'
              ? `Live AI results · ${submittedSources.length ? submittedSources.join(' + ') : 'no submitted source categories returned'}`
              : 'AI service demo-data response'}</strong>
            {analysis.scoring_method && <span>{analysis.scoring_method}</span>}
            {analysis.model_notice && <p>{analysis.model_notice}</p>}
          </div>
          <section aria-labelledby="live-machine-results-heading">
            <h3 className="ai-risk-section-heading" id="live-machine-results-heading">Machine downtime · Live AI results</h3>
            {machineRisks.length
              ? <div className="ai-risk-list">{machineRisks.map(renderAiRiskCard)}</div>
              : <div className="ai-analysis-state">No machine risk was returned for this run.</div>}
          </section>
          <section aria-labelledby="live-quality-results-heading">
            <h3 className="ai-risk-section-heading" id="live-quality-results-heading">Quality deviations · Live AI results</h3>
            {qualityRisks.length
              ? <div className="ai-risk-list">{qualityRisks.map(renderAiRiskCard)}</div>
              : <div className="ai-analysis-state">No quality result was returned. Check that the database has quality records with a pass rate, rejected-unit count, and production line.</div>}
          </section>
          <section aria-labelledby="live-material-results-heading">
            <h3 className="ai-risk-section-heading" id="live-material-results-heading">Material shortages · Live AI results</h3>
            <p className="ai-risk-source-note">Material records are not linked to production lines and do not contain delivery-delay data. The AI service labels unassigned materials “Plant-wide”; scores use the available stock, reorder level, and lead time only.</p>
            {materialRisks.length
              ? <div className="ai-risk-list">{materialRisks.map(renderAiRiskCard)}</div>
              : <div className="ai-analysis-state">No material result was returned. Check that records have a material name, non-negative quantity and reorder level, and a valid lead time.</div>}
          </section>
          <section aria-labelledby="live-workforce-results-heading">
            <h3 className="ai-risk-section-heading" id="live-workforce-results-heading">Workforce shortages · Live AI results</h3>
            <p className="ai-risk-source-note">Workforce records provide required operators, available operators, and an assigned production line. Absences and shift details are not stored and are not inferred.</p>
            {workforceRisks.length
              ? <div className="ai-risk-list">{workforceRisks.map(renderAiRiskCard)}</div>
              : <div className="ai-analysis-state">No workforce result was returned. Check that records have valid required and available operator counts and a production-line assignment.</div>}
          </section>
          <section aria-labelledby="live-demand-results-heading">
            <h3 className="ai-risk-section-heading" id="live-demand-results-heading">Changing customer demand · Live AI results</h3>
            <p className="ai-risk-source-note">Only active urgent orders are included and grouped by their assigned production line. Capacity is unknown because the database does not store available production capacity; no capacity-shortfall score is applied. Overdue orders are shown as days overdue.</p>
            {demandRisks.length
              ? <div className="ai-risk-list">{demandRisks.map(renderAiRiskCard)}</div>
              : <div className="ai-analysis-state">No demand result was returned. Check active urgent orders for valid quantities and a production-line assignment.</div>}
          </section>
        </div>}
      </Panel>
      <div className="risk-summary-grid">
        <Panel className="risk-score-panel"><div className="risk-gauge"><ResponsiveContainer width="100%" height="100%"><PieChart><Pie data={[{ value: average }, { value: 100 - average }]} dataKey="value" startAngle={180} endAngle={0} innerRadius={56} outerRadius={72} paddingAngle={0} stroke="none"><Cell fill="#f3aa4d" /><Cell fill="#edf1f5" /></Pie><Tooltip formatter={(value) => [`${value}`, 'Risk score']} /></PieChart></ResponsiveContainer><div className="gauge-label"><strong>{average}</strong><span>AVG SCORE</span></div></div><div className="gauge-copy"><span className="eyebrow">SAMPLE SIGNALS</span><h2>Demonstration risk mix</h2><p>Average score across {risks.length} static demonstration signals.</p><span className="signal-note"><i /> Not a live AI aggregate</span></div></Panel>
        <Panel className="risk-metric"><span className="mini-icon red"><ShieldAlert size={17} /></span><span>Critical sample signals</span><strong>{critical.toString().padStart(2, '0')}</strong><small>From static demonstration data</small></Panel>
        <Panel className="risk-metric"><span className="mini-icon blue"><AlertTriangle size={17} /></span><span>Sample lines represented</span><strong>{new Set(risks.map((risk) => risk.line)).size.toString().padStart(2, '0')}</strong><small>Across static risk examples</small></Panel>
      </div>
      <Panel className="risk-list-panel">
        <SectionHeading title="Sample disruption signals" subtitle={`${filtered.length} sample signals matching your current view`} action={<div className="filter-row"><select value={category} onChange={(event) => setCategory(event.target.value)} aria-label="Filter by risk category">{categories.map((item) => <option key={item}>{item}</option>)}</select><select value={severity} onChange={(event) => setSeverity(event.target.value)} aria-label="Filter by severity">{['All severities', 'Critical', 'High', 'Medium', 'Low'].map((item) => <option key={item}>{item}</option>)}</select></div>} />
        {filtered.length ? <div className="risk-list">{filtered.map((risk) => <article className={`risk-card ${selected === risk.id ? 'expanded' : ''}`} key={risk.id}>
          <div className="risk-score"><strong style={{ color: scoreColor(risk.score) }}>{risk.score}</strong><span>RISK SCORE</span><div className="risk-score-track"><i style={{ width: `${risk.score}%`, background: scoreColor(risk.score) }} /></div></div>
          <div className="risk-card-main"><div className="risk-card-top"><span className="risk-id">{risk.id}</span><span className="risk-category">{risk.category}</span><SeverityBadge value={risk.severity} /></div><h3>{risk.title}</h3><span className="risk-line">{risk.line}</span><div className="risk-impact"><span>POTENTIAL IMPACT</span><strong>{risk.impact}</strong></div>
            {selected === risk.id && <div className="risk-expanded-content"><div><strong>Contributing factors</strong><ul>{risk.factors.map((factor) => <li key={factor}>{factor}</li>)}</ul></div><div className="action-callout"><span>RECOMMENDED ACTION</span><p>{risk.action}</p><small>Responsible team: <b>{risk.team}</b></small></div></div>}
          </div>
          <button className="risk-expand" onClick={() => setSelected(selected === risk.id ? null : risk.id)}>{selected === risk.id ? 'Close details' : 'View analysis'} <ArrowRight size={14} /></button>
        </article>)}</div> : <EmptyState title="No risk signals match" message="Try a different category, severity, or search term." />}
      </Panel>
      <div className="risk-disclaimer"><Sparkles size={15} /> <span>The live analysis uses demo machine readings and available quality, material, workforce, and customer-order records. Available production capacity is not stored; demand risks therefore do not include capacity-shortfall scoring. Material delivery delays and material-to-line links, workforce absences, and shifts are also unavailable. The five category signals below remain static demonstration data, not live AI results.</span></div>
    </>
  )
}
