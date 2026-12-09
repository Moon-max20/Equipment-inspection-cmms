<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { Plus, Download, Search, SlidersHorizontal, Clock3, LayoutGrid, List, X, ArrowRight, Loader2 } from 'lucide-vue-next'
import StatusBadge from '../components/StatusBadge.vue'
import { api } from '../api/http'
import { orderColumns as mockColumns, workOrders as mockOrders } from '../data/mock'

const keyword = ref('')
const priority = ref('全部优先级')
const view = ref('board')
const remoteBoard = ref(null)

const detail = ref(null)
const traces = ref([])
const tracesLoading = ref(false)
const createOpen = ref(false)
const submitting = ref(false)
const toast = ref(null)
let toastTimer = null

const priorities = ['全部优先级', '紧急', '高', '中', '低']

const statusLabel = {
  pending: '待分配',
  accepted: '待接单',
  processing: '处理中',
  review: '待验收',
  rejected: '驳回',
  done: '已完成',
  cancelled: '已取消',
}

/** 七态状态机允许的操作（与后端 ALLOWED 保持一致） */
const transitions = {
  待分配: [
    { to: '待接单', label: '接单' },
    { to: '已取消', label: '取消', danger: true },
  ],
  待接单: [
    { to: '处理中', label: '开始处理' },
    { to: '已取消', label: '取消', danger: true },
  ],
  处理中: [
    { to: '待验收', label: '提交验收' },
    { to: '已取消', label: '取消', danger: true },
  ],
  待验收: [
    { to: '已完成', label: '验收通过' },
    { to: '驳回', label: '驳回', danger: true },
    { to: '已取消', label: '取消', danger: true },
  ],
  驳回: [
    { to: '处理中', label: '重新处理' },
    { to: '已取消', label: '取消', danger: true },
  ],
}

const createForm = ref({ title: '', deviceCode: '', priority: '中', slaMinutes: 240 })

const avatarText = (name) => (!name || name === '待分配' ? '?' : name.slice(0, 1))

const slaText = (value) => {
  if (!value) return '—'
  const due = new Date(String(value).replace(' ', 'T'))
  if (Number.isNaN(due.getTime())) return value
  const minutes = Math.floor((due.getTime() - Date.now()) / 60000)
  if (minutes <= 0) return '已超时'
  return `剩余 ${Math.floor(minutes / 60)}h ${String(minutes % 60).padStart(2, '0')}m`
}

const mapOrder = (order) => {
  const statusText = statusLabel[order.status] || order.status
  return {
    dbId: order.id,
    id: order.code || order.id,
    title: order.title,
    device: order.deviceCode || order.device,
    priority: order.priority,
    status: order.status,
    statusText,
    owner: order.owner,
    sla: order.sla || slaText(order.slaDueTime),
    slaEscalated: order.slaEscalated === 1,
  }
}

const matches = (order) => {
  const text = `${order.title} ${order.id}`.toLowerCase()
  return (
    (!keyword.value || text.includes(keyword.value.toLowerCase())) &&
    (priority.value === '全部优先级' || order.priority === priority.value)
  )
}

const columns = computed(() => {
  if (remoteBoard.value) {
    return remoteBoard.value.map((col) => {
      const orders = (col.orders || []).map(mapOrder).filter(matches)
      return { ...col, orders, count: orders.length }
    })
  }
  return mockColumns.map((col) => {
    const orders = mockOrders.filter((order) => order.status === col.key).map(mapOrder).filter(matches)
    return { ...col, orders, count: orders.length }
  })
})

const filtered = computed(() => columns.value.flatMap((col) => col.orders))

const availableActions = computed(() => (detail.value ? transitions[detail.value.statusText] || [] : []))

const showToast = (title, text) => {
  toast.value = { title, text }
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => { toast.value = null }, 4000)
}

const refresh = async () => {
  try {
    remoteBoard.value = await api.get('/work-orders/board')
  } catch (e) {
    console.warn('work-orders api fallback:', e.message)
  }
}

const loadTraces = async (id) => {
  traces.value = []
  tracesLoading.value = true
  try {
    traces.value = await api.get(`/work-orders/${id}/traces`)
  } catch (e) {
    console.warn('加载轨迹失败:', e.message)
  } finally {
    tracesLoading.value = false
  }
}

const openDetail = async (order) => {
  detail.value = order
  if (order.dbId) await loadTraces(order.dbId)
}

const changeStatus = async (action) => {
  if (!detail.value?.dbId || submitting.value) return
  submitting.value = true
  try {
    await api.patch(`/work-orders/${detail.value.dbId}/status`, { toStatus: action.to })
    showToast('操作成功', `工单已流转到「${action.to}」`)
    await refresh()
    const latest = filtered.value.find((item) => item.dbId === detail.value.dbId)
    if (latest) detail.value = latest
    await loadTraces(detail.value.dbId)
  } catch (e) {
    showToast('操作失败', e.message)
  } finally {
    submitting.value = false
  }
}

const createOrder = async () => {
  if (!createForm.value.title.trim()) {
    showToast('提示', '请填写工单标题')
    return
  }
  submitting.value = true
  try {
    await api.post('/work-orders', {
      ...createForm.value,
      slaMinutes: Number(createForm.value.slaMinutes) || 240,
    })
    showToast('创建成功', '新工单已进入「待分配」')
    createOpen.value = false
    createForm.value = { title: '', deviceCode: '', priority: '中', slaMinutes: 240 }
    await refresh()
  } catch (e) {
    showToast('创建失败', e.message)
  } finally {
    submitting.value = false
  }
}

const exportCsv = () => {
  const header = ['工单号', '标题', '设备', '优先级', '状态', '负责人', 'SLA']
  const rows = filtered.value.map((order) => [
    order.id,
    order.title,
    order.device,
    order.priority,
    order.statusText,
    order.owner,
    order.sla,
  ])
  const csv = '﻿' + [header, ...rows]
    .map((row) => row.map((cell) => `"${String(cell ?? '').replace(/"/g, '""')}"`).join(','))
    .join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `工单列表-${new Date().toISOString().slice(0, 10)}.csv`
  link.click()
  URL.revokeObjectURL(url)
}

/** 其他端（SSE）改了工单后，刷新看板和当前详情 */
const handleRemoteUpdate = async () => {
  await refresh()
  if (detail.value?.dbId) {
    const latest = filtered.value.find((item) => item.dbId === detail.value.dbId)
    if (latest) detail.value = latest
    await loadTraces(detail.value.dbId)
  }
}

onMounted(async () => {
  await refresh()
  window.addEventListener('zhiwei:work-order-update', handleRemoteUpdate)
})

onBeforeUnmount(() => {
  window.removeEventListener('zhiwei:work-order-update', handleRemoteUpdate)
  clearTimeout(toastTimer)
})
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1 class="page-title">工单中心</h1>
        <p class="page-sub">七态工单流转与 SLA 时限跟踪</p>
      </div>
      <div class="actions">
        <button class="btn" @click="exportCsv"><Download :size="16" /> 导出</button>
        <button class="btn btn-primary" @click="createOpen = true"><Plus :size="16" /> 新建工单</button>
      </div>
    </div>

    <div class="filter card">
      <div class="search">
        <Search :size="16" />
        <input v-model="keyword" placeholder="搜索工单标题或编号" />
      </div>
      <select v-model="priority" class="select">
        <option v-for="item in priorities" :key="item">{{ item }}</option>
      </select>
      <button class="btn"><SlidersHorizontal :size="15" /> 筛选</button>

      <div class="view-switch">
        <button :class="{ active: view === 'board' }" @click="view = 'board'"><LayoutGrid :size="15" /> 看板</button>
        <button :class="{ active: view === 'list' }" @click="view = 'list'"><List :size="15" /> 列表</button>
      </div>
    </div>

    <div v-if="view === 'board'" class="board">
      <section v-for="col in columns" :key="col.key" class="column">
        <div class="column-head">
          <div class="column-title">
            <span class="dot" :style="{ background: col.color }"></span>
            <strong>{{ col.name }}</strong>
            <span class="count">{{ col.orders.length }}</span>
          </div>
          <button class="col-add" title="新建"><Plus :size="14" /></button>
        </div>

        <div class="cards">
          <article v-for="order in col.orders" :key="order.id" class="order-card" @click="openDetail(order)">
            <div class="order-top">
              <span class="order-id mono">{{ order.id }}</span>
              <span class="order-tags">
                <span v-if="order.slaEscalated" class="esc-tag">SLA已升级</span>
                <StatusBadge :text="order.priority" />
              </span>
            </div>
            <h3>{{ order.title }}</h3>
            <div class="order-device">{{ order.device }}</div>
            <div class="order-foot">
              <div class="owner">
                <span class="owner-avatar" :class="{ unassigned: order.owner === '待分配' }">{{ avatarText(order.owner) }}</span>
                <span>{{ order.owner }}</span>
              </div>
              <span class="sla" :class="{ risk: order.sla.includes('0h') }"><Clock3 :size="12" /> {{ order.sla }}</span>
            </div>
          </article>

          <button v-if="col.orders.length === 0" class="empty" @click="createOpen = true">
            <Plus :size="15" /> 暂无工单
          </button>
        </div>
      </section>
    </div>

    <div v-else class="card list-view">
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
              <th>SLA</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="order in filtered" :key="order.id" class="clickable" @click="openDetail(order)">
              <td class="mono id">{{ order.id }}</td>
              <td class="title">{{ order.title }}</td>
              <td>{{ order.device }}</td>
              <td><StatusBadge :text="order.priority" /></td>
              <td><StatusBadge :text="statusLabel[order.status] || order.status" /></td>
              <td>{{ order.owner }}</td>
              <td class="mono">{{ order.sla }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div class="board-foot card">
      <span>共 {{ filtered.length }} 张工单</span>
      <span class="muted">点击工单卡片可流转状态、查看流转轨迹</span>
    </div>

    <!-- 工单详情：状态流转 + 轨迹时间线 -->
    <div v-if="detail" class="modal-mask" @click.self="detail = null">
      <div class="modal">
        <div class="modal-head">
          <div class="modal-heading">
            <span class="mono modal-code">{{ detail.id }}</span>
            <h2>{{ detail.title }}</h2>
          </div>
          <button class="modal-close" @click="detail = null"><X :size="18" /></button>
        </div>

        <div class="modal-meta">
          <div><span>设备</span><strong>{{ detail.device || '—' }}</strong></div>
          <div><span>状态</span><StatusBadge :text="detail.statusText" /></div>
          <div><span>优先级</span><StatusBadge :text="detail.priority" /></div>
          <div><span>负责人</span><strong>{{ detail.owner }}</strong></div>
          <div><span>SLA</span><strong>{{ detail.sla }}</strong></div>
          <div><span>SLA 升级</span><strong>{{ detail.slaEscalated ? '已自动升级' : '未触发' }}</strong></div>
        </div>

        <div class="modal-actions">
          <button
            v-for="action in availableActions"
            :key="action.to"
            class="btn"
            :class="action.danger ? 'btn-danger' : 'btn-primary'"
            :disabled="submitting || !detail.dbId"
            @click="changeStatus(action)"
          >
            <ArrowRight :size="15" /> {{ action.label }}
          </button>
          <span v-if="!detail.dbId" class="modal-hint">演示数据不支持流转，请使用后端真实数据</span>
          <span v-else-if="availableActions.length === 0" class="modal-hint">该状态已结束，没有可执行的流转操作</span>
        </div>

        <div class="timeline-block">
          <h3>流转轨迹</h3>
          <div v-if="tracesLoading" class="timeline-empty">加载中…</div>
          <div v-else-if="traces.length === 0" class="timeline-empty">暂无流转记录</div>
          <div v-else class="timeline">
            <div v-for="trace in traces" :key="trace.id" class="tl-item">
              <span class="tl-dot" :class="{ system: trace.operator === '系统' }"></span>
              <div class="tl-body">
                <div class="tl-title">
                  <template v-if="trace.fromStatus === trace.toStatus">SLA 超时自动升级</template>
                  <template v-else>
                    {{ trace.fromStatus }} <ArrowRight :size="12" /> {{ trace.toStatus }}
                  </template>
                </div>
                <div class="tl-meta">{{ trace.operator }} · {{ trace.createdAt }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 新建工单 -->
    <div v-if="createOpen" class="modal-mask" @click.self="createOpen = false">
      <div class="modal modal-sm">
        <div class="modal-head">
          <div class="modal-heading">
            <h2>新建工单</h2>
          </div>
          <button class="modal-close" @click="createOpen = false"><X :size="18" /></button>
        </div>

        <div class="form">
          <label>
            <span>工单标题</span>
            <input v-model="createForm.title" placeholder="如：空压机异响排查" />
          </label>
          <label>
            <span>设备编号</span>
            <input v-model="createForm.deviceCode" placeholder="如：EQ-1088" />
          </label>
          <div class="form-row">
            <label>
              <span>优先级</span>
              <select v-model="createForm.priority">
                <option v-for="item in ['紧急', '高', '中', '低']" :key="item">{{ item }}</option>
              </select>
            </label>
            <label>
              <span>SLA（分钟）</span>
              <input v-model.number="createForm.slaMinutes" type="number" min="30" step="30" />
            </label>
          </div>
        </div>

        <div class="modal-actions end">
          <button class="btn" @click="createOpen = false">取消</button>
          <button class="btn btn-primary" :disabled="submitting" @click="createOrder">
            <Loader2 v-if="submitting" :size="15" class="spin" /> 创建工单
          </button>
        </div>
      </div>
    </div>

    <transition name="toast">
      <div v-if="toast" class="toast" @click="toast = null">
        <strong>{{ toast.title }}</strong>
        <span>{{ toast.text }}</span>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.actions {
  display: flex;
  gap: 8px;
}

.filter {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  margin-bottom: 16px;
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

.view-switch {
  margin-left: auto;
  display: inline-flex;
  padding: 3px;
  border-radius: 9px;
  background: #f2f5fa;
  border: 1px solid var(--line);
}

.view-switch button {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 30px;
  padding: 0 11px;
  border: none;
  border-radius: 7px;
  background: transparent;
  color: var(--muted);
  font-size: 12px;
}

.view-switch button.active {
  background: #fff;
  color: var(--ink);
  box-shadow: 0 1px 3px rgba(24, 22, 18, 0.1);
}

.board {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
  align-items: flex-start;
}

.column {
  width: 272px;
  flex: none;
  background: #f7f9fc;
  border: 1px solid #e9eef6;
  border-radius: 14px;
  padding: 10px;
  min-height: 300px;
}

.column-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 4px 4px 10px;
}

.column-title {
  display: flex;
  align-items: center;
  gap: 7px;
}

.column-title .dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
}

.column-title strong {
  color: var(--ink-2);
  font-size: 12.5px;
  font-weight: 600;
}

.count {
  min-width: 20px;
  height: 19px;
  padding: 0 6px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  background: #e9eef6;
  color: #6b7a90;
  font-size: 10.5px;
  font-weight: 600;
}

.col-add {
  width: 26px;
  height: 26px;
  display: grid;
  place-items: center;
  border: none;
  border-radius: 7px;
  background: transparent;
  color: #8F8B82;
}

.col-add:hover {
  background: #e9eef6;
  color: var(--ink);
}

.cards {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.order-card {
  background: #fff;
  border: 1px solid #e8edf5;
  border-radius: 11px;
  padding: 11px 12px 10px;
  box-shadow: 0 2px 5px rgba(24, 22, 18, 0.03);
  transition: all 0.18s ease;
  cursor: pointer;
}

.order-card:hover {
  border-color: #cfdcf0;
  box-shadow: 0 8px 20px -14px rgba(24, 22, 18, 0.45);
  transform: translateY(-1px);
}

.order-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.order-id {
  color: #8F8B82;
  font-size: 10.5px;
}

.order-card h3 {
  margin: 8px 0 4px;
  color: var(--ink);
  font-size: 12.5px;
  font-weight: 550;
  line-height: 1.45;
}

.order-device {
  color: var(--muted);
  font-size: 11px;
}

.order-foot {
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  min-width: 0;
}

.owner {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--ink-2);
  font-size: 11px;
  flex: 1;
  min-width: 0;
  white-space: nowrap;
}

.owner > span:last-child {
  overflow: hidden;
  text-overflow: ellipsis;
}

.owner-avatar {
  width: 21px;
  height: 21px;
  border-radius: 6px;
  display: grid;
  place-items: center;
  background: #F5EFE7;
  color: #8A6A4F;
  font-size: 10px;
  font-weight: 600;
  flex: none;
}

.owner-avatar.unassigned {
  background: #F1EFEA;
  color: #8F8B82;
}

.sla {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  flex: none;
  white-space: nowrap;
  color: #8A6A3E;
  background: #F6F1E9;
  border-radius: 6px;
  padding: 3px 6px;
  font-size: 10px;
}

.sla.risk {
  color: #8F3F3A;
  background: #F7EDEA;
}

.empty {
  width: 100%;
  min-height: 74px;
  border: 1px dashed #D8D3C7;
  border-radius: 10px;
  background: transparent;
  color: #8F8B82;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 11.5px;
}

.empty:hover {
  color: var(--primary);
  border-color: #bdd4f2;
  background: #fbfdff;
}

.list-view {
  padding: 4px 6px;
}

.list-view .id {
  color: #6b7a90;
  font-size: 12px;
}

.list-view .title {
  color: var(--ink);
  font-weight: 500;
}

.board-foot {
  margin-top: 12px;
  padding: 10px 14px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 11.5px;
  color: var(--ink-2);
}

@media (max-width: 720px) {
  .view-switch {
    margin-left: 0;
  }

  .search {
    width: 100%;
  }
}

/* ---------- 工单卡片升级标记 ---------- */
.order-tags {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  flex: none;
}

.esc-tag {
  padding: 2px 5px;
  border-radius: 5px;
  background: #F7EDEA;
  color: #A34B45;
  font-size: 9.5px;
  font-weight: 600;
  white-space: nowrap;
}

.clickable {
  cursor: pointer;
}

.clickable:hover td {
  background: #FAF9F6;
}

/* ---------- 弹窗 ---------- */
.modal-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  padding: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(24, 22, 18, 0.44);
  backdrop-filter: blur(2px);
}

.modal {
  width: 580px;
  max-width: 100%;
  max-height: 88vh;
  overflow-y: auto;
  background: #fff;
  border-radius: 16px;
  border: 1px solid var(--line);
  padding: 20px 22px 22px;
  box-shadow: 0 30px 70px -30px rgba(0, 0, 0, 0.55);
}

.modal-sm {
  width: 460px;
}

.modal-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--line);
}

.modal-heading {
  min-width: 0;
}

.modal-code {
  font-size: 11px;
  color: #8F8B82;
}

.modal-heading h2 {
  margin: 4px 0 0;
  font-size: 17px;
  font-weight: 600;
  color: var(--ink);
  line-height: 1.35;
}

.modal-close {
  flex: none;
  width: 30px;
  height: 30px;
  display: grid;
  place-items: center;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: #fff;
  color: var(--muted);
}

.modal-close:hover {
  color: var(--ink);
  background: #FAF9F6;
}

.modal-meta {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  padding: 16px 0;
}

.modal-meta > div {
  display: flex;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}

.modal-meta span {
  font-size: 10.5px;
  color: var(--muted);
}

.modal-meta strong {
  font-size: 12.5px;
  color: var(--ink);
  font-weight: 550;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.modal-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  padding: 12px;
  border-radius: 12px;
  background: #FAF9F6;
  border: 1px solid var(--line);
}

.modal-actions.end {
  justify-content: flex-end;
  background: transparent;
  border: none;
  padding: 16px 0 0;
  margin-top: 4px;
  border-top: 1px solid var(--line);
  border-radius: 0;
}

.modal-hint {
  font-size: 11px;
  color: #A9A294;
}

.btn-danger {
  color: #A34B45;
  border-color: #E7CFCB;
  background: #FCF7F6;
}

.btn-danger:hover {
  color: #8F3F3A;
  background: #F7EDEA;
}

/* ---------- 轨迹时间线 ---------- */
.timeline-block {
  margin-top: 18px;
}

.timeline-block h3 {
  margin: 0 0 12px;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--ink-2);
}

.timeline {
  display: flex;
  flex-direction: column;
  gap: 0;
  padding-left: 3px;
}

.tl-item {
  position: relative;
  display: flex;
  gap: 12px;
  padding: 0 0 16px 14px;
  border-left: 1px solid #E6DFD2;
}

.tl-item:last-child {
  border-left-color: transparent;
  padding-bottom: 0;
}

.tl-dot {
  position: absolute;
  left: -4px;
  top: 4px;
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--primary-2);
  box-shadow: 0 0 0 3px #fff;
}

.tl-dot.system {
  background: var(--red);
}

.tl-title {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 550;
  color: var(--ink);
}

.tl-meta {
  margin-top: 2px;
  font-size: 10.5px;
  color: #A9A294;
}

.timeline-empty {
  padding: 14px;
  text-align: center;
  font-size: 11.5px;
  color: #A9A294;
  background: #FAF9F6;
  border-radius: 10px;
}

/* ---------- 新建表单 ---------- */
.form {
  display: flex;
  flex-direction: column;
  gap: 13px;
  padding: 16px 0 4px;
}

.form label {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 11.5px;
  color: var(--ink-2);
}

.form input,
.form select {
  height: 38px;
  padding: 0 11px;
  border: 1px solid var(--line);
  border-radius: 9px;
  background: #FAF9F6;
  color: var(--ink);
  font-size: 12.5px;
  outline: none;
}

.form input:focus,
.form select:focus {
  border-color: var(--primary-2);
  background: #fff;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.spin {
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* ---------- 轻提示 ---------- */
.toast {
  position: fixed;
  right: 26px;
  bottom: 26px;
  z-index: 120;
  max-width: 340px;
  padding: 12px 15px;
  display: flex;
  flex-direction: column;
  gap: 3px;
  background: #1B1A17;
  color: #F4F1EA;
  border-radius: 12px;
  box-shadow: 0 20px 40px -18px rgba(0, 0, 0, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.1);
  cursor: pointer;
}

.toast strong {
  font-size: 12.5px;
}

.toast span {
  font-size: 11.5px;
  line-height: 1.5;
  color: #BDB7AA;
}

.toast-enter-active,
.toast-leave-active {
  transition: all 0.22s ease;
}

.toast-enter-from,
.toast-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

@media (max-width: 720px) {
  .modal-meta {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .modal-mask {
    padding: 12px;
  }
}
</style>
