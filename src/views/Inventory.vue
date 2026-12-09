<script setup>
import { onMounted, ref } from 'vue'
import { Plus, Download, Search, Package, AlertTriangle, TrendingDown, Wallet } from 'lucide-vue-next'
import StatusBadge from '../components/StatusBadge.vue'
import { api } from '../api/http'
import { inventory as mockInventory } from '../data/mock'

const keyword = ref('')
const inventory = ref(mockInventory)

const stats = [
  { label: '备件品类', value: '128', unit: '种', icon: Package, tone: 'blue' },
  { label: '低库存预警', value: '6', unit: '项', icon: AlertTriangle, tone: 'red' },
  { label: '本月消耗', value: '342', unit: '件', icon: TrendingDown, tone: 'amber' },
  { label: '库存金额', value: '86,420', unit: '元', icon: Wallet, tone: 'green' },
]

const filtered = () =>
  inventory.value.filter((item) => !keyword.value || item.name.includes(keyword.value) || item.id.toLowerCase().includes(keyword.value.toLowerCase()))

onMounted(async () => {
  try {
    const data = await api.get('/inventory')
    inventory.value = data.map((item) => ({
      ...item,
      safety: item.safetyStock,
      price: Number(item.price),
    }))
  } catch (e) {
    console.warn('inventory api fallback:', e.message)
  }
})
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">备件库存</h1>
        <p class="page-sub">备件台账、安全库存与领用记录</p>
      </div>
      <div class="actions">
        <button class="btn"><Download :size="16" /> 导出</button>
        <button class="btn btn-primary"><Plus :size="16" /> 新增备件</button>
      </div>
    </div>

    <div class="inv-stats">
      <div v-for="item in stats" :key="item.label" class="inv-stat card">
        <div class="inv-icon" :class="`tone-${item.tone}`"><component :is="item.icon" :size="17" /></div>
        <div>
          <span>{{ item.label }}</span>
          <strong class="mono">{{ item.value }}<small>{{ item.unit }}</small></strong>
        </div>
      </div>
    </div>

    <div class="filter card">
      <div class="search">
        <Search :size="16" />
        <input v-model="keyword" placeholder="搜索备件名称或编号" />
      </div>
      <span class="filter-count">共 {{ filtered().length }} 项备件</span>
    </div>

    <div class="card table-card">
      <div class="table-wrap">
        <table class="data">
          <thead>
            <tr>
              <th>编号</th>
              <th>备件名称</th>
              <th>规格</th>
              <th>库存 / 安全库存</th>
              <th>库存水位</th>
              <th>单价</th>
              <th>状态</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in filtered()" :key="item.id" :class="{ low: item.status === '低库存' }">
              <td class="mono id">{{ item.id }}</td>
              <td class="name">{{ item.name }}</td>
              <td>{{ item.spec }}</td>
              <td class="mono">
                <b :class="{ danger: item.stock < item.safety }">{{ item.stock }}</b>
                <span class="muted"> / {{ item.safety }} {{ item.unit }}</span>
              </td>
              <td>
                <div class="stock-bar">
                  <div class="progress">
                    <span
                      :style="{
                        width: `${Math.min(100, (item.stock / item.safety) * 100)}%`,
                        background: item.stock < item.safety ? '#A34B45' : '#4F6B58',
                      }"
                    ></span>
                  </div>
                </div>
              </td>
              <td class="mono">¥{{ item.price }}</td>
              <td><StatusBadge :text="item.status" /></td>
              <td class="ops"><button class="mini-btn">领用</button></td>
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

.inv-stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 14px;
}

.inv-stat {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px 16px;
}

.inv-icon {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  flex: none;
}

.tone-blue { background: #F5EFE7; color: #8A6A4F; }
.tone-red { background: #F7EDEA; color: #8F3F3A; }
.tone-amber { background: #F6F1E9; color: #8A6A3E; }
.tone-green { background: #EEF2EE; color: #3F5B4C; }

.inv-stat span {
  display: block;
  color: var(--muted);
  font-size: 11px;
  margin-bottom: 3px;
}

.inv-stat strong {
  color: var(--ink);
  font-size: 20px;
  font-weight: 600;
  letter-spacing: -0.02em;
}

.inv-stat small {
  margin-left: 4px;
  color: var(--muted);
  font-size: 10.5px;
  font-weight: 400;
}

.filter {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  margin-bottom: 14px;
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

.danger {
  color: #8F3F3A;
}

.stock-bar {
  width: 110px;
}

.low {
  background: #fffafa;
}

.ops {
  text-align: right;
}

.mini-btn {
  height: 28px;
  padding: 0 10px;
  border: 1px solid var(--line);
  border-radius: 7px;
  background: #fff;
  color: var(--ink-2);
  font-size: 11px;
}

.mini-btn:hover {
  color: var(--primary);
  border-color: #bdd4f2;
}

@media (max-width: 1100px) {
  .inv-stats {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .inv-stats {
    grid-template-columns: 1fr;
  }
}
</style>
