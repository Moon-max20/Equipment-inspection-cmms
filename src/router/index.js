import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '../views/Dashboard.vue'
import Equipment from '../views/Equipment.vue'
import WorkOrders from '../views/WorkOrders.vue'
import Inspections from '../views/Inspections.vue'
import Inventory from '../views/Inventory.vue'
import Reports from '../views/Reports.vue'
import Settings from '../views/Settings.vue'
import Login from '../views/Login.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'dashboard',
      component: Dashboard,
      meta: { title: '工作台', sub: '设备运行、巡检与工单全景概览' },
    },
    {
      path: '/equipment',
      name: 'equipment',
      component: Equipment,
      meta: { title: '设备台账', sub: '设备档案、健康度与二维码管理' },
    },
    {
      path: '/workorders',
      name: 'workorders',
      component: WorkOrders,
      meta: { title: '工单中心', sub: '七态工单流转与 SLA 时限跟踪' },
    },
    {
      path: '/inspections',
      name: 'inspections',
      component: Inspections,
      meta: { title: '巡检管理', sub: '巡检计划、任务执行与异常上报' },
    },
    {
      path: '/inventory',
      name: 'inventory',
      component: Inventory,
      meta: { title: '备件库存', sub: '备件台账、安全库存与领用记录' },
    },
    {
      path: '/reports',
      name: 'reports',
      component: Reports,
      meta: { title: '报表分析', sub: '工单效率、SLA 达标率与成本趋势' },
    },
    {
      path: '/settings',
      name: 'settings',
      component: Settings,
      meta: { title: '系统设置', sub: '组织、角色权限与系统参数' },
    },
    {
      path: '/login',
      name: 'login',
      component: Login,
      meta: { public: true, title: '登录' },
    },
  ],
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to) => {
  const token = localStorage.getItem('zhiwei_token')
  if (!to.meta.public && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.path === '/login' && token) return '/'
})

router.afterEach((to) => {
  document.title = `${to.meta.title || '工作台'} · 智维云`
})

export default router
