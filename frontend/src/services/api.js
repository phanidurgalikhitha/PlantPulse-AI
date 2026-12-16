import axios from 'axios'

const springApi = import.meta.env.VITE_SPRING_API_URL || 'http://localhost:8080/api'

export const api = axios.create({ baseURL: springApi, timeout: 5000 })

export async function fetchOverview() {
  const response = await api.get('/dashboard')
  const fields = [
    'productionEfficiency',
    'activeRiskCount',
    'operationalMachines',
    'totalMachines',
    'materialAvailability',
    'qualityPassRate',
    'onTimeDelivery',
  ]
  const data = response.data
  if (!data || fields.some((field) => typeof data[field] !== 'number' || !Number.isFinite(data[field]))) {
    throw new Error('Dashboard API returned an unexpected response format.')
  }
  return data
}

export async function fetchRiskAnalysis() {
  const response = await api.get('/ai/risks')
  return response.data
}

export async function runAiAnalysis(payload) {
  const response = await api.post('/ai/analyze', payload)
  return response.data
}
