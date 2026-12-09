<script setup>
import { onMounted, ref } from 'vue'
import { Plus, CalendarDays, ClipboardCheck, Clock3, ChevronRight } from 'lucide-vue-next'
import StatusBadge from '../components/StatusBadge.vue'
import { api } from '../api/http'
import { inspections as mockInspections, inspectionTasks as mockTasks } from '../data/mock'

const radius = 16
const circumference = 2 * Math.PI * radius
const dash = (progress) => (circumference * progress) / 100

const inspections = ref(mockInspections)
const inspectionTasks = ref(mockTasks)

onMounted(async () => {
  try {
    const [plans, tasks] = await Promise.all([
      api.get('/inspections/plans'),
      api.get('/inspections/tasks'),
    ])
    inspections.value = plans.map((plan) => ({
      ...plan,
      tasks: plan.taskCount,
      done: plan.doneCount,
      next: plan.nextTime,
    }))
    inspectionTasks.value = tasks.map((task) => ({
      ...task,
      id: task.code,
      plan: task.planName,
      device: task.deviceCode,
      time: task.planTime,
    }))
  } catch (e) {
    console.warn('inspections api fallback:', e.message)
  }
})
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">巡检管理</h1>
        <p class="page-sub">巡检计划、任务执行与异常上报</p>
      </div>
      <div class="actions">
        <button class="btn"><CalendarDays :size="16" /> 巡检日历</button>
        <button class="btn btn-primary"><Plus :size="16" /> 新建计划</button>
      </div>
    </div>

    <div class="plan-grid">
      <article v-for="plan in inspections" :key="plan.id" class="plan card">
        <div class="plan-top">
          <div>
            <h3>{{ plan.name }}</h3>
            <span class="cycle">{{ plan.cycle }}巡检</span>
          </div>
          <button class="more">···</button>
        </div>

        <div class="plan-mid">
          <div class="ring-wrap">
            <svg viewBox="0 0 40 40" class="ring">
              <circle cx="20" cy="20" :r="radius" fill="none" stroke="#EFECE5" stroke-width="3.5" />
              <circle
                cx="20"
                cy="20"
                :r="radius"
                fill="none"
                stroke="#A67C52"
                stroke-width="3.5"
                stroke-linecap="round"
                :stroke-dasharray="circumference"
                :stroke-dashoffset="circumference - dash(plan.progress)"
                transform="rotate(-90 20 20)"
              />
            </svg>
            <strong>{{ plan.progress }}%</strong>
          </div>
          <div class="plan-stats">
            <div><span>任务总数</span><b class="mono">{{ plan.tasks }}</b></div>
            <div><span>已完成</span><b class="mono">{{ plan.done }}</b></div>
          </div>
        </div>

        <div class="plan-foot">
          <span class="foot-item"><ClipboardCheck :size="13" /> {{ plan.owner }}</span>
          <span class="foot-item"><Clock3 :size="13" /> {{ plan.next }}</span>
        </div>
      </article>
    </div>

    <section class="card task-card">
      <div class="card-head">
        <div>
          <h2>今日巡检任务</h2>
          <p>按计划生成、待执行的巡检项</p>
        </div>
        <button class="link-btn">全部任务 <ChevronRight :size="14" /></button>
      </div>

      <div class="table-wrap">
        <table class="data">
          <thead>
            <tr>
              <th>任务编号</th>
              <th>巡检计划</th>
              <th>设备</th>
              <th>巡检项</th>
              <th>状态</th>
              <th>执行人</th>
              <th>计划时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="task in inspectionTasks" :key="task.id">
              <td class="mono id">{{ task.id }}</td>
              <td>{{ task.plan }}</td>
              <td class="name">{{ task.device }}</td>
              <td>{{ task.item }}</td>
              <td><StatusBadge :text="task.status" /></td>
              <td>{{ task.owner }}</td>
              <td class="mono muted">{{ task.time }}</td>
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

.plan-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 16px;
}

.plan {
  padding: 16px 16px 13px;
}

.plan-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 8px;
}

.plan-top h3 {
  margin: 0;
  color: var(--ink);
  font-size: 13px;
  font-weight: 600;
  line-height: 1.4;
}

.cycle {
  display: inline-block;
  margin-top: 5px;
  color: var(--muted);
  font-size: 10.5px;
}

.more {
  border: none;
  background: transparent;
  color: #8F8B82;
  font-size: 15px;
  line-height: 1;
  padding: 0 2px;
}

.plan-mid {
  display: flex;
  align-items: center;
  gap: 14px;
  margin: 14px 0 13px;
}

.ring-wrap {
  width: 68px;
  height: 68px;
  position: relative;
  flex: none;
}

.ring {
  width: 68px;
  height: 68px;
}

.ring-wrap strong {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  color: var(--ink);
  font-size: 13px;
  font-weight: 600;
}

.plan-stats {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 7px;
}

.plan-stats div {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
}

.plan-stats span {
  color: var(--muted);
  font-size: 10.5px;
}

.plan-stats b {
  color: var(--ink-2);
  font-size: 13px;
  font-weight: 600;
}

.plan-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding-top: 10px;
  border-top: 1px solid #f0f3f8;
}

.foot-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--muted);
  font-size: 10.5px;
}

.task-card {
  padding: 17px 18px 4px;
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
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

.link-btn {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  border: none;
  background: transparent;
  color: var(--muted);
  font-size: 11.5px;
}

.id {
  color: #6b7a90;
  font-size: 12px;
}

.name {
  color: var(--ink);
  font-weight: 500;
}

@media (max-width: 1240px) {
  .plan-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 680px) {
  .plan-grid {
    grid-template-columns: 1fr;
  }
}
</style>
