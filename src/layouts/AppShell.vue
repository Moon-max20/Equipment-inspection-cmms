<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  LayoutDashboard,
  Boxes,
  ClipboardCheck,
  Wrench,
  Package,
  BarChart3,
  Settings,
  Search,
  Bell,
  ChevronDown,
  Activity,
  CircleCheck,
  LogOut,
} from 'lucide-vue-next'
import { api, clearSession, getToken, getUser } from '../api/http'

const route = useRoute()
const router = useRouter()
const user = ref(getUser() || { realName: '李星宇', role: 'ADMIN' })
const initial = computed(() => (user.value.realName || user.value.username || '李').slice(0, 1))
const roleText = computed(() => (user.value.role === 'ADMIN' ? '管理员' : user.value.role || '管理员'))
const logout = () => {
  clearSession()
  router.replace('/login')
}

/* ---------------- 通知中心 ---------------- */
const notifications = ref([])
const unread = ref(0)
const panelOpen = ref(false)
const toast = ref(null)
let eventSource = null
let toastTimer = null

const typeLabel = { SLA: '超时', WORK_ORDER: '工单', SYSTEM: '系统' }

const formatTime = (value) => {
  if (!value) return ''
  const date = new Date(String(value).replace(' ', 'T'))
  if (Number.isNaN(date.getTime())) return value
  const diff = Date.now() - date.getTime()
  if (diff < 60_000) return '刚刚'
  if (diff < 3_600_000) return `${Math.floor(diff / 60_000)} 分钟前`
  if (diff < 86_400_000) return `${Math.floor(diff / 3_600_000)} 小时前`
  const pad = (n) => String(n).padStart(2, '0')
  return `${date.getMonth() + 1}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}`
}

const loadNotifications = async () => {
  try {
    const [list, count] = await Promise.all([
      api.get('/notifications?limit=20'),
      api.get('/notifications/unread-count'),
    ])
    notifications.value = list || []
    unread.value = count || 0
  } catch (e) {
    console.warn('加载通知失败:', e.message)
  }
}

const togglePanel = async () => {
  panelOpen.value = !panelOpen.value
  if (panelOpen.value) await loadNotifications()
}

const markRead = async (item) => {
  if (item.readFlag !== 0) return
  try {
    await api.patch(`/notifications/${item.id}/read`)
    item.readFlag = 1
    unread.value = Math.max(0, unread.value - 1)
  } catch (e) {
    console.warn('标记已读失败:', e.message)
  }
}

const markAllRead = async () => {
  if (unread.value === 0) return
  try {
    await api.patch('/notifications/read-all')
    notifications.value.forEach((item) => { item.readFlag = 1 })
    unread.value = 0
  } catch (e) {
    console.warn('全部已读失败:', e.message)
  }
}

const showToast = (title, content) => {
  toast.value = { title, content }
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => { toast.value = null }, 4500)
}

const connectSse = () => {
  const token = getToken()
  if (!token) return
  // EventSource 不能自定义请求头，token 通过查询参数传递（后端 JwtInterceptor 已支持）
  eventSource = new EventSource(`/api/notifications/stream?token=${encodeURIComponent(token)}`)

  eventSource.addEventListener('notification', (event) => {
    try {
      const data = JSON.parse(event.data)
      notifications.value.unshift(data)
      if (notifications.value.length > 20) notifications.value.pop()
      unread.value += 1
      showToast(data.title, data.content)
    } catch (e) {
      console.warn('解析通知失败:', e.message)
    }
  })

  // 工单状态变化时，通知工单页面刷新看板
  eventSource.addEventListener('work-order-update', () => {
    window.dispatchEvent(new CustomEvent('zhiwei:work-order-update'))
  })

  eventSource.onerror = () => {
    // EventSource 会自动重连，这里不主动关闭
  }
}

onMounted(() => {
  loadNotifications()
  connectSse()
})

onBeforeUnmount(() => {
  eventSource?.close()
  eventSource = null
  clearTimeout(toastTimer)
})

const nav = [
  {
    label: '概览',
    items: [{ to: '/', name: '工作台', icon: LayoutDashboard }],
  },
  {
    label: '资产',
    items: [
      { to: '/equipment', name: '设备台账', icon: Boxes },
      { to: '/inspections', name: '巡检管理', icon: ClipboardCheck },
    ],
  },
  {
    label: '运维',
    items: [
      { to: '/workorders', name: '工单中心', icon: Wrench },
      { to: '/inventory', name: '备件库存', icon: Package },
    ],
  },
  {
    label: '洞察',
    items: [{ to: '/reports', name: '报表分析', icon: BarChart3 }],
  },
]

const title = computed(() => route.meta.title || '工作台')
const sub = computed(() => route.meta.sub || '')
</script>

<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">
          <svg viewBox="0 0 32 32" fill="none" aria-hidden="true">
            <path d="M16 3.5 27 9.6v12.8L16 28.5 5 22.4V9.6L16 3.5Z" stroke="currentColor" stroke-width="1.6" />
            <path d="M10.5 17.2h3.1l1.7-4.1 2.2 7 1.6-2.9h2.4" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </div>
        <div class="brand-text">
          <strong>智维云</strong>
          <span>FIELD OPS OS</span>
        </div>
      </div>

      <nav class="nav">
        <div v-for="group in nav" :key="group.label" class="nav-group">
          <div class="nav-label">{{ group.label }}</div>
          <router-link
            v-for="item in group.items"
            :key="item.to"
            :to="item.to"
            class="nav-item"
            :class="{ 'is-active': route.path === item.to }"
          >
            <component :is="item.icon" :size="18" :stroke-width="1.7" />
            <span>{{ item.name }}</span>
          </router-link>
        </div>
      </nav>

      <div class="sidebar-foot">
        <div class="system-card">
          <div class="system-row">
            <Activity :size="15" />
            <span>系统运行正常</span>
          </div>
          <div class="system-meta">99.98% 可用性 · 12 服务在线</div>
        </div>

        <router-link to="/settings" class="nav-item settings-item" active-class="is-active">
          <Settings :size="18" :stroke-width="1.7" />
          <span>系统设置</span>
        </router-link>

        <div class="user-card">
          <div class="avatar">{{ initial }}</div>
          <div class="user-meta">
            <strong>{{ user.realName || user.username }}</strong>
            <span>{{ roleText }}</span>
          </div>
          <ChevronDown :size="15" class="muted-icon" />
        </div>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="crumb">
          <span class="crumb-root">智维云</span>
          <span class="crumb-sep">/</span>
          <span class="crumb-current">{{ title }}</span>
          <span v-if="sub" class="crumb-sub">{{ sub }}</span>
        </div>

        <div class="top-actions">
          <div class="search">
            <Search :size="16" />
            <input placeholder="搜索设备、工单、备件…" />
            <kbd>Ctrl K</kbd>
          </div>
          <div class="notify">
            <button class="icon-btn bell" aria-label="通知" @click="togglePanel">
              <Bell :size="18" :stroke-width="1.7" />
              <span v-if="unread > 0" class="bell-badge">{{ unread > 99 ? '99+' : unread }}</span>
            </button>

            <div v-if="panelOpen" class="notify-panel">
              <div class="notify-head">
                <strong>通知中心</strong>
                <button class="notify-link" :disabled="unread === 0" @click="markAllRead">全部已读</button>
              </div>
              <div class="notify-list">
                <button
                  v-for="item in notifications"
                  :key="item.id"
                  class="notify-item"
                  :class="{ unread: item.readFlag === 0 }"
                  @click="markRead(item)"
                >
                  <div class="notify-title">
                    <span class="notify-type" :class="(item.type || 'SYSTEM').toLowerCase()">{{ typeLabel[item.type] || '通知' }}</span>
                    <span class="notify-text">{{ item.title }}</span>
                  </div>
                  <p>{{ item.content }}</p>
                  <time>{{ formatTime(item.createdAt) }}</time>
                </button>
                <div v-if="notifications.length === 0" class="notify-empty">暂无通知</div>
              </div>
            </div>
          </div>
          <button class="icon-btn" title="退出登录" @click="logout">
            <LogOut :size="17" :stroke-width="1.7" />
          </button>
          <div class="top-user">
            <div class="avatar sm">{{ initial }}</div>
            <div class="top-user-meta">
              <strong>{{ user.realName || user.username }}</strong>
              <span><CircleCheck :size="12" /> {{ roleText }}</span>
            </div>
          </div>
        </div>
      </header>

      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>

    <div v-if="panelOpen" class="notify-mask" @click="panelOpen = false"></div>

    <transition name="toast">
      <div v-if="toast" class="toast" @click="toast = null">
        <strong>{{ toast.title }}</strong>
        <span>{{ toast.content }}</span>
      </div>
    </transition>
  </div>
</template>

<style scoped>
.shell {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 248px;
  flex: none;
  background:
    radial-gradient(900px 500px at -10% -10%, rgba(166, 124, 82, 0.10), transparent 60%),
    linear-gradient(180deg, #111110 0%, #171714 55%, #111110 100%);
  color: #C9C4B9;
  display: flex;
  flex-direction: column;
  padding: 22px 14px 16px;
  position: sticky;
  top: 0;
  height: 100vh;
  overflow-y: auto;
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 4px 10px 22px;
}

.brand-mark {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  color: #D8B98F;
  background: rgba(166, 124, 82, 0.14);
  border: 1px solid rgba(201, 168, 127, 0.30);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.12);
}

.brand-mark svg {
  width: 24px;
  height: 24px;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.brand-text strong {
  color: #f4f8ff;
  font-size: 16px;
  letter-spacing: 0.08em;
}

.brand-text span {
  margin-top: 3px;
  color: #6E6A62;
  font-size: 8px;
  letter-spacing: 0.24em;
}

.nav {
  flex: 1;
}

.nav-group {
  margin-bottom: 18px;
}

.nav-label {
  padding: 0 12px 8px;
  color: #5E5A52;
  font-size: 10px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 11px;
  height: 42px;
  padding: 0 12px;
  border-radius: 10px;
  color: #98948A;
  font-size: 13.5px;
  border: 1px solid transparent;
  transition: all 0.18s ease;
  margin-bottom: 2px;
}

.nav-item:hover {
  color: #FFFFFF;
  background: rgba(255, 255, 255, 0.05);
}

.nav-item.is-active {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.07);
  border-color: rgba(255, 255, 255, 0.10);
  box-shadow: inset 2px 0 0 #C9A87F;
}

.sidebar-foot {
  padding-top: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.07);
}

.system-card {
  padding: 11px 12px;
  border-radius: 11px;
  background: rgba(255, 255, 255, 0.035);
  border: 1px solid rgba(255, 255, 255, 0.06);
  margin-bottom: 10px;
}

.system-row {
  display: flex;
  align-items: center;
  gap: 7px;
  color: #B9C4B7;
  font-size: 12px;
}

.system-row :deep(svg) {
  color: #7FA08A;
}

.system-meta {
  margin-top: 4px;
  color: #6E6A62;
  font-size: 10.5px;
}

.settings-item {
  margin-bottom: 10px;
}

.user-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 10px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  background: linear-gradient(145deg, #2A2A27, #1b3f70);
  color: #E9E3D8;
  font-size: 14px;
  font-weight: 600;
  border: 1px solid rgba(255, 255, 255, 0.16);
  flex: none;
}

.avatar.sm {
  width: 32px;
  height: 32px;
  border-radius: 9px;
  font-size: 12px;
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
  flex: 1;
}

.user-meta strong {
  color: #F4F1EA;
  font-size: 12.5px;
  font-weight: 600;
}

.user-meta span {
  color: #8A867C;
  font-size: 10.5px;
}

.muted-icon {
  color: #6E6A62;
}

.main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.topbar {
  height: 72px;
  flex: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 0 28px;
  background: rgba(244, 242, 237, 0.86);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid var(--line);
  position: sticky;
  top: 0;
  z-index: 20;
}

.crumb {
  display: flex;
  align-items: baseline;
  gap: 8px;
  min-width: 0;
}

.crumb-root {
  color: var(--muted);
  font-size: 12.5px;
}

.crumb-sep {
  color: #c3ccd9;
}

.crumb-current {
  color: var(--ink);
  font-size: 14px;
  font-weight: 600;
}

.crumb-sub {
  margin-left: 4px;
  color: var(--muted);
  font-size: 12px;
  white-space: nowrap;
}

.top-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 300px;
  height: 38px;
  padding: 0 10px 0 12px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: #FAF9F6;
  color: var(--muted);
}

.search input {
  border: none;
  outline: none;
  background: transparent;
  flex: 1;
  min-width: 0;
  font-size: 12.5px;
  color: var(--ink);
}

.search kbd {
  font-family: inherit;
  font-size: 10px;
  color: #8F8B82;
  border: 1px solid #e3e9f2;
  background: #fff;
  border-radius: 5px;
  padding: 2px 5px;
}

.bell {
  position: relative;
}

.notify {
  position: relative;
}

.bell-badge {
  position: absolute;
  top: 1px;
  right: 1px;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  border-radius: 9px;
  background: var(--red);
  color: #fff;
  font-size: 9.5px;
  font-weight: 600;
  line-height: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid #fff;
}

.notify-panel {
  position: absolute;
  top: calc(100% + 12px);
  right: 0;
  width: 366px;
  max-height: 470px;
  display: flex;
  flex-direction: column;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 14px;
  box-shadow: 0 22px 50px -24px rgba(24, 22, 18, 0.5);
  z-index: 60;
  overflow: hidden;
}

.notify-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 13px 14px 11px;
  border-bottom: 1px solid var(--line);
}

.notify-head strong {
  font-size: 13px;
  color: var(--ink);
}

.notify-link {
  border: none;
  background: transparent;
  color: var(--primary);
  font-size: 11.5px;
  padding: 0;
}

.notify-link:disabled {
  color: #B9B4A8;
}

.notify-list {
  overflow-y: auto;
  padding: 6px;
}

.notify-item {
  width: 100%;
  text-align: left;
  border: none;
  background: transparent;
  border-radius: 10px;
  padding: 9px 10px 10px;
  display: flex;
  flex-direction: column;
  gap: 3px;
  border-left: 2px solid transparent;
}

.notify-item:hover {
  background: #FAF9F6;
}

.notify-item.unread {
  background: #FCFAF6;
  border-left-color: var(--primary-2);
}

.notify-title {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
}

.notify-text {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notify-type {
  flex: none;
  font-size: 9.5px;
  padding: 1px 5px;
  border-radius: 5px;
  background: #F1EFEA;
  color: #8F8B82;
}

.notify-type.sla {
  background: #F7EDEA;
  color: #A34B45;
}

.notify-type.work_order {
  background: #F5EFE7;
  color: #8A6A4F;
}

.notify-item p {
  margin: 0;
  font-size: 11.5px;
  line-height: 1.55;
  color: var(--muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notify-item time {
  font-size: 10px;
  color: #A9A294;
}

.notify-empty {
  padding: 34px 0;
  text-align: center;
  font-size: 12px;
  color: #A9A294;
}

.notify-mask {
  position: fixed;
  inset: 0;
  z-index: 19;
}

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

.top-user {
  display: flex;
  align-items: center;
  gap: 9px;
  padding-left: 6px;
  border-left: 1px solid var(--line);
}

.top-user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.35;
}

.top-user-meta strong {
  font-size: 12.5px;
  color: var(--ink);
}

.top-user-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 10.5px;
  color: var(--muted);
}

.top-user-meta :deep(svg) {
  color: #4F6B58;
}

.content {
  flex: 1;
  min-width: 0;
}

.fade-enter-active,
.fade-leave-active {
  transition: transform 0.18s ease;
}

.fade-enter-from {
  transform: translateY(4px);
}

.fade-leave-to {
  transform: translateY(-2px);
}

@media (max-width: 1180px) {
  .search {
    width: 220px;
  }

  .crumb-sub {
    display: none;
  }
}

@media (max-width: 1024px) {
  .sidebar {
    width: 78px;
    padding: 18px 10px;
  }

  .brand {
    justify-content: center;
    padding: 2px 0 18px;
  }

  .brand-text,
  .nav-label,
  .nav-item span,
  .system-card,
  .user-meta,
  .muted-icon {
    display: none;
  }

  .nav-item {
    justify-content: center;
    padding: 0;
  }

  .system-card {
    display: none;
  }

  .user-card {
    justify-content: center;
    padding: 7px;
  }

  .topbar {
    padding: 0 18px;
  }
}

@media (max-width: 720px) {
  .search {
    display: none;
  }

  .top-user-meta {
    display: none;
  }

  .crumb-sub {
    display: none;
  }
}
</style>
