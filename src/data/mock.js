export const kpis = [
  {
    key: 'devices',
    label: '设备总数',
    value: '1,286',
    unit: '台',
    delta: '+24',
    deltaText: '本月新增',
    tone: 'blue',
    icon: 'boxes',
    spark: [18, 22, 20, 26, 24, 30, 33],
  },
  {
    key: 'orders',
    label: '待处理工单',
    value: '42',
    unit: '单',
    delta: '-8',
    deltaText: '较昨日',
    tone: 'amber',
    icon: 'wrench',
    spark: [34, 30, 36, 28, 32, 26, 24],
  },
  {
    key: 'inspection',
    label: '巡检完成率',
    value: '92.4',
    unit: '%',
    delta: '+1.8%',
    deltaText: '本周',
    tone: 'green',
    icon: 'clipboard',
    progress: 92,
  },
  {
    key: 'sla',
    label: 'SLA 超时',
    value: '7',
    unit: '单',
    delta: '需关注',
    deltaText: '2 单即将超时',
    tone: 'red',
    icon: 'alarm',
    spark: [4, 6, 5, 9, 7, 8, 7],
  },
]

export const trend = {
  labels: ['11-30', '12-01', '12-02', '12-03', '12-04', '12-05', '12-06'],
  created: [38, 46, 42, 58, 51, 64, 57],
  resolved: [30, 41, 39, 50, 48, 59, 54],
}

export const statusDistribution = [
  { name: '待处理', value: 21, color: '#C9A87F' },
  { name: '处理中', value: 18, color: '#A67C52' },
  { name: '已完成', value: 86, color: '#7A5738' },
  { name: '已取消', value: 5, color: '#4F3A26' },
]

export const healthDevices = [
  { id: 'EQ-1024', name: '数控车床 CK-6150', area: '一号车间', score: 94, status: '运行中', tone: 'green' },
  { id: 'EQ-1088', name: '空压机 GA-75', area: '动力站', score: 86, status: '运行中', tone: 'green' },
  { id: 'EQ-1132', name: '注塑机 HT-160', area: '二号车间', score: 72, status: '待保养', tone: 'amber' },
  { id: 'EQ-1176', name: '激光切割机 LF-3015', area: '三号车间', score: 61, status: '异常', tone: 'red' },
  { id: 'EQ-1203', name: '叉车 FD-30', area: '仓储区', score: 88, status: '运行中', tone: 'green' },
]

export const alerts = [
  { id: 1, level: 'critical', title: '激光切割机 LF-3015 温度异常', time: '8 分钟前', meta: 'EQ-1176 · 三号车间' },
  { id: 2, level: 'warning', title: '注塑机 HT-160 保养即将到期', time: '32 分钟前', meta: 'EQ-1132 · 二号车间' },
  { id: 3, level: 'warning', title: '3 张工单将在 1 小时内超时', time: '1 小时前', meta: '工单中心 · SLA' },
  { id: 4, level: 'info', title: '备件「轴承 6204」低于安全库存', time: '2 小时前', meta: '备件库存 · 仓储区' },
]

export const recentOrders = [
  { id: 'WO-20261206-018', title: '激光切割机温度报警', device: 'LF-3015', priority: '紧急', status: '处理中', owner: '陈工', time: '10:24', sla: '剩余 1h 42m' },
  { id: 'WO-20261206-017', title: '注塑机液压油更换', device: 'HT-160', priority: '高', status: '待接单', owner: '待分配', time: '09:58', sla: '剩余 3h 10m' },
  { id: 'WO-20261206-016', title: '空压机异响排查', device: 'GA-75', priority: '中', status: '待验收', owner: '王工', time: '09:12', sla: '已按时' },
  { id: 'WO-20261206-015', title: '数控车床刀塔校准', device: 'CK-6150', priority: '中', status: '已完成', owner: '李工', time: '08:40', sla: '提前 20m' },
  { id: 'WO-20261206-014', title: '叉车电池组检测', device: 'FD-30', priority: '低', status: '已取消', owner: '赵工', time: '08:05', sla: '—' },
]

export const equipment = [
  { id: 'EQ-1024', name: '数控车床 CK-6150', category: '机加工', area: '一号车间', owner: '李工', score: 94, status: '运行中', last: '12-06 09:20' },
  { id: 'EQ-1088', name: '空压机 GA-75', category: '动力设备', area: '动力站', owner: '王工', score: 86, status: '运行中', last: '12-06 08:45' },
  { id: 'EQ-1132', name: '注塑机 HT-160', category: '成型设备', area: '二号车间', owner: '陈工', score: 72, status: '待保养', last: '12-05 17:30' },
  { id: 'EQ-1176', name: '激光切割机 LF-3015', category: '切割设备', area: '三号车间', owner: '赵工', score: 61, status: '异常', last: '12-06 07:55' },
  { id: 'EQ-1203', name: '叉车 FD-30', category: '仓储设备', area: '仓储区', owner: '孙工', score: 88, status: '运行中', last: '12-05 16:10' },
  { id: 'EQ-1247', name: '数控铣床 XK-850', category: '机加工', area: '一号车间', owner: '周工', score: 79, status: '待保养', last: '12-05 15:42' },
  { id: 'EQ-1290', name: '冷却塔 CT-200', category: '动力设备', area: '动力站', owner: '王工', score: 91, status: '运行中', last: '12-05 14:28' },
  { id: 'EQ-1315', name: '折弯机 WC-100', category: '成型设备', area: '二号车间', owner: '陈工', score: 83, status: '运行中', last: '12-05 11:05' },
]

export const orderColumns = [
  { key: 'pending', name: '待分配', color: '#B08A3E', count: 12 },
  { key: 'accepted', name: '待接单', color: '#A67C52', count: 8 },
  { key: 'processing', name: '处理中', color: '#4F6B58', count: 18 },
  { key: 'review', name: '待验收', color: '#7A6A58', count: 9 },
  { key: 'rejected', name: '驳回', color: '#A34B45', count: 4 },
  { key: 'done', name: '已完成', color: '#4F6B58', count: 86 },
  { key: 'cancelled', name: '已取消', color: '#A9A294', count: 5 },
]

export const workOrders = [
  { id: 'WO-018', title: '激光切割机温度报警', device: 'LF-3015', status: 'processing', priority: '紧急', owner: '陈工', sla: '1h 42m' },
  { id: 'WO-017', title: '注塑机液压油更换', device: 'HT-160', status: 'accepted', priority: '高', owner: '待分配', sla: '3h 10m' },
  { id: 'WO-016', title: '空压机异响排查', device: 'GA-75', status: 'review', priority: '中', owner: '王工', sla: '按时' },
  { id: 'WO-015', title: '数控车床刀塔校准', device: 'CK-6150', status: 'done', priority: '中', owner: '李工', sla: '提前' },
  { id: 'WO-014', title: '叉车电池组检测', device: 'FD-30', status: 'cancelled', priority: '低', owner: '赵工', sla: '—' },
  { id: 'WO-013', title: '冷却塔风扇异响', device: 'CT-200', status: 'processing', priority: '高', owner: '王工', sla: '2h 05m' },
  { id: 'WO-012', title: '铣床主轴精度校验', device: 'XK-850', status: 'pending', priority: '中', owner: '待分配', sla: '4h 30m' },
  { id: 'WO-011', title: '折弯机模具更换', device: 'WC-100', status: 'review', priority: '低', owner: '陈工', sla: '按时' },
  { id: 'WO-010', title: '空压机滤芯更换', device: 'GA-75', status: 'done', priority: '低', owner: '王工', sla: '提前' },
  { id: 'WO-009', title: '激光切割机镜片清洁', device: 'LF-3015', status: 'rejected', priority: '高', owner: '赵工', sla: '已超时' },
  { id: 'WO-008', title: '叉车轮胎检查', device: 'FD-30', status: 'pending', priority: '低', owner: '待分配', sla: '6h 00m' },
  { id: 'WO-007', title: '注塑机温控模块检修', device: 'HT-160', status: 'processing', priority: '紧急', owner: '陈工', sla: '0h 48m' },
]

export const inspections = [
  { id: 'IP-01', name: '一号车间日常巡检', cycle: '每日', progress: 86, next: '今天 16:00', owner: '李工', tasks: 24, done: 21 },
  { id: 'IP-02', name: '动力站周度点检', cycle: '每周', progress: 64, next: '明天 09:00', owner: '王工', tasks: 18, done: 12 },
  { id: 'IP-03', name: '二号车间月度保养', cycle: '每月', progress: 42, next: '12-12 10:00', owner: '陈工', tasks: 32, done: 13 },
  { id: 'IP-04', name: '仓储设备安全巡检', cycle: '每日', progress: 100, next: '已完成', owner: '孙工', tasks: 12, done: 12 },
]

export const inspectionTasks = [
  { id: 'IT-2041', plan: '一号车间日常巡检', device: 'CK-6150', item: '主轴温度、油压', status: '已完成', owner: '李工', time: '09:20' },
  { id: 'IT-2042', plan: '动力站周度点检', device: 'GA-75', item: '排气压力、滤芯', status: '执行中', owner: '王工', time: '10:05' },
  { id: 'IT-2043', plan: '一号车间日常巡检', device: 'XK-850', item: '导轨润滑、精度', status: '待执行', owner: '周工', time: '14:00' },
  { id: 'IT-2044', plan: '二号车间月度保养', device: 'HT-160', item: '液压系统、温控', status: '待执行', owner: '陈工', time: '15:30' },
  { id: 'IT-2045', plan: '仓储设备安全巡检', device: 'FD-30', item: '电池、制动、轮胎', status: '已完成', owner: '孙工', time: '08:40' },
]

export const inventory = [
  { id: 'SP-001', name: '轴承 6204', spec: '6204-2RS', stock: 8, safety: 20, unit: '个', price: 32, status: '低库存' },
  { id: 'SP-002', name: '液压油 L-HM46', spec: '18L/桶', stock: 26, safety: 15, unit: '桶', price: 420, status: '正常' },
  { id: 'SP-003', name: '激光镜片', spec: 'D30-F100', stock: 4, safety: 10, unit: '片', price: 680, status: '低库存' },
  { id: 'SP-004', name: '空气滤芯', spec: 'GA75-01', stock: 18, safety: 12, unit: '个', price: 260, status: '正常' },
  { id: 'SP-005', name: '同步带', spec: 'HTD-8M-1200', stock: 12, safety: 8, unit: '条', price: 180, status: '正常' },
  { id: 'SP-006', name: '接近开关', spec: 'LJ12A3-4-Z/BX', stock: 3, safety: 10, unit: '个', price: 45, status: '低库存' },
]

export const reportBars = [
  { name: '一号车间', value: 86 },
  { name: '二号车间', value: 64 },
  { name: '三号车间', value: 52 },
  { name: '动力站', value: 41 },
  { name: '仓储区', value: 28 },
]

export const reportLine = {
  labels: ['07', '08', '09', '10', '11', '12'],
  values: [88, 90, 87, 92, 94, 91],
}
