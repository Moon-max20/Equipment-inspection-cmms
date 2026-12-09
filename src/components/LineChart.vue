<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  labels: { type: Array, required: true },
  values: { type: Array, required: true },
  height: { type: Number, default: 230 },
  min: { type: Number, default: 80 },
  max: { type: Number, default: 100 },
})

const el = ref(null)
let chart
let ro

const render = () => {
  if (!chart) return
  chart.setOption({
    color: ['#1F1F1D'],
    grid: { left: 6, right: 14, top: 22, bottom: 4, containLabel: true },
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#E6E2D9',
      borderWidth: 1,
      padding: [9, 12],
      textStyle: { color: '#191917', fontSize: 12 },
      axisPointer: { type: 'line', lineStyle: { color: '#C9C2B4', type: 'dashed' } },
    },
    xAxis: {
      type: 'category',
      data: props.labels,
      boundaryGap: false,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#8F8B82', fontSize: 10.5, margin: 12 },
    },
    yAxis: {
      type: 'value',
      min: props.min,
      max: props.max,
      splitNumber: 4,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#8F8B82', fontSize: 10.5, formatter: '{value}%' },
      splitLine: { lineStyle: { color: '#EFECE5', type: 'dashed' } },
    },
    series: [
      {
        type: 'line',
        smooth: 0.35,
        symbol: 'circle',
        symbolSize: 6,
        showSymbol: false,
        lineStyle: { width: 2.4, color: '#1F1F1D' },
        itemStyle: { color: '#1F1F1D', borderColor: '#fff', borderWidth: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(31,31,29,0.10)' },
            { offset: 1, color: 'rgba(31,31,29,0)' },
          ]),
        },
        data: props.values,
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

watch(() => [props.labels, props.values], render, { deep: true })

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
