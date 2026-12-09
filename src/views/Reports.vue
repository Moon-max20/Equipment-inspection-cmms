<script setup>
import { computed, onMounted, ref } from 'vue'
import { CalendarDays, Download, ArrowUpRight, ArrowDownRight } from 'lucide-vue-next'
import LineChart from '../components/LineChart.vue'
import { api } from '../api/http'
import { reportBars as mockBars, reportLine as mockLine } from '../data/mock'

const kpis = ref([
  { label: 'SLA 达标率', value: '91.4', unit: '%', delta: '+2.1%', up: true },
  { label: '平均修复时长', value: '2.4', unit: 'h', delta: '-0.3h', up: false },
  { label: '本月完成工单', value: '486', unit: '单', delta: '+12.6%', up: true },
  { label: '维修成本', value: '12,480', unit: '元', delta: '+4.2%', up: true },
])

const reportBars = ref(mockBars)
const reportLine = ref(mockLine)
const rows = ref([
  { team: '一号车间', orders: 86, response: '1.8h', sla: '94.2%', trend: 'up' },
  { team: '二号车间', orders: 64, response: '2.6h', sla: '90.1%', trend: 'up' },
  { team: '三号车间', orders: 52, response: '2.9h', sla: '88.6%', trend: 'down' },
  { team: '动力站', orders: 41, response: '2.2h', sla: '93.0%', trend: 'up' },
  { team: '仓储区', orders: 28, response: '1.5h', sla: '96.4%', trend: 'up' },
])

const maxBar = computed(() => Math.max(...reportBars.value.map((item) => item.value), 1))

onMounted(async () => {
  try {
    const data = await api.get('/reports/summary')
    if (data.kpis) kpis.value = data.kpis
    if (data.bars) reportBars.value = data.bars
    if (data.slaTrend) reportLine.value = data.slaTrend
    if (data.rows) rows.value = data.rows
  } catch (e) {
    console.warn('reports api fallback:', e.message)
  }
})
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">报表分析</h1>
        <p class="page-sub">工单效率、SLA 达标率与成本趋势</p>
      </div>
      <div class="actions">
        <button class="btn"><CalendarDays :size="16" /> 近 6 个月</button>
        <button class="btn"><Download :size="16" /> 导出报表</button>
      </div>
    </div>

    <div class="report-kpis">
      <div v-for="item in kpis" :key="item.label" class="report-kpi card">
        <span>{{ item.label }}</span>
        <strong class="mono">{{ item.value }}<small>{{ item.unit }}</small></strong>
        <em :class="{ down: !item.up }">
          <ArrowUpRight v-if="item.up" :size="13" />
          <ArrowDownRight v-else :size="13" />
          {{ item.delta }}
        </em>
      </div>
    </div>

    <div class="report-grid">
      <section class="card report-card">
        <div class="card-head">
          <div>
            <h2>各车间工单量</h2>
            <p>本月工单分布</p>
          </div>
          <span class="muted tiny">单位：单</span>
        </div>
        <div class="bars">
          <div v-for="item in reportBars" :key="item.name" class="bar-row">
            <span class="bar-label">{{ item.name }}</span>
            <div class="bar-track">
              <span class="bar-fill" :style="{ width: `${(item.value / maxBar) * 100}%` }"></span>
            </div>
            <b class="mono">{{ item.value }}</b>
          </div>
        </div>
      </section>

      <section class="card report-card">
        <div class="card-head">
          <div>
            <h2>SLA 达标率趋势</h2>
            <p>近 6 个月</p>
          </div>
          <span class="muted tiny">目标 95%</span>
        </div>
        <LineChart :labels="reportLine.labels" :values="reportLine.values" :height="232" :min="80" :max="100" />
      </section>
    </div>

    <section class="card table-card">
      <div class="card-head">
        <div>
          <h2>车间效率排行</h2>
          <p>按工单量与 SLA 达标率综合排序</p>
        </div>
      </div>
      <div class="table-wrap">
        <table class="data">
          <thead>
            <tr>
              <th>车间</th>
              <th>工单量</th>
              <th>平均响应</th>
              <th>SLA 达标率</th>
              <th>趋势</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in rows" :key="row.team">
              <td class="name">{{ row.team }}</td>
              <td class="mono">{{ row.orders }}</td>
              <td class="mono">{{ row.response }}</td>
              <td class="mono">{{ row.sla }}</td>
              <td>
                <span class="trend" :class="row.trend">
                  <ArrowUpRight v-if="row.trend === 'up'" :size="14" />
                  <ArrowDownRight v-else :size="14" />
                  {{ row.trend === 'up' ? '提升' : '下降' }}
                </span>
              </td>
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
  gap: 8px;
}

.report-kpis {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 16px;
}

.report-kpi {
  padding: 16px 17px;
}

.report-kpi > span {
  color: var(--muted);
  font-size: 11.5px;
}

.report-kpi strong {
  display: block;
  margin-top: 8px;
  color: var(--ink);
  font-size: 24px;
  font-weight: 600;
  letter-spacing: -0.02em;
}

.report-kpi small {
  margin-left: 4px;
  color: var(--muted);
  font-size: 11px;
  font-weight: 400;
}

.report-kpi em {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  margin-top: 7px;
  color: #3F5B4C;
  font-size: 11px;
  font-style: normal;
  font-weight: 500;
}

.report-kpi em.down {
  color: #3F5B4C;
}

.report-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 16px;
}

.report-card {
  padding: 17px 18px 14px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.card-head h2 {
  margin: 0;
  color: var(--ink);
  font-size: 14.5px;
  font-weight: 600;
}

.card-head p {
  margin: 4px 0 0;
  color: var(--muted);
  font-size: 11.5px;
}

.bars {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 6px 0 2px;
}

.bar-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bar-label {
  width: 64px;
  color: var(--ink-2);
  font-size: 11.5px;
  flex: none;
}

.bar-track {
  flex: 1;
  height: 8px;
  background: #f0f3f8;
  border-radius: 999px;
  overflow: hidden;
}

.bar-fill {
  display: block;
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, #1F1F1D, #4A4843);
}

.bar-row b {
  width: 32px;
  text-align: right;
  color: var(--ink-2);
  font-size: 11.5px;
  font-weight: 600;
}

.table-card {
  padding: 17px 18px 4px;
}

.table-card .card-head {
  margin-bottom: 10px;
}

.name {
  color: var(--ink);
  font-weight: 500;
}

.trend {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  font-size: 11.5px;
  color: #3F5B4C;
}

.trend.down {
  color: #8F3F3A;
}

@media (max-width: 1100px) {
  .report-kpis {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .report-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 620px) {
  .report-kpis {
    grid-template-columns: 1fr;
  }
}
</style>
