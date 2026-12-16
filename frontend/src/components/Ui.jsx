import { ArrowDownRight, ArrowUpRight, ChevronRight } from 'lucide-react'

export function PageHeading({ eyebrow, title, description, action }) {
  return (
    <div className="page-heading">
      <div>
        {eyebrow && <div className="eyebrow">{eyebrow}</div>}
        <h1>{title}</h1>
        {description && <p>{description}</p>}
      </div>
      {action && <div className="heading-action">{action}</div>}
    </div>
  )
}

export function SectionHeading({ title, subtitle, action }) {
  return (
    <div className="section-heading">
      <div><h2>{title}</h2>{subtitle && <p>{subtitle}</p>}</div>
      {action}
    </div>
  )
}

export function StatCard({ icon: Icon, label, value, change, tone = 'blue', note }) {
  const down = change?.startsWith('-')
  return (
    <article className="stat-card">
      <div className={`stat-icon ${tone}`}><Icon size={19} strokeWidth={2} /></div>
      <div className="stat-content">
        <div className="stat-label">{label}</div>
        <div className="stat-value">{value}</div>
        <div className="stat-foot">
          {change && <span className={`change ${down ? 'negative' : 'positive'}`}>{down ? <ArrowDownRight size={14} /> : <ArrowUpRight size={14} />}{change}</span>}
          <span>{note}</span>
        </div>
      </div>
    </article>
  )
}

export function SeverityBadge({ value }) {
  const tone = value?.toLowerCase() || 'low'
  return <span className={`severity-badge ${tone}`}>{value}</span>
}

export function StatusBadge({ value }) {
  const tone = value?.toLowerCase().replaceAll(' ', '-') || 'open'
  return <span className={`status-badge ${tone}`}><span className="status-dot" />{value}</span>
}

export function Panel({ children, className = '' }) {
  return <section className={`panel ${className}`}>{children}</section>
}

export function TextLink({ children, onClick }) {
  return <button className="text-link" onClick={onClick}>{children}<ChevronRight size={15} /></button>
}

export function EmptyState({ title = 'Nothing to show', message = 'Try adjusting your filters.' }) {
  return <div className="empty-state"><div className="empty-mark">—</div><strong>{title}</strong><span>{message}</span></div>
}
