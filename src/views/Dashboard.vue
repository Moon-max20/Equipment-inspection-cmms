<script setup>
import { ref, onMounted } from 'vue'
import { Plus, Download, CalendarDays, ArrowUpRight, ChevronRight, AlertTriangle, Clock3, Info } from 'lucide-vue-next'
import KpiCard from '../components/KpiCard.vue'
import TrendChart from '../components/TrendChart.vue'
import DonutChart from '../components/DonutChart.vue'
import StatusBadge from '../components/StatusBadge.vue'
import { api } from '../api/http'
import { kpis as mockKpis, trend as mockTrend, statusDistribution as mockDistribution, healthDevices as mockHealth, alerts as mockAlerts, recentOrders as mockOrders } from '../data/mock'

const kpis = ref(mockKpis)
const trend = ref(mockTrend)
const statusDistribution = ref(mockDistribution)
const healthDevices = ref(mockHealth)
const alerts = ref(mockAlerts)
const recentOrders = ref(mockOrders)

const sparkMap = Object.fromEntries(mockKpis.map((item) => [item.key, item.spark]))

const levelIcon = {
  critical: AlertTriangle,
  warning: Clock3,
  info: Info,
}

const levelClass = {
  critical: 'level-critical',
  warning: 'level-warning',
  info: 'level-info',
}

onMounted(async () => {
  try {
    const data = await api.get('/dashboard/summary')
    kpis.value = (data.kpis || []).map((item) => ({ ...item, spark: item.spark || sparkMap[item.key] }))
    trend.value = data.trend || mockTrend
    statusDistribution.value = data.statusDistribution || mockDistribution
    healthDevices.value = data.healthDevices || mockHealth
    alerts.value = data.alerts || mockAlerts
    recentOrders.value = data.recentOrders || mockOrders
  } catch (e) {
    console.warn('dashboard api fallback:', e.message)
  }
})

const scoreColor = (score) => {
  if (score >= 90) return '#4F6B58'
  if (score >= 75) return '#4F6B58'
  if (score >= 65) return '#B08A3E'
  return '#A34B45'
}
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">工作台</h1>
        <p class="page-sub">12 月 7 日 · 周一，设备与工单运行概览</p>
      </div>
      <div class="actions">
        <button class="btn"><CalendarDays :size="16" /> 近 7 天</button>
        <button class="btn"><Download :size="16" /> 导出报表</button>
        <button class="btn btn-primary"><Plus :size="16" /> 新建工单</button>
      </div>
    </div>

    <div class="kpi-grid">
      <KpiCard v-for="item in kpis" :key="item.key" :item="item" />
    </div>

    <div class="main-grid">
      <section class="card chart-card">
        <div class="card-head">
          <div>
            <h2>工单趋势</h2>
            <p>近 7 天新建工单</p>
          </div>
          <button class="link-btn">查看详情 <ArrowUpRight :size="14" /></button>
        </div>
        <TrendChart :data="trend" :height="268" />
      </section>

      <section class="card chart-card">
        <div class="card-head">
          <div>
            <h2>工单状态分布</h2>
            <p>当前工单状态占比</p>
          </div>
          <span class="live"><i></i> 实时</span>
        </div>
        <DonutChart :data="statusDistribution" :height="268" />
      </section>
    </div>

    <div class="lower-grid">
      <section class="card list-card">
        <div class="card-head">
          <div>
            <h2>设备健康度</h2>
            <p>按最近巡检与故障记录综合评分</p>
          </div>
          <router-link to="/equipment" class="link-btn">全部设备 <ChevronRight :size="14" /></router-link>
        </div>

        <div class="health-list">
          <div v-for="device in healthDevices" :key="device.id" class="health-row">
            <div class="health-main">
              <span class="status-dot" :class="`tone-${device.tone}`"></span>
              <div class="health-name">
                <strong>{{ device.name }}</strong>
                <small>{{ device.id }} · {{ device.area }}</small>
              </div>
              <span class="health-status">{{ device.status }}</span>
            </div>
            <div class="health-score">
              <span class="mono" :style="{ color: scoreColor(device.score) }">{{ device.score }}</span>
              <div class="progress">
                <span :style="{ width: `${device.score}%`, background: scoreColor(device.score) }"></span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="card alerts-card">
        <div class="card-head">
          <div>
            <h2>待办与告警</h2>
            <p>需要优先处理的事项</p>
          </div>
          <button class="link-btn">全部 <ChevronRight :size="14" /></button>
        </div>

        <div class="alert-list">
          <div v-for="alert in alerts" :key="alert.id" class="alert-row">
            <div class="alert-icon" :class="levelClass[alert.level]">
              <component :is="levelIcon[alert.level]" :size="15" />
            </div>
            <div class="alert-main">
              <strong>{{ alert.title }}</strong>
              <small>{{ alert.meta }}</small>
            </div>
            <span class="alert-time">{{ alert.time }}</span>
          </div>
        </div>
      </section>
    </div>

    <section class="card table-card">
      <div class="card-head">
        <div>
          <h2>最近工单</h2>
          <p>最新创建的工单及 SLA 状态</p>
        </div>
        <router-link to="/workorders" class="link-btn">工单中心 <ChevronRight :size="14" /></router-link>
      </div>

      <div class="table-wrap">
        <table class="data">
          <thead>
            <tr>
              <th>工单号</th>
              <th>标题</th>
              <th>设备</th>
              <th>优先级</th>
              <th>状态</th>
              <th>负责人</th>
              <th>创建时间</th>
              <th>SLA</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="order in recentOrders" :key="order.id">
              <td class="mono id">{{ order.id }}</td>
              <td class="title">{{ order.title }}</td>
              <td>{{ order.device }}</td>
              <td><StatusBadge :text="order.priority" /></td>
              <td><StatusBadge :text="order.status" /></td>
              <td>{{ order.owner }}</td>
              <td class="mono muted">{{ order.time }}</td>
              <td class="mono" :class="{ 'sla-risk': order.sla.includes('1h') }">{{ order.sla }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </div>
</template>

<style scoped>
.actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 16px;
}

.main-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.72fr) minmax(0, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.chart-card {
  padding: 17px 18px 10px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 6px;
}

.card-head h2 {
  margin: 0;
  color: var(--ink);
  font-size: 14.5px;
  font-weight: 600;
  letter-spacing: -0.01em;
}

.card-head p {
  margin: 4px 0 0;
  color: var(--muted);
  font-size: 11.5px;
}

.link-btn {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  border: none;
  background: transparent;
  color: var(--muted);
  font-size: 11.5px;
  padding: 3px 0;
  transition: color 0.15s ease;
}

.link-btn:hover {
  color: var(--primary);
}

.live {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #3F5B4C;
  font-size: 11px;
}

.live i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #4F6B58;
  box-shadow: 0 0 0 3px rgba(12, 163, 12, 0.1);
}

.lower-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.18fr) minmax(0, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.list-card,
.alerts-card {
  padding: 17px 18px;
}

.health-list {
  display: flex;
  flex-direction: column;
  margin-top: 6px;
}

.health-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 11px 0;
  border-bottom: 1px solid #f0f3f8;
}

.health-row:last-child {
  border-bottom: none;
  padding-bottom: 2px;
}

.health-main {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 9px;
}

.status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  flex: none;
  background: #4F6B58;
}

.status-dot.tone-amber { background: #B08A3E; }
.status-dot.tone-red { background: #A34B45; }

.health-name {
  min-width: 0;
  display: flex;
  flex-direction: column;
  line-height: 1.35;
}

.health-name strong {
  color: var(--ink-2);
  font-size: 12.5px;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.health-name small {
  color: var(--muted);
  font-size: 10.5px;
}

.health-status {
  flex: none;
  color: var(--muted);
  font-size: 10.5px;
  padding: 3px 7px;
  background: #f6f8fb;
  border-radius: 6px;
}

.health-score {
  width: 120px;
  display: flex;
  align-items: center;
  gap: 9px;
  flex: none;
}

.health-score > span {
  width: 24px;
  text-align: right;
  font-size: 12.5px;
  font-weight: 600;
}

.health-score .progress {
  flex: 1;
}

.alert-list {
  display: flex;
  flex-direction: column;
  margin-top: 6px;
}

.alert-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 0;
  border-bottom: 1px solid #f0f3f8;
}

.alert-row:last-child {
  border-bottom: none;
  padding-bottom: 2px;
}

.alert-icon {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  display: grid;
  place-items: center;
  flex: none;
}

.level-critical { background: #F7EDEA; color: #c0392b; }
.level-warning { background: #F6F1E9; color: #8A6A3E; }
.level-info { background: #F5EFE7; color: #8A6A4F; }

.alert-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  line-height: 1.35;
}

.alert-main strong {
  color: var(--ink-2);
  font-size: 12.5px;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.alert-main small {
  color: var(--muted);
  font-size: 10.5px;
}

.alert-time {
  flex: none;
  color: var(--muted);
  font-size: 10.5px;
}

.table-card {
  padding: 17px 18px 4px;
}

.table-card .card-head {
  margin-bottom: 10px;
}

.id {
  color: #6b7a90;
  font-size: 12px;
}

.title {
  color: var(--ink);
  font-weight: 500;
}

.sla-risk {
  color: #8F3F3A;
}

@media (max-width: 1280px) {
  .main-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 1100px) {
  .kpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .lower-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .kpi-grid {
    grid-template-columns: 1fr;
  }

  .actions {
    flex-wrap: wrap;
  }
}
</style>
