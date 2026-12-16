import { useMemo, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { CalendarDays, Check, ChevronRight, Clock3, PackageCheck, ScanSearch, Sparkles, Truck, Users, Wrench } from 'lucide-react'
import { recommendations as items } from '../data/sampleData'
import { EmptyState, PageHeading, Panel, SectionHeading, SeverityBadge } from '../components/Ui'

const iconMap = { wrench: Wrench, truck: Truck, scan: ScanSearch, users: Users, calendar: CalendarDays }

export default function Recommendations() {
  const { query = '' } = useOutletContext()
  const [filter, setFilter] = useState('All priorities')
  const [completed, setCompleted] = useState([])
  const list = useMemo(() => items.filter((item) => (filter === 'All priorities' || item.priority === filter) && `${item.title} ${item.reason} ${item.team}`.toLowerCase().includes(query.toLowerCase())), [filter, query])
  return (
    <>
      <PageHeading eyebrow="ACTIONABLE INSIGHTS" title="AI recommendations" description="Prioritized actions to protect production continuity and improve outcomes." action={<span className="sample-pill"><Sparkles size={14} /> Based on sample risk signals</span>} />
      <div className="recommendation-banner"><div className="recommendation-banner-icon"><Sparkles size={19} /></div><div><strong>5 actions can help protect this week’s production plan</strong><span>Recommendations are linked to the demonstration risk signals shown in Risk Intelligence.</span></div><div className="banner-stats"><strong>{completed.length}<small> / {items.length}</small></strong><span>completed</span></div></div>
      <Panel className="recommendations-panel">
        <SectionHeading title="Recommended actions" subtitle="Review, assign, and track your response" action={<select className="filter-select" value={filter} onChange={(event) => setFilter(event.target.value)} aria-label="Filter recommendations by priority">{['All priorities', 'Urgent', 'High', 'Medium'].map((value) => <option key={value}>{value}</option>)}</select>} />
        {list.length ? <div className="recommendation-list">{list.map((item) => {
          const Icon = iconMap[item.icon] || PackageCheck
          const isComplete = completed.includes(item.title)
          return <article className={`recommendation-card ${isComplete ? 'completed' : ''}`} key={item.title}>
            <div className="recommendation-icon"><Icon size={20} /></div>
            <div className="recommendation-body"><div className="recommendation-top"><SeverityBadge value={item.priority} /><span className="team-label">{item.team} team</span></div><h3>{item.title}</h3><p>{item.reason}</p><div className="benefit-row"><span><span className="benefit-check"><Check size={12} /></span><strong>Expected benefit</strong> {item.benefit}</span></div></div>
            <div className="recommendation-controls"><span className={`priority-mark ${item.priority.toLowerCase()}`}><Clock3 size={14} /> {item.priority}</span><button className={`button ${isComplete ? 'button-complete' : 'button-outline'}`} onClick={() => setCompleted((prev) => isComplete ? prev.filter((title) => title !== item.title) : [...prev, item.title])}>{isComplete ? <><Check size={15} /> Done</> : <>Mark done <ChevronRight size={15} /></>}</button></div>
          </article>
        })}</div> : <EmptyState title="No recommendations match" message="Try a different priority or search term." />}
      </Panel>
      <div className="recommendation-footnote"><Sparkles size={14} /> Recommendations are illustrative and based on static demo data. They are not produced by a live AI model.</div>
    </>
  )
}
