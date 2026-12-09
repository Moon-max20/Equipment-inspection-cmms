<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  data: { type: Object, required: true },
  height: { type: Number, default: 260 },
})

const el = ref(null)
let chart
let ro

const render = () => {
  if (!chart) return
  chart.setOption({
    color: ['#1F1F1D'],
    grid: { left: 6, right: 14, top: 26, bottom: 4, containLabel: true },
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#ffffff',
      borderColor: '#E6E2D9',
      borderWidth: 1,
      padding: [9, 12],
      textStyle: { color: '#191917', fontSize: 12 },
      axisPointer: {
        type: 'line',
        lineStyle: { color: '#C9C2B4', type: 'dashed' },
      },
      formatter: (params) => {
        const item = params[0]
        return `${item.axisValue}<br/>新建工单&nbsp;&nbsp;<b>${item.value}</b>`
      },
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: props.data.labels,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#8F8B82', fontSize: 10.5, margin: 12 },
    },
    yAxis: {
      type: 'value',
      splitNumber: 4,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#8F8B82', fontSize: 10.5 },
      splitLine: { lineStyle: { color: '#EFECE5', type: 'dashed' } },
    },
    series: [
      {
        name: '工单量',
        type: 'line',
        smooth: 0.38,
        symbol: 'circle',
        symbolSize: 6,
        showSymbol: false,
        lineStyle: { width: 2.2, color: '#1F1F1D' },
        itemStyle: { color: '#1F1F1D', borderColor: '#fff', borderWidth: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(31, 31, 29, 0.10)' },
            { offset: 1, color: 'rgba(31, 31, 29, 0)' },
          ]),
        },
        data: props.data.created,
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
