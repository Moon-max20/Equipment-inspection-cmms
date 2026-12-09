<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  data: { type: Array, required: true },
  height: { type: Number, default: 260 },
})

const el = ref(null)
let chart
let ro

const total = computed(() => props.data.reduce((sum, item) => sum + item.value, 0))

const render = () => {
  if (!chart) return
  chart.setOption({
    color: props.data.map((item) => item.color),
    tooltip: {
      trigger: 'item',
      backgroundColor: '#ffffff',
      borderColor: '#E6E2D9',
      borderWidth: 1,
      padding: [9, 12],
      textStyle: { color: '#191917', fontSize: 12 },
      formatter: '{b}<br/>{c} 单 · {d}%',
    },
    legend: {
      orient: 'vertical',
      right: 2,
      top: 'middle',
      icon: 'circle',
      itemWidth: 7,
      itemHeight: 7,
      itemGap: 13,
      textStyle: { color: '#667085', fontSize: 11.5 },
      formatter: (name) => {
        const item = props.data.find((d) => d.name === name)
        return `${name}   ${item ? item.value : 0}`
      },
    },
    graphic: [
      {
        type: 'text',
        left: '27%',
        top: '43%',
        style: {
          text: String(total.value),
          fill: '#191917',
          font: '600 25px Inter, sans-serif',
          textAlign: 'center',
        },
      },
      {
        type: 'text',
        left: '27%',
        top: '55%',
        style: {
          text: '工单总数',
          fill: '#8F8B82',
          font: '11px Inter, sans-serif',
          textAlign: 'center',
        },
      },
    ],
    series: [
      {
        name: '工单状态',
        type: 'pie',
        center: ['32%', '50%'],
        radius: ['56%', '78%'],
        avoidLabelOverlap: true,
        label: { show: false },
        labelLine: { show: false },
        itemStyle: {
          borderColor: '#ffffff',
          borderWidth: 3,
          borderRadius: 4,
        },
        emphasis: {
          scaleSize: 5,
          itemStyle: { shadowBlur: 14, shadowColor: 'rgba(16,35,70,0.16)' },
        },
        data: props.data,
      },
    ],
  })
}

onMounted(() => {
  chart = echarts.init(el.value)
  render()
  ro = new ResizeObserver(() => chart && chart.resize())
  ro.observe(el.value)
})

watch(() => props.data, render, { deep: true })

onBeforeUnmount(() => {
  ro && ro.disconnect()
  chart && chart.dispose()
})
</script>

<template>
  <div ref="el" class="chart" :style="{ height: `${height}px` }"></div>
</template>

<style scoped>
.chart {
  width: 100%;
}
</style>
