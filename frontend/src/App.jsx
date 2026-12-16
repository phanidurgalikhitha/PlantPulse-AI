import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import MainLayout from './layouts/MainLayout'

const Overview = lazy(() => import('./pages/Overview'))
const Monitoring = lazy(() => import('./pages/Monitoring'))
const RiskIntelligence = lazy(() => import('./pages/RiskIntelligence'))
const Alerts = lazy(() => import('./pages/Alerts'))
const Recommendations = lazy(() => import('./pages/Recommendations'))
const Reports = lazy(() => import('./pages/Reports'))
const Settings = lazy(() => import('./pages/Settings'))

export default function App() {
  return (
    <Suspense fallback={<div className="page-loading"><span className="loading-spinner" /> Loading workspace...</div>}>
      <Routes>
        <Route element={<MainLayout />}>
          <Route index element={<Overview />} />
          <Route path="monitoring" element={<Monitoring />} />
          <Route path="risks" element={<RiskIntelligence />} />
          <Route path="alerts" element={<Alerts />} />
          <Route path="recommendations" element={<Recommendations />} />
          <Route path="reports" element={<Reports />} />
          <Route path="settings" element={<Settings />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Route>
      </Routes>
    </Suspense>
  )
}
