<script setup>
import { computed } from 'vue'
import { Boxes, Wrench, ClipboardCheck, AlarmClock } from 'lucide-vue-next'

const props = defineProps({
  item: { type: Object, required: true },
})

const icons = {
  boxes: Boxes,
  wrench: Wrench,
  clipboard: ClipboardCheck,
  alarm: AlarmClock,
}

const icon = computed(() => icons[props.item.icon] || Boxes)

const points = computed(() => {
  const data = props.item.spark
  if (!data) return ''
  const max = Math.max(...data)
  const min = Math.min(...data)
  const range = max - min || 1
  return data
    .map((v, i) => {
      const x = (i / (data.length - 1)) * 96 + 2
      const y = 30 - ((v - min) / range) * 22
      return `${x.toFixed(1)},${y.toFixed(1)}`
    })
    .join(' ')
})

const stroke = computed(() => {
  if (props.item.tone === 'red') return '#A34B45'
  if (props.item.tone === 'green') return '#4F6B58'
  if (props.item.tone === 'amber') return '#B08A3E'
  return '#1F1F1D'
})
</script>

<template>
  <article class="kpi" :class="`tone-${item.tone}`">
    <div class="kpi-top">
      <div class="kpi-label">{{ item.label }}</div>
      <div class="kpi-icon">
        <component :is="icon" :size="18" :stroke-width="1.7" />
      </div>
    </div>

    <div class="kpi-value mono">
      {{ item.value }}<span class="unit">{{ item.unit }}</span>
    </div>

    <div class="kpi-bottom">
      <div class="kpi-delta" :class="{ warn: item.tone === 'red' }">
        {{ item.delta }}
        <span>{{ item.deltaText }}</span>
      </div>

      <svg v-if="points" class="spark" viewBox="0 0 100 34" preserveAspectRatio="none" aria-hidden="true">
        <polyline :points="points" fill="none" :stroke="stroke" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" opacity=".9" />
      </svg>

      <div v-else class="kpi-progress">
        <div class="progress">
          <span :style="{ width: `${item.progress}%`, background: stroke }"></span>
        </div>
        <em>目标 95%</em>
      </div>
    </div>
  </article>
</template>

<style scoped>
.kpi {
  padding: 17px 18px 15px;
  border: 1px solid var(--line);
  border-radius: 14px;
  background: var(--surface);
  box-shadow: var(--shadow-soft);
  position: relative;
  overflow: hidden;
}

.kpi::before {
  content: '';
  position: absolute;
  inset: 0 auto auto 0;
  width: 100%;
  height: 2px;
  opacity: 0.65;
  background: var(--tone, #A67C52);
}

.tone-blue { --tone: #1F1F1D; --soft: #F1EFEA; }
.tone-amber { --tone: #A67C52; --soft: #F6F1E9; }
.tone-green { --tone: #4F6B58; --soft: #EEF2EE; }
.tone-red { --tone: #A34B45; --soft: #F7EDEA; }

.kpi-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.kpi-label {
  color: var(--muted);
  font-size: 12px;
  letter-spacing: 0.02em;
}

.kpi-icon {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  color: var(--tone);
  background: var(--soft);
  border: 1px solid color-mix(in srgb, var(--tone) 14%, transparent);
}

.kpi-value {
  margin-top: 10px;
  color: var(--ink);
  font-size: 30px;
  font-weight: 650;
  letter-spacing: -0.03em;
  line-height: 1.1;
}

.unit {
  margin-left: 4px;
  color: var(--muted);
  font-size: 12px;
  font-weight: 400;
  letter-spacing: 0;
}

.kpi-bottom {
  margin-top: 12px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
  min-height: 30px;
}

.kpi-delta {
  font-size: 11.5px;
  color: #3F5B4C;
  font-weight: 600;
  white-space: nowrap;
}

.kpi-delta span {
  margin-left: 4px;
  color: var(--muted);
  font-weight: 400;
}

.kpi-delta.warn {
  color: #8F3F3A;
}

.spark {
  width: 96px;
  height: 30px;
  flex: none;
  opacity: 0.85;
}

.kpi-progress {
  flex: 1;
  max-width: 150px;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.kpi-progress em {
  color: var(--muted);
  font-size: 10.5px;
  font-style: normal;
}
</style>
