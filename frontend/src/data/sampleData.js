export const outputTrend = [
  { day: 'Mon', actual: 3240, target: 3500 },
  { day: 'Tue', actual: 3580, target: 3500 },
  { day: 'Wed', actual: 3390, target: 3500 },
  { day: 'Thu', actual: 3720, target: 3500 },
  { day: 'Fri', actual: 3180, target: 3500 },
  { day: 'Sat', actual: 3460, target: 3500 },
  { day: 'Sun', actual: 3610, target: 3500 },
]

export const downtimeTrend = [
  { day: 'Mon', hours: 2.4 },
  { day: 'Tue', hours: 1.8 },
  { day: 'Wed', hours: 3.2 },
  { day: 'Thu', hours: 1.2 },
  { day: 'Fri', hours: 4.1 },
  { day: 'Sat', hours: 2.7 },
  { day: 'Sun', hours: 1.5 },
]

export const riskDistribution = [
  { name: 'Equipment', value: 34, color: '#f59e0b' },
  { name: 'Materials', value: 27, color: '#f9735b' },
  { name: 'Quality', value: 19, color: '#8b7cf6' },
  { name: 'Workforce', value: 12, color: '#24b8c7' },
  { name: 'Demand', value: 8, color: '#4d8df5' },
]

export const lines = [
  { id: 'LN-01', name: 'Assembly line A', product: 'Control modules', status: 'Operational', output: 842, target: 900, downtime: '0.4h', temperature: '68°C', vibration: '2.1 mm/s', efficiency: 94 },
  { id: 'LN-02', name: 'Precision machining', product: 'Drive shafts', status: 'Warning', output: 612, target: 750, downtime: '1.8h', temperature: '82°C', vibration: '4.8 mm/s', efficiency: 82 },
  { id: 'LN-03', name: 'Packaging line C', product: 'Smart sensors', status: 'Operational', output: 1180, target: 1200, downtime: '0.2h', temperature: '64°C', vibration: '1.7 mm/s', efficiency: 98 },
  { id: 'LN-04', name: 'Casting & finishing', product: 'Pump housings', status: 'Critical', output: 386, target: 620, downtime: '3.6h', temperature: '96°C', vibration: '7.2 mm/s', efficiency: 63 },
  { id: 'LN-05', name: 'Quality inspection', product: 'Final assembly', status: 'Maintenance', output: 0, target: 480, downtime: '2.0h', temperature: '—', vibration: '—', efficiency: 0 },
]

export const risks = [
  { id: 'RSK-204', title: 'CNC spindle bearing degradation', category: 'Machine downtime', score: 86, severity: 'Critical', line: 'Precision machining · LN-02', impact: 'Up to 18% output loss on drive shafts', factors: ['Vibration is 31% above baseline', 'Bearing temperature rose 12°C in 48 hours', 'Similar failure pattern detected last quarter'], action: 'Schedule a controlled spindle inspection within the next 8 hours.', team: 'Maintenance' },
  { id: 'RSK-201', title: 'Copper alloy delivery delay', category: 'Material shortages', score: 72, severity: 'High', line: 'Assembly line A · LN-01', impact: '2.5 days of buffer stock remaining', factors: ['Supplier shipment is 36 hours behind schedule', 'Current inventory below reorder threshold', 'No alternate supplier confirmed'], action: 'Expedite the open shipment and qualify the secondary supplier.', team: 'Procurement' },
  { id: 'RSK-199', title: 'Surface finish defect trend', category: 'Quality deviations', score: 58, severity: 'Medium', line: 'Casting & finishing · LN-04', impact: 'Potential 4.2% increase in scrap rate', factors: ['Inspection rejects up 2.1 points this shift', 'Finishing tool nearing service interval', 'Defects concentrated in one batch'], action: 'Run a first-piece inspection and verify finishing tool alignment.', team: 'Quality' },
  { id: 'RSK-197', title: 'Skilled operator coverage gap', category: 'Workforce shortages', score: 43, severity: 'Medium', line: 'Packaging line C · LN-03', impact: 'Shift handover may reduce throughput by 7%', factors: ['Two certified operators unavailable next shift', 'Overtime coverage not yet confirmed', 'Cross-trained staff available on adjacent line'], action: 'Rebalance cross-trained staff before the afternoon shift.', team: 'Operations' },
  { id: 'RSK-193', title: 'Urgent customer order surge', category: 'Changing customer demand', score: 31, severity: 'Low', line: 'Assembly line A · LN-01', impact: 'Priority order requires 140 additional units', factors: ['New order has a shortened delivery window', 'Available capacity remains within weekly plan', 'Component stock is adequate for current forecast'], action: 'Reserve a short production window after the current batch.', team: 'Planning' },
]

export const initialAlerts = [
  { id: 'ALT-0084', title: 'Spindle vibration exceeds safe threshold', category: 'Machine downtime', severity: 'Critical', team: 'Maintenance', created: 'Today, 09:42', status: 'Open', line: 'Precision machining · LN-02', detail: 'Vibration sensor recorded 7.2 mm/s for 12 consecutive minutes. Inspect spindle assembly before resuming the next production batch.' },
  { id: 'ALT-0083', title: 'Copper alloy shipment tracking delayed', category: 'Material shortages', severity: 'High', team: 'Procurement', created: 'Today, 08:15', status: 'In Progress', line: 'Assembly line A · LN-01', detail: 'Supplier ETA moved by 36 hours. Inventory currently covers approximately 2.5 production days.' },
  { id: 'ALT-0082', title: 'First-piece inspection requested', category: 'Quality deviations', severity: 'Medium', team: 'Quality', created: 'Yesterday, 16:30', status: 'Open', line: 'Casting & finishing · LN-04', detail: 'Surface finish rejects increased this shift. Confirm tool alignment and inspect samples from batch C-184.' },
  { id: 'ALT-0081', title: 'Preventive service window confirmed', category: 'Maintenance', severity: 'Low', team: 'Maintenance', created: 'Yesterday, 13:06', status: 'Resolved', line: 'Packaging line C · LN-03', detail: 'Preventive service completed during the planned break. Sensors returned to normal operating range.' },
]

export const recommendations = [
  { title: 'Inspect the LN-02 spindle assembly', reason: 'Vibration and bearing temperature are rising beyond the normal operating envelope.', benefit: 'Avoid an estimated 6–10 hours of unplanned downtime.', priority: 'Urgent', team: 'Maintenance', icon: 'wrench' },
  { title: 'Expedite copper alloy shipment', reason: 'Available stock covers 2.5 days and the supplier is already 36 hours behind.', benefit: 'Protect the assembly schedule and prevent a line stoppage.', priority: 'High', team: 'Procurement', icon: 'truck' },
  { title: 'Run a first-piece quality inspection', reason: 'Surface finish rejects are trending 2.1 percentage points above baseline.', benefit: 'Contain the affected batch before it reaches final assembly.', priority: 'High', team: 'Quality', icon: 'scan' },
  { title: 'Rebalance certified operator coverage', reason: 'Two skilled operators are unavailable for the upcoming shift.', benefit: 'Maintain planned throughput with minimal overtime.', priority: 'Medium', team: 'Operations', icon: 'users' },
  { title: 'Reserve capacity for urgent orders', reason: 'A new customer order has a shortened delivery window and adequate material coverage.', benefit: 'Meet the requested ship date without disrupting the weekly plan.', priority: 'Medium', team: 'Planning', icon: 'calendar' },
]

export const productionReport = [
  { month: 'Jul', output: 82, target: 88 },
  { month: 'Aug', output: 86, target: 88 },
  { month: 'Sep', output: 79, target: 88 },
  { month: 'Oct', output: 91, target: 88 },
  { month: 'Nov', output: 87, target: 88 },
  { month: 'Dec', output: 94, target: 90 },
]
