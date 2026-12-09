<script setup>
import { computed, onMounted, ref } from 'vue'
import { Plus, Upload, Search, SlidersHorizontal, QrCode, ChevronRight } from 'lucide-vue-next'
import StatusBadge from '../components/StatusBadge.vue'
import { api } from '../api/http'
import { equipment as mockEquipment } from '../data/mock'

const keyword = ref('')
const category = ref('全部分类')
const status = ref('全部状态')
const equipmentData = ref(mockEquipment)

const categories = computed(() => ['全部分类', ...new Set(equipmentData.value.map((item) => item.category))])
const statuses = ['全部状态', '运行中', '待保养', '异常']

const filtered = computed(() =>
  equipmentData.value.filter((item) => {
    const matchKeyword =
      !keyword.value ||
      item.name.toLowerCase().includes(keyword.value.toLowerCase()) ||
      item.id.toLowerCase().includes(keyword.value.toLowerCase())
    const matchCategory = category.value === '全部分类' || item.category === category.value
    const matchStatus = status.value === '全部状态' || item.status === status.value
    return matchKeyword && matchCategory && matchStatus
  }),
)

const scoreColor = (score) => {
  if (score >= 90) return '#4F6B58'
  if (score >= 75) return '#4F6B58'
  if (score >= 65) return '#B08A3E'
  return '#A34B45'
}

const stats = computed(() => [
  { label: '设备总数', value: equipmentData.value.length, sub: '台' },
  { label: '运行中', value: equipmentData.value.filter((item) => item.status === '运行中').length, sub: '台' },
  { label: '待保养', value: equipmentData.value.filter((item) => item.status === '待保养').length, sub: '台' },
  { label: '异常', value: equipmentData.value.filter((item) => item.status === '异常').length, sub: '台' },
])

onMounted(async () => {
  try {
    const data = await api.get('/equipment')
    equipmentData.value = data.map((item) => ({
      ...item,
      id: item.code,
      score: item.healthScore,
      last: item.lastInspectionTime ? item.lastInspectionTime.slice(5, 16) : '—',
    }))
  } catch (e) {
    console.warn('equipment api fallback:', e.message)
  }
})
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">设备台账</h1>
        <p class="page-sub">设备档案、健康度与二维码管理</p>
      </div>
      <div class="actions">
        <button class="btn"><Upload :size="16" /> 导入台账</button>
        <button class="btn btn-primary"><Plus :size="16" /> 新增设备</button>
      </div>
    </div>

    <div class="stats card">
      <div v-for="(item, index) in stats" :key="item.label" class="stat">
        <span class="stat-label">{{ item.label }}</span>
        <strong class="mono">{{ item.value }}<small>{{ item.sub }}</small></strong>
        <i v-if="index < stats.length - 1"></i>
      </div>
    </div>

    <div class="filter card">
      <div class="search">
        <Search :size="16" />
        <input v-model="keyword" placeholder="搜索设备名称或编号" />
      </div>
      <select v-model="category" class="select">
        <option v-for="item in categories" :key="item">{{ item }}</option>
      </select>
      <select v-model="status" class="select">
        <option v-for="item in statuses" :key="item">{{ item }}</option>
      </select>
      <button class="btn"><SlidersHorizontal :size="15" /> 更多筛选</button>
      <span class="filter-count">共 {{ filtered.length }} 台设备</span>
    </div>

    <div class="card table-card">
      <div class="table-wrap">
        <table class="data">
          <thead>
            <tr>
              <th>设备编号</th>
              <th>设备名称</th>
              <th>分类</th>
              <th>位置</th>
              <th>负责人</th>
              <th>健康度</th>
              <th>状态</th>
              <th>最近巡检</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in filtered" :key="item.id">
              <td class="id mono">{{ item.id }}</td>
              <td class="name">{{ item.name }}</td>
              <td>{{ item.category }}</td>
              <td>{{ item.area }}</td>
              <td>{{ item.owner }}</td>
              <td>
                <div class="health">
                  <div class="progress">
                    <span :style="{ width: `${item.score}%`, background: scoreColor(item.score) }"></span>
                  </div>
                  <span class="mono" :style="{ color: scoreColor(item.score) }">{{ item.score }}</span>
                </div>
              </td>
              <td><StatusBadge :text="item.status" /></td>
              <td class="mono muted">{{ item.last }}</td>
              <td class="ops">
                <button class="mini-btn" title="二维码"><QrCode :size="15" /></button>
                <button class="mini-btn" title="详情"><ChevronRight :size="15" /></button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<style scoped>
.actions {
  display: flex;
  gap: 8px;
}

.stats {
  display: flex;
  align-items: stretch;
  padding: 6px 4px;
  margin-bottom: 14px;
}

.stat {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px 20px;
  position: relative;
}

.stat-label {
  color: var(--muted);
  font-size: 11.5px;
}

.stat strong {
  color: var(--ink);
  font-size: 22px;
  font-weight: 600;
  letter-spacing: -0.02em;
}

.stat small {
  margin-left: 4px;
  color: var(--muted);
  font-size: 11px;
  font-weight: 400;
}

.stat i {
  position: absolute;
  right: 0;
  top: 16px;
  bottom: 16px;
  width: 1px;
  background: var(--line);
}

.filter {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.search {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 280px;
  height: 38px;
  padding: 0 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  color: var(--muted);
  background: #FAF9F6;
}

.search input {
  flex: 1;
  min-width: 0;
  border: none;
  outline: none;
  background: transparent;
  font-size: 12.5px;
  color: var(--ink);
}

.filter-count {
  margin-left: auto;
  color: var(--muted);
  font-size: 11.5px;
  padding-right: 4px;
}

.table-card {
  padding: 4px 6px;
}

.id {
  color: #6b7a90;
  font-size: 12px;
}

.name {
  color: var(--ink);
  font-weight: 500;
}

.health {
  display: flex;
  align-items: center;
  gap: 9px;
  width: 132px;
}

.health .progress {
  flex: 1;
}

.health > span {
  width: 22px;
  text-align: right;
  font-size: 11.5px;
  font-weight: 600;
}

.ops {
  display: flex;
  align-items: center;
  gap: 4px;
  justify-content: flex-end;
}

.mini-btn {
  width: 30px;
  height: 30px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  border: 1px solid transparent;
  background: transparent;
  color: var(--muted);
  transition: all 0.15s ease;
}

.mini-btn:hover {
  color: var(--primary);
  background: var(--primary-soft);
  border-color: #dbe8fb;
}
</style>
